package mascotasperdidas.chat;

import jakarta.persistence.*;
import java.time.Instant;
import mascotasperdidas.user.User;

@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User sender;

    @Column(columnDefinition = "text")
    private String body;

    private Instant sentAt;

    protected Message() {}

    Message(Conversation conversation, User sender, String body) {
        this.conversation = conversation;
        this.sender = sender;
        this.body = body.strip();
        this.sentAt = Instant.now();
    }

    public Long getId() { return id; }
    public Conversation getConversation() { return conversation; }
    public User getSender() { return sender; }
    public String getBody() { return body; }
    public Instant getSentAt() { return sentAt; }
}

