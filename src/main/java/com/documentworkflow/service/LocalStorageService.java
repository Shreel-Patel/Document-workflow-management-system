package com.documentworkflow.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    private final Path storageRoot;

    public LocalStorageService(@Value("${app.storage.local-path:uploads}") String localPath) {
        this.storageRoot = Path.of(localPath);
    }

    @Override
    public String store(MultipartFile file) throws IOException {
        Files.createDirectories(storageRoot);
        String key = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path target = storageRoot.resolve(key);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return key;
    }
}
