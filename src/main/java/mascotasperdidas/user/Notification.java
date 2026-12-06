package mascotasperdidas.user;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "notifications")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
public abstract class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false, updatable = false)
    private User recipient;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "read_status", nullable = false)
    private ReadStatus readStatus = ReadStatus.UNREAD;

    protected Notification() {
    }

    protected Notification(User recipient, Instant createdAt) {
        this.recipient = Objects.requireNonNull(recipient);
        this.createdAt = Objects.requireNonNull(createdAt);
        recipient.addNotification(this);
    }

    public void markAsRead() { readStatus = ReadStatus.READ; }
    public void markAsUnread() { readStatus = ReadStatus.UNREAD; }

    public Long getId() { return id; }
    public User getRecipient() { return recipient; }
    public Instant getCreatedAt() { return createdAt; }
    public ReadStatus getReadStatus() { return readStatus; }
}

