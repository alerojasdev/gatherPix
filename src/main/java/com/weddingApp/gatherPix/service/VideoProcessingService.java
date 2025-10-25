package com.weddingApp.gatherPix.service;

import java.io.File;

public interface VideoProcessingService {

    void compressVideo(File inputFile, File outputFile) throws Exception;

    /**
     * Genera archivos HLS (.m3u8 + .ts) para streaming adaptativo desde un video.
     * @param inputFile Video fuente
     * @param outputDir Carpeta donde se guardará el .m3u8 y fragmentos
     * @throws Exception
     */
    void generateHls(File inputFile, File outputDir) throws Exception;
}
