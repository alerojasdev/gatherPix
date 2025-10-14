package com.weddingApp.gatherPix.repository;

import com.weddingApp.gatherPix.entity.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, String> {

    // Buscar todos los archivos subidos por un uploader específico (ignorando mayúsculas/minúsculas)
    List<MediaFile> findByUploaderNameIgnoreCase(String uploaderName);

    // Buscar archivos subidos desde una fecha específica en adelante
    List<MediaFile> findByUploadedAtAfter(LocalDateTime fromDate);

}
