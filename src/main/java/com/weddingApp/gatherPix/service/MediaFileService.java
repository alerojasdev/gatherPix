package com.weddingApp.gatherPix.service;

import com.weddingApp.gatherPix.entity.MediaFile;
import com.weddingApp.gatherPix.error.DuplicateImageException;
import com.weddingApp.gatherPix.repository.MediaFileRepository;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.scheduling.annotation.Scheduled;
import javax.imageio.ImageIO;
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
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.Image;

@Service
public class MediaFileService {

    private final MediaFileRepository mediaFileRepository;
    private final VideoProcessingService videoProcessingService;

    @Value("${wedding-gallery.upload-path}")
    private String uploadPath;

    @Value("${wedding-gallery.thumbnail-path}")
    private String thumbnailPathConfig;

    @Value("${wedding-gallery.compressed-path}")
    private String compressedPathConfig;

    public MediaFileService(MediaFileRepository mediaFileRepository, VideoProcessingService videoProcessingService) {
        this.mediaFileRepository = mediaFileRepository;
        this.videoProcessingService = videoProcessingService;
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

        String fileType = getFileType(file.getContentType());

        // ----------------- NUEVO BLOQUE: Hash perceptual -----------------
        String hashString = null;
        if ("image".equals(fileType)) {
            BufferedImage bufferedImage = ImageIO.read(file.getInputStream());
            if (bufferedImage == null) {
                throw new IOException("El archivo no es una imagen válida");
            }

            hashString = generatePerceptualHash(bufferedImage);

            // Verificar duplicado
            if (mediaFileRepository.existsByHash(hashString)) {
                throw new DuplicateImageException("Imagen duplicada detectada: " + file.getOriginalFilename());
            }
        }

        // Guardar archivo original
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, destinationPath, StandardCopyOption.REPLACE_EXISTING);
        }

        // Crear la entidad
        MediaFile media = new MediaFile();
        media.setId(uuid);
        media.setOriginalFileName(originalFileName);
        media.setStoredFileName(storedFileName);
        media.setFilePath("/uploads/" + storedFileName);
        media.setFileType(fileType);
        media.setMimeType(file.getContentType());
        media.setUploaderName(uploader);
        media.setFileSize(file.getSize());
        media.setUploadedAt(LocalDateTime.now());
        media.setHash(hashString); // Guardar hash perceptual

        // --- Bloque de videos (HLS y compresión) ---
        if ("video".equals(fileType)) {
            Path compressedDir = Paths.get(compressedPathConfig);
            if (!Files.exists(compressedDir)) {
                Files.createDirectories(compressedDir);
            }

            String compressedName = uuid + "_compressed.mp4";
            Path compressedPath = compressedDir.resolve(compressedName);

            if (isVideoFile(destinationPath)) {
                try {
                    videoProcessingService.compressVideo(destinationPath.toFile(), compressedPath.toFile());

                    long originalSize = Files.size(destinationPath);
                    long compressedSize = Files.size(compressedPath);

                    System.out.println("🎞️ Video comprimido: " + compressedPath +
                            " (de " + (originalSize / 1024 / 1024) + "MB → " + (compressedSize / 1024 / 1024) + "MB)");

                    // Generar HLS
                    Path hlsDir = compressedDir.resolve(uuid + "_hls");
                    videoProcessingService.generateHls(compressedPath.toFile(), hlsDir.toFile());

                    // Guardar rutas HLS en la entidad
                    media.setHlsPath("/uploads/compressed/" + uuid + "_hls/");
                    media.setHlsMasterPlaylist("/uploads/compressed/" + uuid + "_hls/index.m3u8");

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        String thumbnailName = uuid + "_thumb.jpg";
        Path thumbnailPath = thumbnailDir.resolve(thumbnailName);

        if ("image".equals(fileType)) {
            Thumbnails.of(destinationPath.toFile())
                    .size(300, 300)
                    .outputFormat("jpg")
                    .toFile(thumbnailPath.toFile());
            media.setThumbnailPath("/uploads/thumbnails/" + thumbnailName);
        } else if ("video".equals(fileType)) {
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
        List<MediaFile> allFiles = mediaFileRepository.findAll();
        Path basePath = Paths.get(uploadPath);

        return allFiles.stream()
                .filter(media -> {
                    Path filePath = basePath.resolve(Paths.get(media.getStoredFileName()));
                    return Files.exists(filePath);
                })
                .toList();
    }

    private String getFileType(String mimeType) {
        if (mimeType == null) return "unknown";
        if (mimeType.startsWith("image")) return "image";
        if (mimeType.startsWith("video")) return "video";
        return "other";
    }

    private String generatePerceptualHash(BufferedImage image) {
        // 1. Redimensionar la imagen a 8x8
        int width = 8;
        int height = 8;
        Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        BufferedImage gray = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d = gray.createGraphics();
        g2d.drawImage(scaled, 0, 0, null);
        g2d.dispose();

        // 2. Calcular promedio de brillo
        long sum = 0;
        int[] pixels = new int[width * height];
        gray.getRGB(0, 0, width, height, pixels, 0, width);
        for (int pixel : pixels) {
            int grayValue = pixel & 0xff; // imagen en escala de grises
            sum += grayValue;
        }
        int avg = (int) (sum / pixels.length);

        // 3. Generar hash: 1 si pixel > promedio, 0 si pixel <= promedio
        StringBuilder hash = new StringBuilder();
        for (int pixel : pixels) {
            int grayValue = pixel & 0xff;
            hash.append(grayValue > avg ? "1" : "0");
        }

        return hash.toString();
    }

    @Scheduled(fixedRate = 56250) // cada 1 minuto
    public void cleanupMissingFiles() {
        List<MediaFile> allFiles = mediaFileRepository.findAll();
        for (MediaFile media : allFiles) {
            Path filePath = Paths.get(uploadPath, media.getStoredFileName());
            if (!Files.exists(filePath)) {
                mediaFileRepository.delete(media);
                System.out.println("🗑️ Archivo faltante eliminado de la base: " + media.getStoredFileName());
            }
        }
    }
    private boolean isVideoFile(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        return fileName.endsWith(".mp4")
                || fileName.endsWith(".mov")
                || fileName.endsWith(".avi")
                || fileName.endsWith(".mkv")
                || fileName.endsWith(".webm");
    }

}
