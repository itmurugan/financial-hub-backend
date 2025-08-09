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
public class UploadedFileDTO {
    private UUID id;
    private String fileName;
    private String fileType;
    private LocalDateTime uploadDate;
    private UploadedFile.FileStatus status;
    private Integer processedTransactions;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}