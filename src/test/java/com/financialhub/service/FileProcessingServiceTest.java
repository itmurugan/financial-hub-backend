package com.financialhub.service;

import com.financialhub.entity.UploadedFile;
import com.financialhub.repository.UploadedFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileProcessingServiceTest {
    
    @Mock
    private UploadedFileRepository uploadedFileRepository;
    
    @Mock
    private GeminiAIService geminiAIService;
    
    @InjectMocks
    private FileProcessingService fileProcessingService;
    
    @BeforeEach
    void setUp() {
        // Mock setup if needed
    }
    
    @Test
    void saveUploadedFile_ShouldSaveAndReturnFile_WithValidFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                "Date,Description,Amount\n2024-01-01,Test,100.00".getBytes()
        );
        
        UploadedFile expectedFile = UploadedFile.builder()
                .id(UUID.randomUUID())
                .fileName("test.csv")
                .fileType("text/csv")
                .status(UploadedFile.FileStatus.PROCESSING)
                .build();
        
        when(uploadedFileRepository.save(any(UploadedFile.class))).thenReturn(expectedFile);
        
        UploadedFile result = fileProcessingService.saveUploadedFile(file);
        
        assertNotNull(result);
        assertEquals("test.csv", result.getFileName());
        assertEquals("text/csv", result.getFileType());
        assertEquals(UploadedFile.FileStatus.PROCESSING, result.getStatus());
        
        verify(uploadedFileRepository).save(any(UploadedFile.class));
    }
    
    @Test
    void saveUploadedFile_ShouldThrowException_WithEmptyFile() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.csv",
                "text/csv",
                "".getBytes()
        );
        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> fileProcessingService.saveUploadedFile(emptyFile)
        );
        
        assertEquals("File cannot be empty", exception.getMessage());
        verify(uploadedFileRepository, never()).save(any());
    }
    
    @Test
    void saveUploadedFile_ShouldThrowException_WithUnsupportedFileType() {
        MockMultipartFile unsupportedFile = new MockMultipartFile(
                "file",
                "document.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "content".getBytes()
        );
        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> fileProcessingService.saveUploadedFile(unsupportedFile)
        );
        
        assertTrue(exception.getMessage().contains("Unsupported file type"));
        verify(uploadedFileRepository, never()).save(any());
    }
    
    @Test
    void saveUploadedFile_ShouldThrowException_WithOversizedFile() {
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile largeFile = new MockMultipartFile(
                "file",
                "large.csv",
                "text/csv",
                largeContent
        );
        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> fileProcessingService.saveUploadedFile(largeFile)
        );
        
        assertTrue(exception.getMessage().contains("File size exceeds maximum"));
        verify(uploadedFileRepository, never()).save(any());
    }
    
    @Test
    void getFileStatus_ShouldReturnFile_WhenFileExists() {
        UUID fileId = UUID.randomUUID();
        UploadedFile expectedFile = UploadedFile.builder()
                .id(fileId)
                .fileName("test.csv")
                .status(UploadedFile.FileStatus.COMPLETED)
                .build();
        
        when(uploadedFileRepository.findById(fileId)).thenReturn(Optional.of(expectedFile));
        
        UploadedFile result = fileProcessingService.getFileStatus(fileId);
        
        assertNotNull(result);
        assertEquals(fileId, result.getId());
        assertEquals("test.csv", result.getFileName());
        assertEquals(UploadedFile.FileStatus.COMPLETED, result.getStatus());
        
        verify(uploadedFileRepository).findById(fileId);
    }
    
    @Test
    void getFileStatus_ShouldThrowException_WhenFileNotFound() {
        UUID fileId = UUID.randomUUID();
        
        when(uploadedFileRepository.findById(fileId)).thenReturn(Optional.empty());
        
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> fileProcessingService.getFileStatus(fileId)
        );
        
        assertTrue(exception.getMessage().contains("File not found"));
        verify(uploadedFileRepository).findById(fileId);
    }
}