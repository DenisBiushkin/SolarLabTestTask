package com.denbi.solartest.service;


import com.denbi.solartest.exception.FileStorageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@Service
@Slf4j
public class FileStorageService {
    
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    public String storeFile(MultipartFile file, Long personId) {
        try {
            //Да
            if (file.isEmpty()) {
                throw new FileStorageException("Файл(фото) не должен быть пустым");
            }
            
            //На самый первый раз если директории еще нет
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            //Генерация имени файла
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = "";
            if (originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String filename = "person_" + personId + "_" + 
                             UUID.randomUUID().toString() + fileExtension;
            
            //Сохраняем файл в директорию
            Path targetLocation = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            log.info("Файл сохранен: {}", filename);
            return filename;
            
        } catch (IOException ex) {
            throw new FileStorageException("Попробуйте позже", ex);
        } catch (FileStorageException e) {
            throw new RuntimeException(e);
        }
    }
    
    public Path loadFile(String filename) {

        return Paths.get(uploadDir).resolve(filename);
    }
    
    public void deleteFile(String filename) {
        try {
            Path filePath = loadFile(filename);
            Files.deleteIfExists(filePath);
            log.info("Файл удален: {}", filename);
        } catch (IOException ex) {
            log.error("Не удалось удалить файл: {}", filename, ex);
            throw new FileStorageException("Попробуйте позже", ex);
        }
    }
}