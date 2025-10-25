package com.weddingApp.gatherPix.controller;

import com.weddingApp.gatherPix.error.DuplicateImageException;
import com.weddingApp.gatherPix.service.MediaFileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class GatherPixController {

    @Autowired
    private MediaFileService mediaFileService;

    // Redirige la raíz del contexto al /app
    @GetMapping("/")
    public String redirectRoot(HttpServletRequest request) {
        return "redirect:" + request.getContextPath() + "/app";
    }

    // Página principal
    @GetMapping("/app")
    public String home(Model model){
        return "index";
    }

    // Galería de archivos
    @GetMapping("/gallery")
    public String gallery(Model model) {
        model.addAttribute("mediaFiles", mediaFileService.getAllMediaFiles());
        return "gallery";
    }

    // Subida de archivos - CAMBIADO A JSON
    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam("uploader") String uploader) {

        Map<String, Object> response = new HashMap<>();
        StringBuilder duplicateMessages = new StringBuilder();
        int successCount = 0;
        int duplicateCount = 0;

        for (MultipartFile file : files) {
            try {
                mediaFileService.saveFile(file, uploader);
                successCount++;
            } catch (DuplicateImageException e) {
                duplicateCount++;
                duplicateMessages.append("• ")
                        .append(file.getOriginalFilename())
                        .append(" (ya existe en la galería)\n");
            } catch (IOException | URISyntaxException e) {
                duplicateMessages.append("• Error al subir ")
                        .append(file.getOriginalFilename())
                        .append("\n");
                e.printStackTrace();
            }
        }

        response.put("success", true);
        response.put("successCount", successCount);
        response.put("duplicateCount", duplicateCount);

        if (duplicateMessages.length() > 0) {
            response.put("duplicateMessage", duplicateMessages.toString());
        }

        return ResponseEntity.ok(response);
    }

    // API para obtener galería en formato JSON
    @GetMapping("/api/gallery")
    @ResponseBody
    public List<Map<String, String>> getGalleryJson() {
        return mediaFileService.getAllMediaFiles().stream().map(media -> Map.of(
                "filePath", media.getFilePath(),
                "thumbnailPath", media.getThumbnailPath() != null ? media.getThumbnailPath() : "",
                "fileType", media.getFileType(),
                "uploaderName", media.getUploaderName(),
                "uploadedAt", media.getUploadedAt().toString(),
                "hlsPath", media.getHlsPath() != null ? media.getHlsPath() : "",
                "hlsMasterPlaylist", media.getHlsMasterPlaylist() != null ? media.getHlsMasterPlaylist() : ""
        )).collect(Collectors.toList());
    }

}