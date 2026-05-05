package fr.gosim.bot.api.feature.chat.application.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ConversationKey implements Serializable {

    @Column(name = "bot_id")
    private UUID botId;

    @Column(name = "session_id")
    private String sessionId;
}
