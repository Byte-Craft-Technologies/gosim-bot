package fr.gosim.bot.api.feature.chunk.adapter.out;

import fr.gosim.bot.api.feature.chunk.core.port.out.ChunkDao;
import fr.gosim.bot.api.feature.chunk.entity.DocumentChunk;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChunkDaoAdapter implements ChunkDao {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void save(List<DocumentChunk> chunks) {
        if (chunks.isEmpty()) return;
        String sql = "INSERT INTO document_chunks " +
                     "(id, bot_id, document_id, chunk_index, chunk_text, embedding, metadata, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?::vector, ?, ?)";
        jdbcTemplate.batchUpdate(sql, chunks, chunks.size(), (ps, chunk) -> {
            ps.setObject(1, chunk.getId());
            ps.setObject(2, chunk.getBotId());
            ps.setObject(3, chunk.getDocumentId());
            ps.setInt(4, chunk.getChunkIndex());
            ps.setString(5, chunk.getChunkText());
            ps.setString(6, chunk.getEmbedding().toString());
            ps.setString(7, chunk.getMetadata());
            ps.setTimestamp(8, Timestamp.valueOf(chunk.getCreatedAt()));
        });
    }

    @Override
    public void deleteAllByDocumentId(UUID documentId) {
        jdbcTemplate.update("DELETE FROM document_chunks WHERE document_id = ?", documentId);
    }
}
