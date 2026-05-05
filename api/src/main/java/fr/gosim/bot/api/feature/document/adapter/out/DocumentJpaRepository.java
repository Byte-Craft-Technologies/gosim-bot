package fr.gosim.bot.api.feature.document.adapter.out;

import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentJpaRepository extends JpaRepository<Document, UUID> {
    Optional<Document> findByBotIdAndContentType(UUID botId, String contentType);
    List<Document> findAllByBotIdOrderByCreatedAtDesc(UUID botId);
}
