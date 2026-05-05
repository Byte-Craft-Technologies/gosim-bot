package fr.gosim.bot.api.feature.document.application.port.out;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface DocumentProcessingPort {
    CompletableFuture<Void> processAsync(UUID botId, UUID documentId, String text);
}
