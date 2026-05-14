package com.campus.service.impl;

import com.campus.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    // A simple secret for generating tokens. In production, use a more secure method.
    private static final String SECRET_KEY = "campus-file-secret";
    // Token validity duration in milliseconds (e.g., 1 hour)
    private static final long TOKEN_VALIDITY = 3600000;

    @Override
    public String storeFile(MultipartFile file) throws IOException {
        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), uploadDir);
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + fileExtension;
        File dest = new File(dir, newFilename);
        file.transferTo(dest);
        
        return newFilename;
    }

    @Override
    public String generatePresignedUrl(String fileName) {
        long expiry = System.currentTimeMillis() + TOKEN_VALIDITY;
        String rawToken = fileName + expiry + SECRET_KEY;
        String token = DigestUtils.md5DigestAsHex(rawToken.getBytes(StandardCharsets.UTF_8));
        return "/api/files/secure/" + fileName + "?token=" + token + "&expiry=" + expiry;
    }

    @Override
    public boolean validateToken(String fileName, String token, long expiry) {
        if (System.currentTimeMillis() > expiry) {
            return false;
        }
        String rawToken = fileName + expiry + SECRET_KEY;
        String expectedToken = DigestUtils.md5DigestAsHex(rawToken.getBytes(StandardCharsets.UTF_8));
        return expectedToken.equals(token);
    }

    @Override
    public String getFilePath(String fileName) {
        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), uploadDir);
        }
        return new File(dir, fileName).getAbsolutePath();
    }

    @Override
    public void deleteFile(String fileName) {
        File file = new File(getFilePath(fileName));
        if (file.exists()) {
            file.delete();
        }
    }
}
