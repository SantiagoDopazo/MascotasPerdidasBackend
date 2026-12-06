package mascotasperdidas.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import mascotasperdidas.publication.Comment;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false, updatable = false)
    private User recipient;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comment_id", nullable = false, unique = true, updatable = false)
    private Comment comment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Notification() {
    }

    public static Notification forComment(Comment comment) {
        Notification notification = new Notification();
        notification.comment = comment;
        notification.createdAt = comment.getCreatedAt();
        notification.recipient = comment.getPublication().getAuthor();
        notification.recipient.addNotification(notification);
        return notification;
    }

    public Long getId() { return id; }
    public User getRecipient() { return recipient; }
    public Comment getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }
}

