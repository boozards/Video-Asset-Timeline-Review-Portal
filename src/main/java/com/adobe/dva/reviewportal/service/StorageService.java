package com.adobe.dva.reviewportal.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;

public interface StorageService {
    /**
     * Uploads a file and returns its public URL.
     */
    String uploadFile(MultipartFile file, String key);
    
    /**
     * Uploads an existing local file and returns its public URL.
     */
    String uploadLocalFile(File file, String key);
}
