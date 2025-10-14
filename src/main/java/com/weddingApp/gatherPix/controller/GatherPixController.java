package com.weddingApp.gatherPix.controller;

import com.weddingApp.gatherPix.service.MediaFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URISyntaxException;

@Controller
public class GatherPixController {

    @Autowired
    private MediaFileService mediaFileService;

    @GetMapping("/app")
    public String home(Model model){

        return "index";
    }

    @GetMapping("/gallery")
    public String gallery(Model model) {
        model.addAttribute("mediaFiles", mediaFileService.getAllMediaFiles());
        return "gallery";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("files") MultipartFile[] files,
                             @RequestParam("uploader") String uploader,
                             Model model) throws IOException, URISyntaxException {
        for (MultipartFile file : files) {
            mediaFileService.saveFile(file, uploader);
        }
        return "redirect:/gallery";
    }

}
