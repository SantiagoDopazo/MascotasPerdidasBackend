package mascotasperdidas.chat;

import java.time.Instant;

public record MessageResponse(long id, long conversationId, long senderId, String body, Instant sentAt) {
    static MessageResponse from(Message message) {
        return new MessageResponse(message.getId(), message.getConversation().getId(),
                message.getSender().getId(), message.getBody(), message.getSentAt());
    }
}

