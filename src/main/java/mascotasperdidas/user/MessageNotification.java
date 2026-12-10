package mascotasperdidas.user;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import mascotasperdidas.chat.Message;

@Entity
@DiscriminatorValue("MESSAGE")
public class MessageNotification extends Notification {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", unique = true, updatable = false)
    private Message message;

    protected MessageNotification() {}

    public MessageNotification(Message message, User recipient) {
        super(recipient, message.getSentAt());
        this.message = message;
    }
}

