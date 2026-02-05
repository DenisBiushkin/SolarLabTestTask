package com.denbi.solartest.controller;

import com.denbi.solartest.service.BirthdayPersonService;
import com.denbi.solartest.service.FileStorageService;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;


@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FileController {
    
    private final FileStorageService fileStorageService;
    private final BirthdayPersonService birthdayPersonService;
    
    @PostMapping("/upload/{personId}")
    public ResponseEntity<?> uploadFile(
            @PathVariable Long personId,
            @RequestParam("file") MultipartFile file) {
        
        try {
            //сохранение фото
            String filename = fileStorageService.storeFile(file, personId);
            
            //обновить path
            birthdayPersonService.updatePersonPhoto(personId, filename);
            
            return ResponseEntity.ok()
                    .body("File uploaded successfully: " + filename);
                    
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Could not upload file: " + e.getMessage());
        }
    }
    
    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        try {
            Path filePath = fileStorageService.loadFile(filename);
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                String contentType = "application/octet-stream";
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}