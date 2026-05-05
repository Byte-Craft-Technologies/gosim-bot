package fr.gosim.bot.api.feature.document.adapter.in.web;

import fr.gosim.bot.api.feature.document.application.DocumentScrapUseCase;
import fr.gosim.bot.api.feature.document.application.core.dto.DocumentResponse;
import fr.gosim.bot.api.feature.document.application.core.dto.ScrapabilityCheckResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class DocumentController {

    private static final int MIN_TEXT_LENGTH = 150;
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; ChatbotBot/1.0; +https://chatwise.io)";

    private final DocumentScrapUseCase documentScrapUseCase;

    @PostMapping("/bots/{botId}/documents/website")
    public ResponseEntity<DocumentResponse> scrapeWebsite(
            @PathVariable UUID botId,
            @RequestParam String url) {
        return ResponseEntity.ok(documentScrapUseCase.createOrUpdateWebDocument(botId, url));
    }

    @GetMapping("/bots/{botId}/documents")
    public ResponseEntity<List<DocumentResponse>> getDocuments(@PathVariable UUID botId) {
        return ResponseEntity.ok(documentScrapUseCase.getDocuments(botId));
    }

    @DeleteMapping("/bots/{botId}/documents/{documentId}")
    public ResponseEntity<Void> delete(@PathVariable UUID botId, @PathVariable UUID documentId) {
        documentScrapUseCase.delete(botId, documentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/documents/check-url")
    public ResponseEntity<ScrapabilityCheckResponse> checkUrl(@RequestParam String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(6_000)
                    .get();
            String bodyText = doc.body().text().strip();
            if (bodyText.length() < MIN_TEXT_LENGTH) {
                return ResponseEntity.ok(ScrapabilityCheckResponse.fail(
                        "Le site semble généré côté client (JavaScript). Le scraping récupèrerait peu de contenu."));
            }
            return ResponseEntity.ok(ScrapabilityCheckResponse.ok());
        } catch (Exception e) {
            log.debug("check-url failed for {}: {}", url, e.getMessage());
            return ResponseEntity.ok(ScrapabilityCheckResponse.fail(
                    "Le site est inaccessible ou bloque les robots."));
        }
    }
}
