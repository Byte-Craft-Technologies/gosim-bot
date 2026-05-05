package fr.gosim.bot.api.feature.chunk.core.port.out;

import fr.gosim.bot.api.feature.chunk.entity.DocumentChunk;

import java.util.List;
import java.util.UUID;

public interface ChunkDao {
    void save(List<DocumentChunk> chunks);
    void deleteAllByDocumentId(UUID documentId);
}
