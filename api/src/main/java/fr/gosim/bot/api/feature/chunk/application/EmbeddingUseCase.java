package fr.gosim.bot.api.feature.chunk.application;

import java.util.List;

public interface EmbeddingUseCase {
    List<float[]> embed(List<String> texts);
}
