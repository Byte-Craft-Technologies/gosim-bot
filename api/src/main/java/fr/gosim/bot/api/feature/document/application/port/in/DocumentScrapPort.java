package fr.gosim.bot.api.feature.document.application.port.in;

import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;
import fr.gosim.bot.api.feature.document.application.DocumentScrapUseCase;
import fr.gosim.bot.api.feature.document.application.core.DocumentScrapService;
import fr.gosim.bot.api.feature.document.application.core.dto.DocumentResponse;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentProcessingPort;
import fr.gosim.bot.api.feature.document.application.port.out.WebCrawlerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DocumentScrapPort implements DocumentScrapUseCase {

    private final DocumentScrapService documentScrapService;

    public DocumentScrapPort(WebCrawlerPort webCrawlerPort, DocumentDao documentDao,
                             DocumentProcessingPort documentProcessingPort, BotDao botDao) {
        this.documentScrapService = new DocumentScrapService(webCrawlerPort, documentDao, documentProcessingPort, botDao);
    }

    @Override
    public DocumentResponse createOrUpdateWebDocument(UUID botId, String url) {
        return documentScrapService.createOrUpdateWebDocument(botId, url);
    }

    @Override
    public List<DocumentResponse> getDocuments(UUID botId) {
        return documentScrapService.getDocuments(botId);
    }

    @Override
    public void delete(UUID botId, UUID documentId) {
        documentScrapService.delete(botId, documentId);
    }
}
