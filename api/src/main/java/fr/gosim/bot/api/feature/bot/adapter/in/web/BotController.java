package fr.gosim.bot.api.feature.bot.adapter.in.web;

import fr.gosim.bot.api.feature.bot.application.BotUseCase;
import fr.gosim.bot.api.feature.bot.application.core.dto.BotResponse;
import fr.gosim.bot.api.feature.bot.application.core.dto.CreateBotRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/bots")
@RequiredArgsConstructor
public class BotController {

    private final BotUseCase botUseCase;

    @PostMapping
    public ResponseEntity<BotResponse> create(@Valid @RequestBody CreateBotRequest request) {
        return ResponseEntity.ok(botUseCase.create(request));
    }

    @GetMapping
    public ResponseEntity<List<BotResponse>> getAll() {
        return ResponseEntity.ok(botUseCase.getAll());
    }

    @GetMapping("/{botId}")
    public ResponseEntity<BotResponse> getById(@PathVariable UUID botId) {
        return ResponseEntity.ok(botUseCase.getById(botId));
    }
}
