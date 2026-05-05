package fr.gosim.bot.api.feature.chat.application.core;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.UUID;

public class RagSearchCoreService {

    private final EmbeddingModel embeddingModel;
    private final JdbcTemplate jdbcTemplate;

    public RagSearchCoreService(EmbeddingModel embeddingModel, JdbcTemplate jdbcTemplate) {
        this.embeddingModel = embeddingModel;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> search(UUID botId, String query, int limit, double threshold) {
        float[] queryEmbedding = embeddingModel.embed(query);
        String pgVector = "[" + floatArrayToString(queryEmbedding) + "]";
        String sql = """
                SELECT chunk_text
                FROM document_chunks
                WHERE bot_id = ?::uuid
                  AND 1 - (embedding <=> ?::vector) > ?
                ORDER BY embedding <=> ?::vector
                LIMIT ?
                """;
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> rs.getString("chunk_text"),
                botId, pgVector, threshold, pgVector, limit);
    }

    private String floatArrayToString(float[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(arr[i]);
        }
        return sb.toString();
    }
}
