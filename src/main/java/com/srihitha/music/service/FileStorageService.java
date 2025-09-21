package com.srihitha.music.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

  @Value("${app.uploads-dir:uploads/media}")
  private String uploadsDir;

  public String storeFile(MultipartFile file) throws IOException {
    Files.createDirectories(Paths.get(uploadsDir));
    String ext = getExtension(file.getOriginalFilename());
    String filename = UUID.randomUUID().toString() + (ext.isEmpty() ? "" : "." + ext);
    Path target = Paths.get(uploadsDir).resolve(filename);
    try (InputStream in = file.getInputStream()) {
      Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
    }
    return uploadsDir + "/" + filename;
  }

  private String getExtension(String name) {
    if (name == null) return "";
    int i = name.lastIndexOf('.');
    return i == -1 ? "" : name.substring(i + 1);
  }

  public File getFile(String relativePath) {
    return new File(relativePath);
  }
}
