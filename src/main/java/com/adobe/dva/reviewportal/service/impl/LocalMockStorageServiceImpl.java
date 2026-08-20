package com.adobe.dva.reviewportal.service.impl;

import com.adobe.dva.reviewportal.config.StorageProperties;
import com.adobe.dva.reviewportal.exception.StorageException;
import com.adobe.dva.reviewportal.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class LocalMockStorageServiceImpl implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalMockStorageServiceImpl.class);

    private final StorageProperties properties;

    public LocalMockStorageServiceImpl(StorageProperties properties) {
        this.properties = properties;
        File dir = new File(properties.getUploadDir());
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String key) {
        try {
            Path targetLocation = Paths.get(properties.getUploadDir()).resolve(key);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            log.info("Mock S3 Storage: Saved multipart stream to local key: {}", targetLocation);
            return properties.getBaseUrl() + key;
        } catch (IOException ex) {
            log.error("Failed to store file {}", key, ex);
            throw new StorageException("Failed to store file " + key, ex);
        }
    }

    @Override
    public String uploadLocalFile(File file, String key) {
        try {
            Path targetLocation = Paths.get(properties.getUploadDir()).resolve(key);
            Files.copy(file.toPath(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            log.info("Mock S3 Storage: Copied local artifact to key: {}", targetLocation);
            return properties.getBaseUrl() + key;
        } catch (IOException ex) {
            log.error("Failed to copy local file {}", key, ex);
            throw new StorageException("Failed to copy file " + key, ex);
        }
    }
}
