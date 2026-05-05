package fr.gosim.bot.api.feature.document.application.core;

import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;
import fr.gosim.bot.api.feature.document.application.core.dto.DocumentResponse;
import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.core.entity.DocumentStatus;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentProcessingPort;
import fr.gosim.bot.api.feature.document.application.port.out.WebCrawlerPort;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DocumentScrapService {

    private final WebCrawlerPort webCrawlerPort;
    private final DocumentDao documentDao;
    private final DocumentProcessingPort documentProcessingPort;
    private final BotDao botDao;

    public DocumentScrapService(WebCrawlerPort webCrawlerPort, DocumentDao documentDao,
                                DocumentProcessingPort documentProcessingPort, BotDao botDao) {
        this.webCrawlerPort = webCrawlerPort;
        this.documentDao = documentDao;
        this.documentProcessingPort = documentProcessingPort;
        this.botDao = botDao;
    }

    public DocumentResponse createOrUpdateWebDocument(UUID botId, String baseUrl) {
        Bot bot = botDao.findById(botId)
                .orElseThrow(() -> new RuntimeException("Bot not found: " + botId));

        String text = webCrawlerPort.crawl(baseUrl);
        if (text == null || text.isBlank()) {
            throw new RuntimeException("Le site n'a retourné aucun contenu exploitable. Essayez un autre URL.");
        }

        Optional<Document> existing = documentDao.findWebDocument(botId);
        Document document;
        if (existing.isEmpty()) {
            document = Document.builder()
                    .bot(bot)
                    .url(baseUrl)
                    .fileName(extractHost(baseUrl))
                    .contentType("text/html")
                    .size((long) text.length())
                    .status(DocumentStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();
            documentDao.saveAndFlush(document);
        } else {
            document = existing.get();
            document.setUrl(baseUrl);
            document.setFileName(extractHost(baseUrl));
            document.setSize((long) text.length());
            document.setStatus(DocumentStatus.PENDING);
            document.setUpdatedAt(LocalDateTime.now());
            documentDao.saveAndFlush(document);
        }

        documentProcessingPort.processAsync(botId, document.getId(), text);
        return DocumentResponse.from(document);
    }

    public List<DocumentResponse> getDocuments(UUID botId) {
        return documentDao.findAllByBotId(botId).stream()
                .map(DocumentResponse::from)
                .toList();
    }

    public void delete(UUID botId, UUID documentId) {
        documentDao.findById(documentId).ifPresent(doc -> {
            if (doc.getBot().getId().equals(botId)) {
                documentDao.delete(doc);
            }
        });
    }

    private String extractHost(String url) {
        try {
            return URI.create(url).getHost();
        } catch (Exception e) {
            return url;
        }
    }
}
