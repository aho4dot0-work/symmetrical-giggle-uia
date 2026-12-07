package com.ec.chat_backend.communication.messaging.presentation;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/communication/attachments")
public class AttachmentController {

    private final Path uploadPath = Paths.get("uploads/attachments");

    public AttachmentController() throws IOException {
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentDto> uploadAttachment(@RequestParam("file") MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String fileName = UUID.randomUUID().toString() + "_" + originalFileName;
        
        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, uploadPath.resolve(fileName));
        }

        String mediaType = file.getContentType();
        String url = "/api/v1/communication/attachments/files/" + fileName;
        
        AttachmentDto dto = AttachmentDto.builder()
                .id(UUID.randomUUID().toString().replace("-", ""))
                .type("FILE") // Default to FILE, frontend can specify if it's MEDIA
                .mediaType(mediaType)
                .url(url)
                .fileName(originalFileName)
                .fileSize(file.getSize())
                .build();
                
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/files/{fileName}")
    public ResponseEntity<byte[]> getAttachment(@PathVariable String fileName) throws IOException {
        Path path = uploadPath.resolve(fileName);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = Files.readAllBytes(path);
        String contentType = Files.probeContentType(path);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                .header("Content-Disposition", "attachment; filename=\"" + fileName.substring(fileName.indexOf("_") + 1) + "\"")
                .body(content);
    }
}
