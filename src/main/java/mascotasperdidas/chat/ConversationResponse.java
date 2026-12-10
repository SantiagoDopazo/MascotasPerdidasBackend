package mascotasperdidas.chat;

import java.time.Instant;
import mascotasperdidas.api.dto.AutorResponse;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.user.User;

public record ConversationResponse(long id, long publicationId, String publicationTitle, boolean publicationActive,
        AutorResponse otherParticipant, Instant createdAt, MessageResponse lastMessage) {
    static ConversationResponse from(Message latest, long userId) {
        Conversation conversation = latest.getConversation();
        Publication publication = conversation.getPublication();
        User other = conversation.otherParticipant(userId);
        return new ConversationResponse(conversation.getId(), publication.getId(), publication.getTitle(), publication.isPubliclyVisible(),
                new AutorResponse(other.getId(), other.getName()), conversation.getCreatedAt(), MessageResponse.from(latest));
    }
}

