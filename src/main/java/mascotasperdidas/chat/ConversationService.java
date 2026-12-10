package mascotasperdidas.chat;

import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.user.User;
import mascotasperdidas.services.NotificationService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConversationService {
    private final PublicationRepository publications;
    private final ConversationRepository conversations;
    private final MessageRepository messages;

    private final NotificationService notifications;

    public ConversationService(PublicationRepository publications, ConversationRepository conversations,
            MessageRepository messages, NotificationService notifications) {
        this.notifications = notifications;
        this.publications = publications;
        this.conversations = conversations;
        this.messages = messages;
    }

    @Transactional
    public MessageResponse contact(long publicationId, User sender, String body) {
        Publication publication = publications.findByIdForUpdate(publicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (publication.getAuthor().getId().equals(sender.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot contact yourself");
        }
        Conversation conversation = conversations.findByPublicationIdAndInitiatorId(publicationId, sender.getId())
                .orElseGet(() -> {
                    if (!publication.isPubliclyVisible()) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Publication is unavailable");
                    }
                    return conversations.save(new Conversation(publication, sender));
                });
        return saveMessage(conversation, sender, body);
    }

    @Transactional
    public MessageResponse reply(long conversationId, User sender, String body) {
        return saveMessage(forParticipant(conversationId, sender.getId()), sender, body);
    }

    @Transactional(readOnly = true)
    public PageResponse<ConversationResponse> inbox(long userId, Pageable pageable) {
        return PageResponse.from(messages.findLatestForParticipant(userId, pageable)
                .map(latest -> ConversationResponse.from(latest, userId)));
    }

    @Transactional(readOnly = true)
    public ConversationHistoryResponse history(long id, long userId, Pageable pageable) {
        Conversation conversation = forParticipant(id, userId);
        Publication publication = conversation.getPublication();
        var page = messages.findByConversationIdOrderByIdDesc(id, pageable).map(MessageResponse::from);
        return new ConversationHistoryResponse(publication.getId(), publication.getTitle(), publication.isPubliclyVisible(),
                conversation.otherParticipant(userId).getName(), PageResponse.from(page));
    }

    private MessageResponse saveMessage(Conversation conversation, User sender, String body) {
        Message message = messages.save(new Message(conversation, sender, body));
        notifications.notifyMessageRecipient(message, conversation.otherParticipant(sender.getId()));
        return MessageResponse.from(message);
    }

    private Conversation forParticipant(long id, long userId) {
        return conversations.findForParticipant(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

