package com.campus.controller;

import com.campus.common.Result;
import com.campus.service.FileStorageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = fileStorageService.storeFile(file);
            // Return filename. In a real scenario, could return full URL or ID.
            return Result.success(fileName);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/secure/{fileName}")
    public ResponseEntity<Resource> downloadSecure(@PathVariable String fileName,
                                                   @RequestParam String token,
                                                   @RequestParam long expiry) throws IOException {
        if (!fileStorageService.validateToken(fileName, token, expiry)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String filePath = fileStorageService.getFilePath(fileName);
        FileSystemResource resource = new FileSystemResource(filePath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        // Try to determine file's content type
        String contentType = "application/octet-stream"; // Default

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + URLEncoder.encode(resource.getFilename(), StandardCharsets.UTF_8) + "\"")
                .body(resource);
    }

    @GetMapping("/presign/{fileName}")
    public Result getPresignedUrl(@PathVariable String fileName, HttpServletRequest request) {
        // Only authenticated users can get presigned URL
        // In a real app, check if user has access to the specific file entity (Assignment/Submission)
        // Here we assume if they know the fileName and are logged in, they can get a link.
        // Better: Pass entityId and type, verify access, then look up fileName and generate link.
        
        String url = fileStorageService.generatePresignedUrl(fileName);
        return Result.success(url);
    }
}
