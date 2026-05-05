package fr.gosim.bot.api.feature.chunk.core;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import fr.gosim.bot.api.feature.chunk.core.port.out.ChunkDao;
import fr.gosim.bot.api.feature.chunk.entity.DocumentChunk;
import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.core.entity.DocumentStatus;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChunkCoreServiceTest {

    @Mock private ChunkDao chunkDao;
    @Mock private DocumentDao documentDao;
    @Mock private EmbeddingModel embeddingModel;
    private ChunkCoreService service;

    @BeforeEach
    void setUp() {
        TokenTextSplitter splitter = new TokenTextSplitter(800, 200, 10, 5000, true);
        service = new ChunkCoreService(chunkDao, documentDao, embeddingModel, splitter);
    }

    @Test
    void chunkAndSave_splitsTextEmbeddsAndSaves() {
        UUID botId = UUID.randomUUID();
        Bot bot = Bot.builder().id(botId).name("Bot").createdAt(LocalDateTime.now()).build();
        Document doc = Document.builder()
                .id(UUID.randomUUID()).bot(bot)
                .status(DocumentStatus.PROCESSING)
                .createdAt(LocalDateTime.now()).build();

        String text = "This is a test sentence. ".repeat(50);
        float[] fakeEmbedding = new float[1536];
        when(embeddingModel.embed(any(String.class))).thenReturn(fakeEmbedding);

        service.chunkAndSave(botId, text, doc);

        verify(chunkDao).deleteAllByDocumentId(doc.getId());
        ArgumentCaptor<List<DocumentChunk>> captor = ArgumentCaptor.forClass(List.class);
        verify(chunkDao).save(captor.capture());
        assertThat(captor.getValue()).isNotEmpty();
        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.INDEXED);
        assertThat(doc.getChunkCount()).isPositive();
    }
}
