package com.weddingApp.gatherPix.error;

public class DuplicateImageException extends RuntimeException {
    public DuplicateImageException(String message) {
        super(message);
    }
}
