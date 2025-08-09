package com.financialhub.service;

import com.financialhub.dto.TransactionDTO;
import com.financialhub.entity.Transaction;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiAIService {
    
    @Value("${gemini.api.key}")
    private String apiKey;
    
    @Value("${gemini.api.model:gemini-1.5-flash}")
    private String model;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Async("aiProcessingExecutor")
    public CompletableFuture<List<TransactionDTO>> extractTransactionsFromText(String text) {
        log.info("Starting AI extraction from text (length: {})", text.length());
        
        try {
            String prompt = buildExtractionPrompt(text);
            String response = callGeminiAPI(prompt);
            List<TransactionDTO> transactions = parseTransactionsFromResponse(response);
            
            log.info("Successfully extracted {} transactions from text", transactions.size());
            return CompletableFuture.completedFuture(transactions);
            
        } catch (Exception e) {
            log.error("Error extracting transactions from text", e);
            return CompletableFuture.completedFuture(new ArrayList<>());
        }
    }
    
    @Async("aiProcessingExecutor")
    public CompletableFuture<String> categorizeTransaction(String description, String merchant) {
        log.debug("Categorizing transaction: {} - {}", description, merchant);
        
        try {
            String prompt = buildCategorizationPrompt(description, merchant);
            String response = callGeminiAPI(prompt);
            
            String category = parseCategorizationResponse(response);
            log.debug("AI categorized '{}' as '{}'", description, category);
            
            return CompletableFuture.completedFuture(category);
            
        } catch (Exception e) {
            log.error("Error categorizing transaction: {}", description, e);
            return CompletableFuture.completedFuture("Other");
        }
    }
    
    @Async("aiProcessingExecutor")
    public CompletableFuture<List<String>> generateInsights(List<TransactionDTO> transactions) {
        log.info("Generating AI insights for {} transactions", transactions.size());
        
        try {
            String prompt = buildInsightsPrompt(transactions);
            String response = callGeminiAPI(prompt);
            List<String> insights = parseInsightsResponse(response);
            
            log.info("Generated {} insights", insights.size());
            return CompletableFuture.completedFuture(insights);
            
        } catch (Exception e) {
            log.error("Error generating insights", e);
            return CompletableFuture.completedFuture(new ArrayList<>());
        }
    }
    
    private String callGeminiAPI(String prompt) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", prompt)
                ))
            ),
            "generationConfig", Map.of(
                "temperature", 0.1,
                "maxOutputTokens", 2048
            )
        );
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> responseBody = response.getBody();
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) responseBody.get("candidates");
            if (!candidates.isEmpty()) {
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                if (!parts.isEmpty()) {
                    return (String) parts.get(0).get("text");
                }
            }
        }
        
        throw new RuntimeException("Failed to get response from Gemini API");
    }
    
    private String buildExtractionPrompt(String text) {
        return """
            Extract all financial transactions from the following text. Return only a JSON array of transactions with this exact format:
            [
              {
                "date": "YYYY-MM-DD",
                "description": "transaction description",
                "amount": 123.45,
                "type": "INCOME or EXPENSE",
                "merchant": "merchant name or null"
              }
            ]
            
            Rules:
            - Only extract clear, valid transactions
            - Amounts should be positive numbers
            - Dates must be in YYYY-MM-DD format
            - Type should be INCOME or EXPENSE
            - If no merchant is clear, use null
            - Return empty array if no transactions found
            
            Text to analyze:
            """ + text;
    }
    
    private String buildCategorizationPrompt(String description, String merchant) {
        String merchantInfo = merchant != null ? " at " + merchant : "";
        return """
            Categorize this transaction: "%s"%s
            
            Choose the BEST category from this list:
            - Groceries
            - Transportation  
            - Entertainment
            - Bills & Utilities
            - Shopping
            - Food & Dining
            - Healthcare
            - Education
            - Travel
            - Home & Garden
            - Insurance
            - Personal Care
            - Salary
            - Freelance
            - Investment
            - Business
            - Gift
            - Refund
            - Other
            
            Return only the category name, nothing else.
            """.formatted(description, merchantInfo);
    }
    
    private String buildInsightsPrompt(List<TransactionDTO> transactions) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Analyze these financial transactions and provide 3-5 actionable insights:\n\n");
        
        for (TransactionDTO transaction : transactions.subList(0, Math.min(50, transactions.size()))) {
            prompt.append(String.format("- %s: $%.2f (%s) [%s]\n", 
                transaction.getDate(), 
                transaction.getAmount(), 
                transaction.getType(),
                transaction.getCategory().getName()));
        }
        
        prompt.append("\nProvide insights about spending patterns, trends, and recommendations. Return as JSON array of strings.");
        return prompt.toString();
    }
    
    private List<TransactionDTO> parseTransactionsFromResponse(String response) {
        try {
            String jsonPart = extractJsonFromResponse(response);
            List<Map<String, Object>> rawTransactions = objectMapper.readValue(jsonPart, new TypeReference<>() {});
            
            List<TransactionDTO> transactions = new ArrayList<>();
            for (Map<String, Object> raw : rawTransactions) {
                try {
                    TransactionDTO transaction = TransactionDTO.builder()
                            .date(LocalDate.parse((String) raw.get("date"), DateTimeFormatter.ISO_LOCAL_DATE))
                            .description((String) raw.get("description"))
                            .amount(new BigDecimal(raw.get("amount").toString()))
                            .type(Transaction.TransactionType.valueOf((String) raw.get("type")))
                            .merchant((String) raw.get("merchant"))
                            .source(Transaction.TransactionSource.PDF)
                            .build();
                    transactions.add(transaction);
                } catch (Exception e) {
                    log.warn("Failed to parse transaction: {}", raw, e);
                }
            }
            
            return transactions;
        } catch (Exception e) {
            log.error("Failed to parse transactions from AI response", e);
            return new ArrayList<>();
        }
    }
    
    private String parseCategorizationResponse(String response) {
        return response.trim().replaceAll("[\"']", "");
    }
    
    private List<String> parseInsightsResponse(String response) {
        try {
            String jsonPart = extractJsonFromResponse(response);
            return objectMapper.readValue(jsonPart, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse insights from AI response", e);
            return List.of("Unable to generate insights at this time.");
        }
    }
    
    private String extractJsonFromResponse(String response) {
        int startIndex = response.indexOf('[');
        int endIndex = response.lastIndexOf(']');
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            return response.substring(startIndex, endIndex + 1);
        }
        return response.trim();
    }
}