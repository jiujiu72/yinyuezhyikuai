package com.example.music.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Value("${file.upload.path:uploads/}")
    private String uploadPath;

    @GetMapping("/**")
    public ResponseEntity<Resource> getFile(@RequestParam(required = false) String path) {
        try {
            String fullPath = uploadPath;
            if (path != null && !path.isEmpty()) {
                fullPath += path;
            } else {
                String requestURI = path;
                if (requestURI != null && requestURI.startsWith("/api/files/")) {
                    String filePath = requestURI.substring("/api/files/".length());
                    fullPath += filePath;
                }
            }
            
            Path file = Paths.get(fullPath).normalize();
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                String contentType = "application/octet-stream";
                String fileName = file.getFileName().toString().toLowerCase();
                
                if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.endsWith(".bmp")) {
                    contentType = "image/bmp";
                } else if (fileName.endsWith(".webp")) {
                    contentType = "image/webp";
                } else if (fileName.endsWith(".mp3")) {
                    contentType = "audio/mpeg";
                } else if (fileName.endsWith(".wav")) {
                    contentType = "audio/wav";
                } else if (fileName.endsWith(".flac")) {
                    contentType = "audio/flac";
                }
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
