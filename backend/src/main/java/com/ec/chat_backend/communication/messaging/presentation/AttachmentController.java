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

/**
 * Exposes multipart attachment upload and file retrieval endpoints.
 *
 * <p>Uploaded files are stored beneath the application's local attachment directory;
 * the response contains a generated retrieval URL and attachment metadata.
 */
@RestController
@RequestMapping("/api/v1/communication/attachments")
public class AttachmentController {

    /** Local directory used to store uploaded attachment bytes. */
    private final Path uploadPath = Paths.get("uploads/attachments");

    /**
     * Creates the upload directory when it does not already exist.
     * @throws IOException if the directory cannot be created
     */
    public AttachmentController() throws IOException {
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    /**
     * Stores an uploaded file and returns its generated attachment metadata.
     * @param file multipart file supplied by the client
     * @return attachment metadata and retrieval URL
     * @throws IOException if the upload stream cannot be read or the file cannot be stored
     */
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

    /**
     * Returns the stored attachment bytes for a generated file name.
     * @param fileName generated storage file name
     * @return attachment bytes and detected media type, or HTTP 404 when absent
     * @throws IOException if the file cannot be read or its media type cannot be inspected
     */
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
