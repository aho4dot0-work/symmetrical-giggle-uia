package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.ec.chat_backend.communication.conversation.application.service.WorkspaceConversationService;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Persists workspace-owned image assets and custom sticker metadata. */
@Service
public class WorkspaceMediaApplicationService {
    private final WorkspaceRepository repository;
    private final WorkspaceAuthorizationService authorization;
    private final WorkspaceConversationService conversationService;

    public WorkspaceMediaApplicationService(WorkspaceRepository repository, WorkspaceAuthorizationService authorization,
            WorkspaceConversationService conversationService) {
        this.repository = repository;
        this.authorization = authorization;
        this.conversationService = conversationService;
    }

    @Transactional
    public Map<String, Object> registerAsset(String workspaceId, String actorId, String kind,
            String name, String storageKey, String mediaType, long fileSize) {
        String normalizedKind = kind == null ? "" : kind.trim().toUpperCase();
        if (!List.of("AVATAR", "COVER", "CHAT_WALLPAPER", "STICKER").contains(normalizedKind)) {
            throw new BadRequestException("UNSUPPORTED_WORKSPACE_MEDIA_KIND", "Unsupported workspace media kind.");
        }
        authorization.requirePermission(workspaceId, actorId,
                "STICKER".equals(normalizedKind)
                        ? WorkspacePermission.MANAGE_STICKERS
                        : WorkspacePermission.MANAGE_WORKSPACE);
        if ("STICKER".equals(normalizedKind) && (name == null || name.isBlank())) {
            throw new BadRequestException("STICKER_NAME_REQUIRED", "A sticker name is required.");
        }
        String assetId = newId();
        repository.insertMediaAsset(assetId, workspaceId, normalizedKind, name,
                storageKey, mediaType, fileSize, actorId);
        String url = "/api/v1/workspaces/" + workspaceId + "/media/" + assetId;
        if ("STICKER".equals(normalizedKind)) {
            repository.insertSticker(newId(), workspaceId, name.trim(), assetId, actorId);
        } else {
            repository.updateWorkspaceMediaUrl(workspaceId, normalizedKind, url);
        }
        Map<String, Object> workspace = repository.findWorkspaceMediaMetadata(workspaceId)
                .orElseThrow(() -> new NotFoundException("WORKSPACE_NOT_FOUND", "Workspace was not found."));
        conversationService.updateWorkspaceMetadata(
                (String) workspace.get("conversationId"),
                (String) workspace.get("name"),
                (String) workspace.get("description"),
                (String) workspace.get("avatarUrl"),
                (String) workspace.get("chatWallpaperUrl"));
        return asset(assetId, workspaceId, actorId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listStickers(String workspaceId, String actorId) {
        authorization.requireMember(workspaceId, actorId);
        return repository.findStickers(workspaceId);
    }

    @Transactional
    public String deleteSticker(String workspaceId, String actorId, String stickerId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_STICKERS);
        Map<String, Object> sticker = repository.findSticker(workspaceId, stickerId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_STICKER_NOT_FOUND", "Workspace sticker was not found."));
        repository.deleteSticker(workspaceId, stickerId);
        repository.deleteMediaAsset(workspaceId, (String) sticker.get("assetId"));
        return (String) sticker.get("storageKey");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> asset(String assetId, String workspaceId, String actorId) {
        authorization.requireMember(workspaceId, actorId);
        return repository.findMediaAsset(workspaceId, assetId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_MEDIA_NOT_FOUND", "Workspace media asset was not found."));
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
