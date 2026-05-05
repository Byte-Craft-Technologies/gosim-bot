package fr.gosim.bot.api.feature.bot.application.core;

import fr.gosim.bot.api.feature.bot.application.core.dto.BotResponse;
import fr.gosim.bot.api.feature.bot.application.core.dto.CreateBotRequest;
import fr.gosim.bot.api.feature.bot.application.core.entity.Bot;
import fr.gosim.bot.api.feature.bot.application.port.out.BotDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BotCoreServiceTest {

    @Mock
    private BotDao botDao;
    private BotCoreService service;

    @BeforeEach
    void setUp() {
        service = new BotCoreService(botDao);
    }

    @Test
    void create_savesAndReturnsBotResponse() {
        Bot saved = Bot.builder().id(UUID.randomUUID()).name("Test Bot").createdAt(LocalDateTime.now()).build();
        when(botDao.save(any())).thenReturn(saved);

        BotResponse result = service.create(new CreateBotRequest("Test Bot"));

        assertThat(result.name()).isEqualTo("Test Bot");
        assertThat(result.id()).isEqualTo(saved.getId());
    }

    @Test
    void getById_returnsBotWhenFound() {
        UUID id = UUID.randomUUID();
        Bot bot = Bot.builder().id(id).name("Bot").createdAt(LocalDateTime.now()).build();
        when(botDao.findById(id)).thenReturn(Optional.of(bot));

        BotResponse result = service.getById(id);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Bot");
    }

    @Test
    void getById_throwsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(botDao.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getAll_returnsAllBots() {
        List<Bot> bots = List.of(
                Bot.builder().id(UUID.randomUUID()).name("Bot1").createdAt(LocalDateTime.now()).build(),
                Bot.builder().id(UUID.randomUUID()).name("Bot2").createdAt(LocalDateTime.now()).build()
        );
        when(botDao.findAll()).thenReturn(bots);

        List<BotResponse> result = service.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Bot1");
    }
}
