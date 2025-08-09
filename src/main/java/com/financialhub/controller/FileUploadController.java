package com.financialhub.controller;

import com.financialhub.dto.ErrorResponse;
import com.financialhub.entity.UploadedFile;
import com.financialhub.service.FileProcessingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "File Upload", description = "File upload and processing API")
public class FileUploadController {
    
    private final FileProcessingService fileProcessingService;
    
    @PostMapping("/upload")
    @Operation(summary = "Upload file", description = "Upload and process financial documents")
    public ResponseEntity<?> uploadFile(
            @Parameter(description = "File to upload") @RequestParam("file") MultipartFile file) {
        
        log.info("POST /api/files/upload - uploading file: {}", file.getOriginalFilename());
        
        try {
            UploadedFile uploadedFile = fileProcessingService.saveUploadedFile(file);
            
            // Start async processing
            fileProcessingService.processFileAsync(uploadedFile.getId(), file);
            
            Map<String, Object> response = Map.of(
                "id", uploadedFile.getId(),
                "fileName", uploadedFile.getFileName(),
                "fileType", uploadedFile.getFileType(),
                "status", uploadedFile.getStatus(),
                "uploadDate", uploadedFile.getUploadDate(),
                "message", "File uploaded successfully and processing started"
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("File upload validation failed: {}", e.getMessage());
            ErrorResponse errorResponse = new ErrorResponse("VALIDATION_ERROR", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during file upload", e);
            ErrorResponse errorResponse = new ErrorResponse("UPLOAD_ERROR", "Failed to upload file");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @GetMapping("/{id}/status")
    @Operation(summary = "Get file status", description = "Check the processing status of an uploaded file")
    public ResponseEntity<?> getFileStatus(
            @Parameter(description = "File ID") @PathVariable UUID id) {
        
        log.info("GET /api/files/{}/status - checking file status", id);
        
        try {
            UploadedFile file = fileProcessingService.getFileStatus(id);
            
            Map<String, Object> response = Map.of(
                "id", file.getId(),
                "fileName", file.getFileName(),
                "fileType", file.getFileType(),
                "status", file.getStatus(),
                "uploadDate", file.getUploadDate(),
                "processedTransactions", file.getProcessedTransactions() != null ? file.getProcessedTransactions() : 0,
                "errorMessage", file.getErrorMessage() != null ? file.getErrorMessage() : ""
            );
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            log.warn("File not found: {}", id);
            ErrorResponse errorResponse = new ErrorResponse("NOT_FOUND", "File not found with ID: " + id);
            return ResponseEntity.notFound().build();
        }
    }
}