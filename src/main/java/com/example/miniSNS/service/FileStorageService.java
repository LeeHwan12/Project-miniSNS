package com.example.miniSNS.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    // 🔹 app.upload.dir=C:/demoPJT/miniSNS/uploads 와 연결
    @Value("${app.upload.dir}")
    private String uploadDir;

    // 파일 저장 후, 웹에서 접근 가능한 URL 반환
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("빈 파일은 저장할 수 없습니다.");
        }

        try {
            String originalName = file.getOriginalFilename();
            String ext = "";

            if (originalName != null && originalName.lastIndexOf(".") != -1) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }

            String newFileName = UUID.randomUUID() + ext;

            // 실제 물리 경로: C:/demoPJT/miniSNS/uploads
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            Path filePath = uploadPath.resolve(newFileName);
            file.transferTo(filePath.toFile());

            // 🔹 항상 /uploads/ 로 시작하는 URL 리턴
            return "/uploads/" + newFileName;

        } catch (IOException e) {
            throw new RuntimeException("파일 저장 중 오류 발생", e);
        }
    }
}
