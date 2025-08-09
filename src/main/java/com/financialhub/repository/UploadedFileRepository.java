package com.financialhub.repository;

import com.financialhub.entity.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFile, UUID> {
    
    List<UploadedFile> findByStatus(UploadedFile.FileStatus status);
    
    List<UploadedFile> findByFileType(String fileType);
    
    @Query("SELECT f FROM UploadedFile f WHERE f.uploadDate BETWEEN :startDate AND :endDate ORDER BY f.uploadDate DESC")
    List<UploadedFile> findByUploadDateBetween(@Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT f FROM UploadedFile f WHERE f.status = 'PROCESSING' AND f.uploadDate < :cutoffTime")
    List<UploadedFile> findStuckProcessingFiles(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    @Query("SELECT COUNT(f) FROM UploadedFile f WHERE f.status = :status")
    Long countByStatus(@Param("status") UploadedFile.FileStatus status);
    
    List<UploadedFile> findTop10ByOrderByUploadDateDesc();
}