package fr.gosim.bot.api.feature.chunk.core;

import fr.gosim.bot.api.feature.chunk.core.port.out.ChunkDao;
import fr.gosim.bot.api.feature.chunk.entity.DocumentChunk;
import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.core.entity.DocumentStatus;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ChunkCoreService {

    private final ChunkDao chunkDao;
    private final DocumentDao documentDao;
    private final EmbeddingModel embeddingModel;
    private final TokenTextSplitter tokenTextSplitter;

    public ChunkCoreService(ChunkDao chunkDao, DocumentDao documentDao,
                            EmbeddingModel embeddingModel, TokenTextSplitter tokenTextSplitter) {
        this.chunkDao = chunkDao;
        this.documentDao = documentDao;
        this.embeddingModel = embeddingModel;
        this.tokenTextSplitter = tokenTextSplitter;
    }

    public void chunkAndSave(UUID botId, String text, Document document) {
        List<String> chunks = splitText(text);
        List<float[]> embeddings = embedChunks(chunks);
        List<DocumentChunk> entities = buildChunks(botId, document.getId(), chunks, embeddings);
        chunkDao.deleteAllByDocumentId(document.getId());
        chunkDao.save(entities);
        document.setStatus(DocumentStatus.INDEXED);
        document.setChunkCount(chunks.size());
        documentDao.save(document);
    }

    private List<String> splitText(String text) {
        org.springframework.ai.document.Document doc = new org.springframework.ai.document.Document(text);
        return tokenTextSplitter.split(doc).stream()
                .map(org.springframework.ai.document.Document::getText)
                .toList();
    }

    private List<float[]> embedChunks(List<String> chunks) {
        return chunks.stream()
                .map(embeddingModel::embed)
                .toList();
    }

    private List<DocumentChunk> buildChunks(UUID botId, UUID documentId,
                                             List<String> chunks, List<float[]> embeddings) {
        List<DocumentChunk> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < chunks.size(); i++) {
            result.add(DocumentChunk.builder()
                    .id(UUID.randomUUID())
                    .botId(botId)
                    .documentId(documentId)
                    .chunkIndex(i)
                    .chunkText(chunks.get(i))
                    .embedding(toVectorString(embeddings.get(i)))
                    .metadata("{}")
                    .createdAt(now)
                    .build());
        }
        return result;
    }

    private com.pgvector.PGvector toVectorString(float[] arr) {
        return new com.pgvector.PGvector(arr);
    }
}
