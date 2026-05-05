package fr.gosim.bot.api.feature.document.application.port.out;

import fr.gosim.bot.api.feature.document.application.core.entity.Document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentDao {
    Document save(Document document);
    Document saveAndFlush(Document document);
    Optional<Document> findById(UUID id);
    Optional<Document> findWebDocument(UUID botId);
    List<Document> findAllByBotId(UUID botId);
    void delete(Document document);
}
