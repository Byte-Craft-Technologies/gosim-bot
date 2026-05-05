package fr.gosim.bot.api.feature.document.application;

import fr.gosim.bot.api.feature.document.application.core.dto.DocumentResponse;

import java.util.List;
import java.util.UUID;

public interface DocumentScrapUseCase {
    DocumentResponse createOrUpdateWebDocument(UUID botId, String url);
    List<DocumentResponse> getDocuments(UUID botId);
    void delete(UUID botId, UUID documentId);
}
