package mascotasperdidas.chat;

import java.time.Instant;
import mascotasperdidas.api.dto.AutorResponse;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.user.User;

public record ConversationResponse(long id, long publicationId, String publicationTitle,
        AutorResponse otherParticipant, Instant createdAt, MessageResponse lastMessage) {
    static ConversationResponse from(Message latest, long userId) {
        Conversation conversation = latest.getConversation();
        Publication publication = conversation.getPublication();
        User other = conversation.getInitiator().getId() == userId
                ? publication.getAuthor() : conversation.getInitiator();
        return new ConversationResponse(conversation.getId(), publication.getId(), publication.getTitle(),
                new AutorResponse(other.getId(), other.getName()), conversation.getCreatedAt(), MessageResponse.from(latest));
    }
}

