package fr.gosim.bot.api.feature.chunk.application;

import fr.gosim.bot.api.feature.document.application.core.entity.Document;

import java.util.UUID;

public interface ChunkUseCase {
    void chunk(UUID botId, String text, Document document);
}
