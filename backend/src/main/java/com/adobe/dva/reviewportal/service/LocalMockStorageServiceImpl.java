package com.adobe.dva.reviewportal.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class LocalMockStorageServiceImpl implements StorageService {
    private static final Logger log = LoggerFactory.getLogger(LocalMockStorageServiceImpl.class);
    
    private final String uploadDir = "uploads";
    private final String baseUrl = "http://localhost:8080/uploads/";

    public LocalMockStorageServiceImpl() {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String key) {
        try {
            Path targetLocation = Paths.get(uploadDir).resolve(key);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            log.info("Mock S3 Upload (Local): Saved multipart file to {}", targetLocation);
            return baseUrl + key;
        } catch (IOException ex) {
            log.error("Failed to store file {}", key, ex);
            throw new RuntimeException("Failed to store file " + key, ex);
        }
    }

    @Override
    public String uploadLocalFile(File file, String key) {
        try {
            Path targetLocation = Paths.get(uploadDir).resolve(key);
            Files.copy(file.toPath(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            log.info("Mock S3 Upload (Local): Copied local file to {}", targetLocation);
            return baseUrl + key;
        } catch (IOException ex) {
            log.error("Failed to copy local file {}", key, ex);
            throw new RuntimeException("Failed to copy file " + key, ex);
        }
    }
}
