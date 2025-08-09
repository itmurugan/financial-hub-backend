package com.financialhub.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financialhub.entity.UploadedFile;
import com.financialhub.repository.UploadedFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FileProcessingIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private UploadedFileRepository uploadedFileRepository;
    
    @BeforeEach
    void setUp() {
        uploadedFileRepository.deleteAll();
    }
    
    @Test
    void uploadFile_ShouldReturn200_WithValidCSVFile() throws Exception {
        MockMultipartFile csvFile = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                "Date,Description,Amount,Type\n2024-01-01,Test Transaction,100.00,EXPENSE".getBytes()
        );
        
        mockMvc.perform(multipart("/api/files/upload")
                .file(csvFile))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("transactions.csv"))
                .andExpect(jsonPath("$.fileType").value("text/csv"))
                .andExpect(jsonPath("$.status").value("PROCESSING"))
                .andExpect(jsonPath("$.id").exists());
    }
    
    @Test
    void uploadFile_ShouldReturn400_WithUnsupportedFileType() throws Exception {
        MockMultipartFile unsupportedFile = new MockMultipartFile(
                "file",
                "document.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "test content".getBytes()
        );
        
        mockMvc.perform(multipart("/api/files/upload")
                .file(unsupportedFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("Unsupported file type")));
    }
    
    @Test
    void uploadFile_ShouldReturn400_WithEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.csv",
                "text/csv",
                "".getBytes()
        );
        
        mockMvc.perform(multipart("/api/files/upload")
                .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("File cannot be empty")));
    }
    
    @Test
    void uploadFile_ShouldReturn400_WithOversizedFile() throws Exception {
        // Create a file larger than 10MB
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile largeFile = new MockMultipartFile(
                "file",
                "large.csv",
                "text/csv",
                largeContent
        );
        
        mockMvc.perform(multipart("/api/files/upload")
                .file(largeFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("File size exceeds maximum")));
    }
    
    @Test
    void getFileStatus_ShouldReturn200_WithExistingFile() throws Exception {
        UploadedFile uploadedFile = UploadedFile.builder()
                .fileName("test.csv")
                .fileType("text/csv")
                .uploadDate(java.time.LocalDateTime.now())
                .status(UploadedFile.FileStatus.PROCESSING)
                .build();
        uploadedFile = uploadedFileRepository.save(uploadedFile);
        
        mockMvc.perform(get("/api/files/{id}/status", uploadedFile.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("test.csv"))
                .andExpect(jsonPath("$.status").value("PROCESSING"));
    }
    
    @Test
    void getFileStatus_ShouldReturn404_WithNonExistentFile() throws Exception {
        mockMvc.perform(get("/api/files/{id}/status", java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}