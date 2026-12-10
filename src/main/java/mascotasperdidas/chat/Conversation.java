package mascotasperdidas.chat;

import jakarta.persistence.*;
import java.time.Instant;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.user.User;

@Entity
@Table(name = "conversations")
public class Conversation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Publication publication;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User initiator;

    private Instant createdAt;

    protected Conversation() {}

    Conversation(Publication publication, User initiator) {
        this.publication = publication;
        this.initiator = initiator;
        this.createdAt = Instant.now();
    }

    User otherParticipant(long userId) {
        return initiator.getId() == userId ? publication.getAuthor() : initiator;
    }

    public Long getId() { return id; }
    public Publication getPublication() { return publication; }
    public User getInitiator() { return initiator; }
    public Instant getCreatedAt() { return createdAt; }
}

