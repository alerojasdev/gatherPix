package com.weddingApp.gatherPix.service;

import org.springframework.stereotype.Service;
import java.io.File;

@Service
public class VideoProcessingServiceImpl implements VideoProcessingService {

    @Override
    public void compressVideo(File inputFile, File outputFile) throws Exception {
        String inputPath = inputFile.getAbsolutePath();
        String outputPath = outputFile.getAbsolutePath();

        String[] args = {
                "ffmpeg",
                "-y",
                "-i", inputPath,
                "-vcodec", "libx264",
                "-preset", "fast",
                "-crf", "28",
                "-acodec", "aac",
                "-b:a", "128k",
                "-movflags", "+faststart",
                outputPath
        };

        ProcessBuilder pb = new ProcessBuilder(args);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Error al comprimir video (exit code " + exitCode + ")");
        }
    }

    @Override
    public void generateHls(File inputFile, File outputDir) throws Exception {
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        String inputPath = inputFile.getAbsolutePath();
        String playlistPath = new File(outputDir, "index.m3u8").getAbsolutePath();

        String[] args = {
                "ffmpeg",
                "-y",
                "-i", inputPath,
                "-codec: copy",
                "-start_number", "0",
                "-hls_time", "10",          // duración de cada fragmento en segundos
                "-hls_list_size", "0",      // incluir todos los fragmentos en el playlist
                "-f", "hls",
                playlistPath
        };

        ProcessBuilder pb = new ProcessBuilder(args);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Error al generar HLS (exit code " + exitCode + ")");
        }

        System.out.println("🎬 HLS generado en: " + outputDir.getAbsolutePath());
    }
}
