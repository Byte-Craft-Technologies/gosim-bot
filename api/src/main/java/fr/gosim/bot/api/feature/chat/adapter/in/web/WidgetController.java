package fr.gosim.bot.api.feature.chat.adapter.in.web;

import fr.gosim.bot.api.feature.chat.application.ChatUseCase;
import fr.gosim.bot.api.feature.chat.application.core.dto.ChatResponse;
import fr.gosim.bot.api.feature.chat.application.core.dto.InitResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/widget")
@RequiredArgsConstructor
public class WidgetController {

    private final ChatUseCase chatUseCase;

    @PostMapping("/init")
    public ResponseEntity<WidgetInitResponse> init(
            @RequestHeader("X-Widget-Key") UUID botId,
            @RequestHeader("X-Visitor-Id") String sessionId) {
        InitResponse init = chatUseCase.init(botId, sessionId);
        List<WidgetMessage> history = init.messages().stream()
                .map(WidgetMessage::from)
                .toList();
        return ResponseEntity.ok(new WidgetInitResponse(history));
    }

    @GetMapping("/chat")
    public ResponseEntity<WidgetChatResponse> chat(
            @RequestHeader("X-Widget-Key") UUID botId,
            @RequestHeader("X-Visitor-Id") String sessionId,
            @RequestParam String query) {
        ChatResponse response = chatUseCase.ask(botId, sessionId, query);
        return ResponseEntity.ok(new WidgetChatResponse(
                WidgetMessage.from(response.userMessage()),
                WidgetMessage.from(response.botMessage())
        ));
    }
}
