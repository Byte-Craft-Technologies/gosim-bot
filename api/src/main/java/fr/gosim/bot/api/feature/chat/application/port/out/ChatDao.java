package fr.gosim.bot.api.feature.chat.application.port.out;

import fr.gosim.bot.api.feature.chat.application.core.entity.Conversation;
import fr.gosim.bot.api.feature.chat.application.core.entity.ConversationKey;
import fr.gosim.bot.api.feature.chat.application.core.entity.Message;

import java.util.Optional;

public interface ChatDao {
    Conversation save(Conversation conversation);
    Conversation saveAndFlush(Conversation conversation);
    void saveMessage(Message message);
    Optional<Conversation> findConversation(ConversationKey key);
    Conversation findOrCreate(ConversationKey key);
}
