package fr.gosim.bot.api.feature.chat.adapter.in.web;

import fr.gosim.bot.api.feature.chat.application.ChatUseCase;
import fr.gosim.bot.api.feature.chat.application.core.dto.ChatResponse;
import fr.gosim.bot.api.feature.chat.application.core.dto.InitResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/bots/{botId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatUseCase chatUseCase;

    @GetMapping
    public ResponseEntity<ChatResponse> ask(
            @PathVariable UUID botId,
            @RequestParam String sessionId,
            @RequestParam String query) {
        return ResponseEntity.ok(chatUseCase.ask(botId, sessionId, query));
    }

    @PostMapping("/init")
    public ResponseEntity<InitResponse> init(
            @PathVariable UUID botId,
            @RequestParam String sessionId) {
        return ResponseEntity.ok(chatUseCase.init(botId, sessionId));
    }
}
