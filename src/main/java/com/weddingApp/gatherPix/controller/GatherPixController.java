package com.weddingApp.gatherPix.controller;

import com.weddingApp.gatherPix.service.MediaFileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URISyntaxException;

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

    // Subida de archivos
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("files") MultipartFile[] files,
                             @RequestParam("uploader") String uploader,
                             RedirectAttributes redirectAttributes) throws IOException, URISyntaxException {

        StringBuilder duplicateMessages = new StringBuilder();

        for (MultipartFile file : files) {
            try {
                mediaFileService.saveFile(file, uploader);
            } catch (IOException e) {
                if (e.getMessage().startsWith("Imagen duplicada detectada")) {
                    duplicateMessages.append(e.getMessage()).append("<br>");
                } else {
                    throw e;
                }
            }
        }

        if (duplicateMessages.length() > 0) {
            redirectAttributes.addFlashAttribute("duplicateMessage", duplicateMessages.toString());
        }

        return "redirect:/gallery";
    }

}
