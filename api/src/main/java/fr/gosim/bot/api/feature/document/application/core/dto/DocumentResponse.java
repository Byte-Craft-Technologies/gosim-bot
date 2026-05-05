package fr.gosim.bot.api.feature.document.application.core.dto;

import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.core.entity.DocumentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DocumentResponse(
        UUID documentId,
        UUID botId,
        String url,
        String fileName,
        String contentType,
        Long size,
        DocumentStatus status,
        Integer chunkCount,
        LocalDateTime createdAt
) {
    public static DocumentResponse from(Document doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getBot().getId(),
                doc.getUrl(),
                doc.getFileName(),
                doc.getContentType(),
                doc.getSize(),
                doc.getStatus(),
                doc.getChunkCount(),
                doc.getCreatedAt()
        );
    }
}
