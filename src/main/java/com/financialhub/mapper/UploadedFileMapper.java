package com.financialhub.mapper;

import com.financialhub.dto.FileUploadResponse;
import com.financialhub.dto.UploadedFileDTO;
import com.financialhub.entity.UploadedFile;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UploadedFileMapper {
    
    /**
     * Maps UploadedFile entity to UploadedFileDTO
     */
    UploadedFileDTO toDto(UploadedFile uploadedFile);
    
    /**
     * Maps list of UploadedFile entities to list of UploadedFileDTOs
     */
    List<UploadedFileDTO> toDtoList(List<UploadedFile> uploadedFiles);
    
    /**
     * Maps UploadedFileDTO to UploadedFile entity
     * Used primarily for create operations
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UploadedFile toEntity(UploadedFileDTO uploadedFileDto);
    
    /**
     * Updates existing UploadedFile entity from UploadedFileDTO
     * Null values in DTO are ignored (don't override existing values)
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(UploadedFileDTO uploadedFileDto, @MappingTarget UploadedFile uploadedFile);
    
    /**
     * Maps UploadedFile entity to FileUploadResponse
     * Includes custom mapping for fileId and message fields
     */
    @Mapping(target = "fileId", source = "id")
    @Mapping(target = "message", expression = "java(generateSuccessMessage(uploadedFile))")
    FileUploadResponse toFileUploadResponse(UploadedFile uploadedFile);
    
    /**
     * Custom method to generate success message for file upload response
     */
    default String generateSuccessMessage(UploadedFile uploadedFile) {
        if (uploadedFile.getStatus() == UploadedFile.FileStatus.COMPLETED) {
            return String.format("File '%s' uploaded and processed successfully. %d transactions processed.", 
                    uploadedFile.getFileName(), 
                    uploadedFile.getProcessedTransactions() != null ? uploadedFile.getProcessedTransactions() : 0);
        } else if (uploadedFile.getStatus() == UploadedFile.FileStatus.ERROR) {
            return String.format("File '%s' upload failed: %s", 
                    uploadedFile.getFileName(), 
                    uploadedFile.getErrorMessage());
        } else if (uploadedFile.getStatus() == UploadedFile.FileStatus.PROCESSING) {
            return String.format("File '%s' is being processed.", uploadedFile.getFileName());
        } else {
            return String.format("File '%s' uploaded successfully.", uploadedFile.getFileName());
        }
    }
}