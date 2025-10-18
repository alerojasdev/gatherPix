package com.weddingApp.gatherPix.repository;

import com.weddingApp.gatherPix.entity.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, String> {

    List<MediaFile> findByUploaderNameIgnoreCase(String uploaderName);

    List<MediaFile> findByUploadedAtAfter(LocalDateTime fromDate);

    boolean existsByHash(String hash);

    @Query("SELECT m.hash FROM MediaFile m WHERE m.hash IS NOT NULL")
    List<String> findAllHashes();


}
