package com.financialhub.mapper;

import com.financialhub.dto.FileUploadResponse;
import com.financialhub.dto.UploadedFileDTO;
import com.financialhub.entity.UploadedFile;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-09T20:34:38+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.5 (OpenLogic)"
)
@Component
public class UploadedFileMapperImpl implements UploadedFileMapper {

    @Override
    public UploadedFileDTO toDto(UploadedFile uploadedFile) {
        if ( uploadedFile == null ) {
            return null;
        }

        UploadedFileDTO.UploadedFileDTOBuilder uploadedFileDTO = UploadedFileDTO.builder();

        uploadedFileDTO.id( uploadedFile.getId() );
        uploadedFileDTO.fileName( uploadedFile.getFileName() );
        uploadedFileDTO.fileType( uploadedFile.getFileType() );
        uploadedFileDTO.uploadDate( uploadedFile.getUploadDate() );
        uploadedFileDTO.status( uploadedFile.getStatus() );
        uploadedFileDTO.processedTransactions( uploadedFile.getProcessedTransactions() );
        uploadedFileDTO.errorMessage( uploadedFile.getErrorMessage() );
        uploadedFileDTO.createdAt( uploadedFile.getCreatedAt() );
        uploadedFileDTO.updatedAt( uploadedFile.getUpdatedAt() );

        return uploadedFileDTO.build();
    }

    @Override
    public List<UploadedFileDTO> toDtoList(List<UploadedFile> uploadedFiles) {
        if ( uploadedFiles == null ) {
            return null;
        }

        List<UploadedFileDTO> list = new ArrayList<UploadedFileDTO>( uploadedFiles.size() );
        for ( UploadedFile uploadedFile : uploadedFiles ) {
            list.add( toDto( uploadedFile ) );
        }

        return list;
    }

    @Override
    public UploadedFile toEntity(UploadedFileDTO uploadedFileDto) {
        if ( uploadedFileDto == null ) {
            return null;
        }

        UploadedFile.UploadedFileBuilder uploadedFile = UploadedFile.builder();

        uploadedFile.fileName( uploadedFileDto.getFileName() );
        uploadedFile.fileType( uploadedFileDto.getFileType() );
        uploadedFile.uploadDate( uploadedFileDto.getUploadDate() );
        uploadedFile.status( uploadedFileDto.getStatus() );
        uploadedFile.processedTransactions( uploadedFileDto.getProcessedTransactions() );
        uploadedFile.errorMessage( uploadedFileDto.getErrorMessage() );

        return uploadedFile.build();
    }

    @Override
    public void updateEntityFromDto(UploadedFileDTO uploadedFileDto, UploadedFile uploadedFile) {
        if ( uploadedFileDto == null ) {
            return;
        }

        if ( uploadedFileDto.getFileName() != null ) {
            uploadedFile.setFileName( uploadedFileDto.getFileName() );
        }
        if ( uploadedFileDto.getFileType() != null ) {
            uploadedFile.setFileType( uploadedFileDto.getFileType() );
        }
        if ( uploadedFileDto.getUploadDate() != null ) {
            uploadedFile.setUploadDate( uploadedFileDto.getUploadDate() );
        }
        if ( uploadedFileDto.getStatus() != null ) {
            uploadedFile.setStatus( uploadedFileDto.getStatus() );
        }
        if ( uploadedFileDto.getProcessedTransactions() != null ) {
            uploadedFile.setProcessedTransactions( uploadedFileDto.getProcessedTransactions() );
        }
        if ( uploadedFileDto.getErrorMessage() != null ) {
            uploadedFile.setErrorMessage( uploadedFileDto.getErrorMessage() );
        }
    }

    @Override
    public FileUploadResponse toFileUploadResponse(UploadedFile uploadedFile) {
        if ( uploadedFile == null ) {
            return null;
        }

        FileUploadResponse.FileUploadResponseBuilder fileUploadResponse = FileUploadResponse.builder();

        fileUploadResponse.fileId( uploadedFile.getId() );
        fileUploadResponse.fileName( uploadedFile.getFileName() );
        fileUploadResponse.fileType( uploadedFile.getFileType() );
        fileUploadResponse.status( uploadedFile.getStatus() );
        fileUploadResponse.uploadDate( uploadedFile.getUploadDate() );

        fileUploadResponse.message( generateSuccessMessage(uploadedFile) );

        return fileUploadResponse.build();
    }
}
