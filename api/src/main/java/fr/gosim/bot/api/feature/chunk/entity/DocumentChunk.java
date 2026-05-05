package fr.gosim.bot.api.feature.chunk.entity;

import com.pgvector.PGvector;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentChunk {
    private UUID id;
    private UUID botId;
    private UUID documentId;
    private int chunkIndex;
    private String chunkText;
    private PGvector embedding;
    private String metadata;
    private LocalDateTime createdAt;
}
