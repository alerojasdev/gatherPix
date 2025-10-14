package com.weddingApp.gatherPix.service;

import com.weddingApp.gatherPix.entity.MediaFile;
import com.weddingApp.gatherPix.repository.MediaFileRepository;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MediaFileService {

    private final MediaFileRepository mediaFileRepository;

    @Value("${wedding-gallery.upload-path}")
    private String uploadPath;

    @Value("${wedding-gallery.thumbnail-path}")
    private String thumbnailPathConfig;

    public MediaFileService(MediaFileRepository mediaFileRepository) {
        this.mediaFileRepository = mediaFileRepository;
    }

    public void saveFile(MultipartFile file, String uploader) throws IOException, URISyntaxException {
        String originalFileName = file.getOriginalFilename();

        String extension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFileName.substring(dotIndex + 1);
        }

        String uuid = UUID.randomUUID().toString();
        String storedFileName = uuid + "." + extension;

        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        Path destinationPath = uploadDir.resolve(storedFileName);

        Path thumbnailDir = Paths.get(thumbnailPathConfig);
        if (!Files.exists(thumbnailDir)) {
            Files.createDirectories(thumbnailDir);
        }

        // Guardar archivo original
        Files.copy(file.getInputStream(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

        MediaFile media = new MediaFile();
        media.setId(uuid);
        media.setOriginalFileName(originalFileName);
        media.setStoredFileName(storedFileName);
        media.setFilePath("/uploads/" + storedFileName);
        media.setFileType(getFileType(file.getContentType()));
        media.setMimeType(file.getContentType());
        media.setUploaderName(uploader);
        media.setFileSize(file.getSize());
        media.setUploadedAt(LocalDateTime.now());

        String fileType = getFileType(file.getContentType());
        String thumbnailName = uuid + "_thumb.jpg";
        Path thumbnailPath = thumbnailDir.resolve(thumbnailName);

        if ("image".equals(fileType)) {
            Thumbnails.of(destinationPath.toFile())
                    .size(300, 300)
                    .outputFormat("jpg")
                    .toFile(thumbnailPath.toFile());
            media.setThumbnailPath("/uploads/thumbnails/" + thumbnailName);
        } else if ("video".equals(fileType)) {
            // Opción B: usar imagen placeholder desde resources/static/images
            URL resource = getClass().getClassLoader().getResource("static/images/video_placeholder.png");
            if (resource != null) {
                try (InputStream placeholderStream = resource.openStream()) {
                    Files.copy(placeholderStream, thumbnailPath, StandardCopyOption.REPLACE_EXISTING);
                    media.setThumbnailPath("/uploads/thumbnails/" + thumbnailName);
                } catch (IOException e) {
                    throw new IOException("No se pudo copiar el placeholder del video", e);
                }
            } else {
                throw new IllegalStateException("El archivo video_placeholder.png no se encontró en resources/static/images");
            }
        } else {
            media.setThumbnailPath(null);
        }

        mediaFileRepository.save(media);
    }

    public List<MediaFile> getAllMediaFiles() {
        return mediaFileRepository.findAll();
    }

    private String getFileType(String mimeType) {
        if (mimeType == null) return "unknown";
        if (mimeType.startsWith("image")) return "image";
        if (mimeType.startsWith("video")) return "video";
        return "other";
    }
}
