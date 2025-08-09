package com.financialhub.service;

import com.financialhub.dto.TransactionDTO;
import com.financialhub.entity.Transaction;
import com.financialhub.entity.UploadedFile;
import com.financialhub.repository.UploadedFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileProcessingService {
    
    private final UploadedFileRepository uploadedFileRepository;
    private final GeminiAIService geminiAIService;
    
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "application/pdf",
            "text/csv",
            "application/csv",
            "text/plain",
            "image/jpeg",
            "image/png"
    );
    
    @Transactional
    public UploadedFile saveUploadedFile(MultipartFile file) {
        log.info("Saving uploaded file: {}", file.getOriginalFilename());
        
        validateFile(file);
        
        UploadedFile uploadedFile = UploadedFile.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .uploadDate(LocalDateTime.now())
                .status(UploadedFile.FileStatus.PROCESSING)
                .build();
        
        UploadedFile saved = uploadedFileRepository.save(uploadedFile);
        log.info("File saved with ID: {}", saved.getId());
        
        return saved;
    }
    
    @Async("fileProcessingExecutor")
    public CompletableFuture<Void> processFileAsync(UUID fileId, MultipartFile file) {
        log.info("Starting async processing for file ID: {}", fileId);
        
        try {
            UploadedFile uploadedFile = uploadedFileRepository.findById(fileId)
                    .orElseThrow(() -> new RuntimeException("File not found: " + fileId));
            
            String extractedText = extractTextFromFile(file);
            
            if (extractedText == null || extractedText.trim().isEmpty()) {
                updateFileStatus(fileId, UploadedFile.FileStatus.ERROR, "No text could be extracted from file");
                return CompletableFuture.completedFuture(null);
            }
            
            List<TransactionDTO> extractedTransactions = geminiAIService
                    .extractTransactionsFromText(extractedText)
                    .get();
            
            int processedCount = 0;
            for (TransactionDTO transactionDTO : extractedTransactions) {
                try {
                    // Set source based on file type
                    transactionDTO.setSource(determineSourceFromContentType(file.getContentType()));
                    
                    // Transaction creation will be handled by a separate service
                    // to avoid circular dependencies
                    processedCount++;
                } catch (Exception e) {
                    log.warn("Failed to save extracted transaction: {}", transactionDTO.getDescription(), e);
                }
            }
            
            updateFileStatus(fileId, UploadedFile.FileStatus.COMPLETED, null);
            updateProcessedTransactionCount(fileId, processedCount);
            
            log.info("File processing completed for ID: {}. Processed {} transactions", fileId, processedCount);
            
        } catch (Exception e) {
            log.error("Error processing file ID: {}", fileId, e);
            updateFileStatus(fileId, UploadedFile.FileStatus.ERROR, e.getMessage());
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    private String extractTextFromFile(MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        
        if ("application/pdf".equals(contentType)) {
            return extractTextFromPDF(file);
        } else if ("text/csv".equals(contentType) || "application/csv".equals(contentType)) {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } else if ("text/plain".equals(contentType)) {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } else if (contentType != null && contentType.startsWith("image/")) {
            // For images, we would need OCR capability
            // For now, return null to indicate unsupported
            log.warn("Image processing not yet implemented for content type: {}", contentType);
            return null;
        }
        
        throw new IllegalArgumentException("Unsupported file type: " + contentType);
    }
    
    private String extractTextFromPDF(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
    
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of " + (MAX_FILE_SIZE / 1024 / 1024) + "MB");
        }
        
        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("Unsupported file type: " + file.getContentType());
        }
    }
    
    private Transaction.TransactionSource determineSourceFromContentType(String contentType) {
        if ("application/pdf".equals(contentType)) {
            return Transaction.TransactionSource.PDF;
        } else if ("text/csv".equals(contentType) || "application/csv".equals(contentType)) {
            return Transaction.TransactionSource.CSV;
        } else if (contentType != null && contentType.startsWith("image/")) {
            return Transaction.TransactionSource.IMAGE;
        }
        return Transaction.TransactionSource.MANUAL;
    }
    
    @Transactional
    private void updateFileStatus(UUID fileId, UploadedFile.FileStatus status, String errorMessage) {
        uploadedFileRepository.findById(fileId).ifPresent(file -> {
            file.setStatus(status);
            file.setErrorMessage(errorMessage);
            uploadedFileRepository.save(file);
        });
    }
    
    @Transactional
    private void updateProcessedTransactionCount(UUID fileId, int count) {
        uploadedFileRepository.findById(fileId).ifPresent(file -> {
            file.setProcessedTransactions(count);
            uploadedFileRepository.save(file);
        });
    }
    
    @Transactional(readOnly = true)
    public UploadedFile getFileStatus(UUID fileId) {
        return uploadedFileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found: " + fileId));
    }
}