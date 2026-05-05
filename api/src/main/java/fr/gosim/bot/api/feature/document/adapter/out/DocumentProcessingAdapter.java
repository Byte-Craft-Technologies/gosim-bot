package fr.gosim.bot.api.feature.document.adapter.out;

import fr.gosim.bot.api.common.util.JsonbConverter;
import fr.gosim.bot.api.feature.chunk.application.ChunkUseCase;
import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.core.entity.DocumentStatus;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentProcessingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class DocumentProcessingAdapter implements DocumentProcessingPort {

    private final DocumentDao documentDao;
    private final ChunkUseCase chunkUseCase;

    @Override
    @Async
    public CompletableFuture<Void> processAsync(UUID botId, UUID documentId, String text) {
        Optional<Document> optional = documentDao.findById(documentId);
        if (optional.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        Document document = optional.get();
        try {
            document.setStatus(DocumentStatus.PROCESSING);
            documentDao.save(document);
            chunkUseCase.chunk(botId, text, document);
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            handleError(document, e);
            return CompletableFuture.failedFuture(e);
        }
    }

    private void handleError(Document document, Exception e) {
        log.error("Failed to process document {}", document.getId(), e);
        document.setStatus(DocumentStatus.FAILED);
        Map<String, String> meta = new HashMap<>();
        meta.put("error_message", e.getMessage());
        meta.put("error_type", e.getClass().getSimpleName());
        meta.put("failed_at", LocalDateTime.now().toString());
        document.setMetadata(JsonbConverter.toJson(meta));
        documentDao.save(document);
    }
}
