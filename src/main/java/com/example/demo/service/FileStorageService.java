package com.example.demo.service;

import com.example.demo.exceptions.FileNotFoundException;
import com.example.demo.model.File;
import com.example.demo.model.Product;
import com.example.demo.repository.FileRepo;
import com.example.demo.utils.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class FileStorageService {
    private final FileRepo fileRepo;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public List<File> save(List<MultipartFile> multipartFiles) {
        List<File> savedFiles = new ArrayList<>();
        if (multipartFiles == null || multipartFiles.isEmpty()) return savedFiles;

        try {
            Path uploadPath = Paths.get(System.getProperty("user.home"), uploadDir);
            Files.createDirectories(uploadPath);

            for (MultipartFile file : multipartFiles) {
                if (file.isEmpty()) continue;

                String originalName = file.getOriginalFilename();
                String keyName = UUID.randomUUID() + "_" + originalName;

                Path target = uploadPath.resolve(keyName);
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

                File fileEntity = File.builder()
                        .orgName(originalName)
                        .key_name(keyName)
                        .size((int) file.getSize())
                        .build();

                fileEntity.setCreatedBy(CurrentUser.getCurrentUser());
                fileRepo.save(fileEntity);
                savedFiles.add(fileEntity);

                log.info("File saved: {}", keyName);
            }

        } catch (IOException e) {
            log.error("Error saving files!", e);
            throw new FileNotFoundException("Error saving files!");
        }

        return savedFiles;
    }

    public void delete(String keyName) {
        if (keyName == null || keyName.equals("default.png")) return;
        try {
            Path path = Paths.get(System.getProperty("user.home"), uploadDir, keyName);
            Files.deleteIfExists(path);
            log.info("File deleted: {}", keyName);
        } catch (IOException e) {
            log.error("Error deleting files {}", keyName, e);
        }
    }

    public void deleteAll(List<File> files) {
        fileRepo.deleteAll(files);
    }

    public List<File> findAllByProduct(Product product) {
        return fileRepo.findAllByProduct(product);
    }
}

