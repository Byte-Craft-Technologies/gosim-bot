package fr.gosim.bot.api.feature.document.adapter.out;

import fr.gosim.bot.api.feature.document.application.core.entity.Document;
import fr.gosim.bot.api.feature.document.application.port.out.DocumentDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DocumentDaoAdapter implements DocumentDao {

    private final DocumentJpaRepository repository;

    @Override
    public Document save(Document document) {
        return repository.save(document);
    }

    @Override
    public Document saveAndFlush(Document document) {
        return repository.saveAndFlush(document);
    }

    @Override
    public Optional<Document> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Document> findWebDocument(UUID botId) {
        return repository.findByBotIdAndContentType(botId, "text/html");
    }

    @Override
    public List<Document> findAllByBotId(UUID botId) {
        return repository.findAllByBotIdOrderByCreatedAtDesc(botId);
    }

    @Override
    public void delete(Document document) {
        repository.delete(document);
    }
}
