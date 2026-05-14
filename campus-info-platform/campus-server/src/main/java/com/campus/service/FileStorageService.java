package com.campus.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface FileStorageService {
    /**
     * Upload a file and return the stored file name (or path key).
     * @param file The file to upload
     * @return Stored file name/key
     * @throws IOException If upload fails
     */
    String storeFile(MultipartFile file) throws IOException;

    /**
     * Generate a temporary signed URL for file access (Simulated).
     * @param fileName The stored file name
     * @return Signed URL (e.g. /api/files/secure/{fileName}?token=...)
     */
    String generatePresignedUrl(String fileName);

    /**
     * Validate the token for a secured file request.
     * @param fileName The requested file name
     * @param token The token provided in the request
     * @param expiry The expiration timestamp
     * @return true if valid
     */
    boolean validateToken(String fileName, String token, long expiry);

    /**
     * Get the physical file path (for internal use like download).
     * @param fileName The stored file name
     * @return Absolute file path string
     */
    String getFilePath(String fileName);
    
    /**
     * Delete a file.
     * @param fileName The stored file name
     */
    void deleteFile(String fileName);
}
