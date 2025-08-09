package com.financialhub.dto;

import com.financialhub.entity.UploadedFile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {
    private UUID fileId;
    private String fileName;
    private String fileType;
    private UploadedFile.FileStatus status;
    private LocalDateTime uploadDate;
    private String message;
    private boolean success;
    
    public static FileUploadResponse success(UUID fileId, String fileName, String fileType, String message) {
        return FileUploadResponse.builder()
                .fileId(fileId)
                .fileName(fileName)
                .fileType(fileType)
                .status(UploadedFile.FileStatus.PROCESSING)
                .uploadDate(LocalDateTime.now())
                .message(message)
                .success(true)
                .build();
    }
    
    public static FileUploadResponse error(String fileName, String message) {
        return FileUploadResponse.builder()
                .fileName(fileName)
                .status(UploadedFile.FileStatus.ERROR)
                .message(message)
                .success(false)
                .build();
    }
}