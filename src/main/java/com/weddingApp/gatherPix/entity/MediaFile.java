package com.weddingApp.gatherPix.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "media_files", indexes = {
        @Index(name = "idx_file_type", columnList = "file_type"),
        @Index(name = "idx_stored_file_name", columnList = "stored_file_name"),
        @Index(name = "idx_uploaded_at", columnList = "uploaded_at")
})
public class MediaFile {

    @Id
    @Column(length = 36, nullable = false)
    private String id;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "stored_file_name", nullable = false, length = 255, unique = true)
    private String storedFileName;

    @Column(name = "file_path", nullable = false, length = 255)
    private String filePath;

    @Column(name = "thumbnail_path", length = 255)
    private String thumbnailPath;

    @Column(name = "file_type", nullable = false, length = 10)
    private String fileType;

    @Column(name = "mime_type", length = 255)
    private String mimeType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "duration")
    private Long duration;

    @Column(name = "uploader_name", length = 255)
    private String uploaderName;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "hash", length = 64, unique = true)
    private String hash;

    @Column(name = "hls_path", length = 255)
    private String hlsPath;

    @Column(name = "hls_master_playlist", length = 255)
    private String hlsMasterPlaylist;

    // --- Getters y Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public String getUploaderName() {
        return uploaderName;
    }

    public void setUploaderName(String uploaderName) {
        this.uploaderName = uploaderName;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getHash() {return hash;}

    public void setHash(String hash) {this.hash = hash;}

    public String getHlsPath() {return hlsPath;}

    public void setHlsPath(String hlsPath) {this.hlsPath = hlsPath;}

    public String getHlsMasterPlaylist() {return hlsMasterPlaylist;}

    public void setHlsMasterPlaylist(String hlsMasterPlaylist) {this.hlsMasterPlaylist = hlsMasterPlaylist;}

    @Override
    public String toString() {
        return "MediaFile{" +
                "id='" + id + '\'' +
                ", originalFileName='" + originalFileName + '\'' +
                ", storedFileName='" + storedFileName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", thumbnailPath='" + thumbnailPath + '\'' +
                ", fileType='" + fileType + '\'' +
                ", mimeType='" + mimeType + '\'' +
                ", fileSize=" + fileSize +
                ", width=" + width +
                ", height=" + height +
                ", duration=" + duration +
                ", uploaderName='" + uploaderName + '\'' +
                ", uploadedAt=" + uploadedAt +
                ", hash='" + hash + '\'' +
                ", hlsPath='" + hlsPath + '\'' +
                ", hlsMasterPlaylist='" + hlsMasterPlaylist + '\'' +
                '}';
    }
}
