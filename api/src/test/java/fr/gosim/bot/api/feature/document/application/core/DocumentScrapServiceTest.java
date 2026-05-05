package fr.gosim.bot.api.feature.document.application.core;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;
import fr.gosim.bot.api.feature.document.application.core.dto.DocumentResponse;
import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.core.entity.DocumentStatus;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentProcessingPort;
import fr.gosim.bot.api.feature.document.application.port.out.WebCrawlerPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentScrapServiceTest {

    @Mock private WebCrawlerPort webCrawlerPort;
    @Mock private DocumentDao documentDao;
    @Mock private DocumentProcessingPort documentProcessingPort;
    @Mock private BotDao botDao;
    private DocumentScrapService service;

    @BeforeEach
    void setUp() {
        service = new DocumentScrapService(webCrawlerPort, documentDao, documentProcessingPort, botDao);
    }

    @Test
    void createOrUpdateWebDocument_createsNewDocumentWhenNoneExists() {
        UUID botId = UUID.randomUUID();
        Bot bot = Bot.builder().id(botId).name("Test").createdAt(LocalDateTime.now()).build();
        Document saved = Document.builder()
                .id(UUID.randomUUID()).bot(bot).url("https://example.com")
                .fileName("example.com").contentType("text/html")
                .size(100L).status(DocumentStatus.PENDING)
                .createdAt(LocalDateTime.now()).build();

        when(botDao.findById(botId)).thenReturn(Optional.of(bot));
        when(webCrawlerPort.crawl("https://example.com")).thenReturn("Some page content here that is long enough");
        when(documentDao.findWebDocument(botId)).thenReturn(Optional.empty());
        when(documentDao.saveAndFlush(any())).thenReturn(saved);
        when(documentProcessingPort.processAsync(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));

        DocumentResponse result = service.createOrUpdateWebDocument(botId, "https://example.com");

        assertThat(result.status()).isEqualTo(DocumentStatus.PENDING);
        verify(documentDao).saveAndFlush(any());
        verify(documentProcessingPort).processAsync(eq(botId), any(), anyString());
    }

    @Test
    void createOrUpdateWebDocument_throwsWhenBotNotFound() {
        UUID botId = UUID.randomUUID();
        when(botDao.findById(botId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createOrUpdateWebDocument(botId, "https://example.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining(botId.toString());
    }

    @Test
    void createOrUpdateWebDocument_throwsWhenCrawlReturnsEmpty() {
        UUID botId = UUID.randomUUID();
        Bot bot = Bot.builder().id(botId).name("Test").createdAt(LocalDateTime.now()).build();
        when(botDao.findById(botId)).thenReturn(Optional.of(bot));
        when(webCrawlerPort.crawl(any())).thenReturn("");

        assertThatThrownBy(() -> service.createOrUpdateWebDocument(botId, "https://example.com"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void getDocuments_returnsDocumentsForBot() {
        UUID botId = UUID.randomUUID();
        Bot bot = Bot.builder().id(botId).name("Bot").createdAt(LocalDateTime.now()).build();
        List<Document> docs = List.of(
                Document.builder().id(UUID.randomUUID()).bot(bot)
                        .status(DocumentStatus.INDEXED).contentType("text/html")
                        .createdAt(LocalDateTime.now()).build()
        );
        when(documentDao.findAllByBotId(botId)).thenReturn(docs);

        List<DocumentResponse> result = service.getDocuments(botId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(DocumentStatus.INDEXED);
    }

    @Test
    void delete_removesDocumentWhenBotMatches() {
        UUID botId = UUID.randomUUID();
        UUID docId = UUID.randomUUID();
        Bot bot = Bot.builder().id(botId).name("Bot").createdAt(LocalDateTime.now()).build();
        Document doc = Document.builder().id(docId).bot(bot).contentType("text/html")
                .createdAt(LocalDateTime.now()).build();
        when(documentDao.findById(docId)).thenReturn(Optional.of(doc));

        service.delete(botId, docId);

        verify(documentDao).delete(doc);
    }

    @Test
    void delete_doesNothingWhenBotDoesNotMatch() {
        UUID botId = UUID.randomUUID();
        UUID otherBotId = UUID.randomUUID();
        UUID docId = UUID.randomUUID();
        Bot otherBot = Bot.builder().id(otherBotId).name("Other").createdAt(LocalDateTime.now()).build();
        Document doc = Document.builder().id(docId).bot(otherBot).contentType("text/html")
                .createdAt(LocalDateTime.now()).build();
        when(documentDao.findById(docId)).thenReturn(Optional.of(doc));

        service.delete(botId, docId);

        verify(documentDao, org.mockito.Mockito.never()).delete(any());
    }
}
