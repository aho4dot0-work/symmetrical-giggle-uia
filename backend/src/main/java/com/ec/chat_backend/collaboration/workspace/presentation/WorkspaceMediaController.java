package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.application.WorkspaceMediaApplicationService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.util.Iterator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Uploads and serves workspace-owned images, including custom workspace stickers. */
@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}")
public class WorkspaceMediaController {
    private static final long MAX_IMAGE_BYTES = 8L * 1024L * 1024L;
    private final Path uploadDirectory;
    private final WorkspaceMediaApplicationService mediaService;

    public WorkspaceMediaController(
            @Value("${app.storage.workspace-directory:uploads/workspaces}") String uploadDirectory,
            WorkspaceMediaApplicationService mediaService) throws IOException {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
        this.mediaService = mediaService;
        Files.createDirectories(this.uploadDirectory);
    }

    @PostMapping(value = "/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String workspaceId,
            @RequestParam("kind") String kind,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > MAX_IMAGE_BYTES) {
            throw new BadRequestException("INVALID_WORKSPACE_IMAGE",
                    "Workspace images must be non-empty and no larger than 8 MiB.");
        }
        String mediaType = file.getContentType();
        String extension = extensionFor(mediaType);
        if (extension == null) {
            throw new BadRequestException("UNSUPPORTED_WORKSPACE_IMAGE",
                    "Only PNG, JPEG, and GIF images are supported.");
        }

        String workspaceDirectory = validateWorkspaceId(workspaceId);
        Path directory = uploadDirectory.resolve(workspaceDirectory).normalize();
        if (!directory.startsWith(uploadDirectory)) {
            throw new BadRequestException("INVALID_WORKSPACE_MEDIA_PATH", "Invalid workspace media path.");
        }
        Files.createDirectories(directory);
        String storageKey = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path destination = directory.resolve(storageKey).normalize();
        if (!destination.startsWith(directory)) {
            throw new BadRequestException("INVALID_WORKSPACE_MEDIA_PATH", "Invalid workspace media path.");
        }

        try (var input = file.getInputStream()) {
            Files.copy(input, destination);
        }
        try {
            validateImage(destination, extension);
            Map<String, Object> stored = mediaService.registerAsset(
                    workspaceId, jwt.getSubject(), kind, name, storageKey, mediaType, file.getSize());
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("id", stored.get("id"));
            response.put("workspaceId", workspaceId);
            response.put("mediaKind", stored.get("mediaKind"));
            response.put("displayName", stored.get("displayName"));
            response.put("mediaType", stored.get("mediaType"));
            response.put("fileSize", stored.get("fileSize"));
            response.put("url", "/api/v1/workspaces/" + workspaceId + "/media/" + stored.get("id"));
            return ResponseEntity.status(201).body(response);
        } catch (RuntimeException | IOException exception) {
            Files.deleteIfExists(destination);
            throw exception;
        }
    }

    @GetMapping("/media/{assetId}")
    public ResponseEntity<byte[]> get(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String workspaceId,
            @PathVariable String assetId) throws IOException {
        Map<String, Object> asset = mediaService.asset(assetId, workspaceId, jwt.getSubject());
        Path file = resolvePath(workspaceId, (String) asset.get("storageKey"));
        if (!Files.isRegularFile(file)) {
            throw new NotFoundException("WORKSPACE_MEDIA_FILE_NOT_FOUND", "Workspace media file was not found.");
        }
        MediaType mediaType = MediaType.parseMediaType((String) asset.get("mediaType"));
        return ResponseEntity.ok().contentType(mediaType).body(Files.readAllBytes(file));
    }

    @GetMapping("/stickers")
    public ResponseEntity<java.util.List<Map<String, Object>>> listStickers(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(mediaService.listStickers(workspaceId, jwt.getSubject()));
    }

    @DeleteMapping("/stickers/{stickerId}")
    public ResponseEntity<Void> deleteSticker(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String workspaceId,
            @PathVariable String stickerId) throws IOException {
        String storageKey = mediaService.deleteSticker(workspaceId, jwt.getSubject(), stickerId);
        Files.deleteIfExists(resolvePath(workspaceId, storageKey));
        return ResponseEntity.noContent().build();
    }


    private void validateImage(Path imagePath, String expectedExtension) throws IOException {
        try (ImageInputStream imageStream = ImageIO.createImageInputStream(imagePath.toFile())) {
            if (imageStream == null) {
                throw new BadRequestException("INVALID_WORKSPACE_IMAGE", "Uploaded file is not a supported image.");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageStream);
            if (!readers.hasNext()) {
                throw new BadRequestException("INVALID_WORKSPACE_IMAGE", "Uploaded file is not a supported image.");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageStream, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 8192 || height > 8192
                        || (long) width * height > 40_000_000L) {
                    throw new BadRequestException("WORKSPACE_IMAGE_DIMENSIONS_EXCEEDED",
                            "Workspace image dimensions exceed the supported limit.");
                }
                String actualFormat = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                boolean matches = switch (expectedExtension) {
                    case "jpg" -> "jpeg".equals(actualFormat) || "jpg".equals(actualFormat);
                    case "png" -> "png".equals(actualFormat);
                    case "gif" -> "gif".equals(actualFormat);
                    default -> false;
                };
                if (!matches) {
                    throw new BadRequestException("WORKSPACE_IMAGE_TYPE_MISMATCH",
                            "The uploaded image content does not match its declared media type.");
                }
            } finally {
                reader.dispose();
            }
        }
    }

    private String extensionFor(String mediaType) {
        if (MediaType.IMAGE_PNG_VALUE.equalsIgnoreCase(mediaType)) return "png";
        if (MediaType.IMAGE_JPEG_VALUE.equalsIgnoreCase(mediaType)) return "jpg";
        if (MediaType.IMAGE_GIF_VALUE.equalsIgnoreCase(mediaType)) return "gif";
        return null;
    }

    private String validateWorkspaceId(String workspaceId) {
        if (workspaceId == null || !workspaceId.matches("[a-fA-F0-9]{32}")) {
            throw new BadRequestException("INVALID_WORKSPACE_ID", "Workspace identifier is invalid.");
        }
        return workspaceId;
    }

    private Path resolvePath(String workspaceId, String storageKey) {
        String safeWorkspaceId = validateWorkspaceId(workspaceId);
        if (storageKey == null || !storageKey.matches("[a-fA-F0-9]{32}\\.(png|jpg|gif)")) {
            throw new BadRequestException("INVALID_WORKSPACE_MEDIA_KEY", "Workspace media key is invalid.");
        }
        Path directory = uploadDirectory.resolve(safeWorkspaceId).normalize();
        Path file = directory.resolve(storageKey).normalize();
        if (!directory.startsWith(uploadDirectory) || !file.startsWith(directory)) {
            throw new BadRequestException("INVALID_WORKSPACE_MEDIA_PATH", "Invalid workspace media path.");
        }
        return file;
    }
}
