package fr.gosim.bot.api.feature.chunk.core.port.in;

import fr.gosim.bot.api.feature.chunk.application.ChunkUseCase;
import fr.gosim.bot.api.feature.chunk.application.EmbeddingUseCase;
import fr.gosim.bot.api.feature.chunk.core.ChunkCoreService;
import fr.gosim.bot.api.feature.chunk.core.port.out.ChunkDao;
import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ChunkPort implements ChunkUseCase {

    private final ChunkCoreService chunkCoreService;

    public ChunkPort(ChunkDao chunkDao, DocumentDao documentDao, EmbeddingModel embeddingModel,
                     @Value("${app.chunking.size:800}") int chunkSize,
                     @Value("${app.chunking.overlap:200}") int overlap) {
        TokenTextSplitter splitter = new TokenTextSplitter(chunkSize, 200, 10, 5000, true);
        this.chunkCoreService = new ChunkCoreService(chunkDao, documentDao, embeddingModel, splitter);
    }

    @Override
    public void chunk(UUID botId, String text, Document document) {
        chunkCoreService.chunkAndSave(botId, text, document);
    }
}
