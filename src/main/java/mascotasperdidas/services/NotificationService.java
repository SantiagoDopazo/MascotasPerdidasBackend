package mascotasperdidas.services;

import mascotasperdidas.publication.Comment;
import mascotasperdidas.chat.Message;
import mascotasperdidas.sighting.Sighting;
import mascotasperdidas.user.SightingNotification;
import mascotasperdidas.user.MessageNotification;
import mascotasperdidas.user.User;
import mascotasperdidas.user.CommentNotification;
import mascotasperdidas.user.NotificationRepository;
import mascotasperdidas.api.dto.NotificationItem;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.user.Notification;
import mascotasperdidas.user.ReadStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public void notifyPublicationAuthor(Comment comment) {
        if (comment.getPublication().getAuthor().getId().equals(comment.getAuthor().getId())) {
            return;
        }
        notifications.save(new CommentNotification(comment));
    }

    public void notifySighting(Sighting sighting, User recipient) {
        notifications.save(new SightingNotification(sighting, recipient));
    }

    public void notifyMessageRecipient(Message message, User recipient) {
        notifications.save(new MessageNotification(message, recipient));
    }

    public PageResponse<NotificationItem> list(long recipientId, int page, int size) {
        return PageResponse.from(notifications.inbox(recipientId, PageRequest.of(page, size)));
    }

    public long unreadCount(long recipientId) {
        return notifications.countByRecipientIdAndReadStatus(recipientId, ReadStatus.UNREAD);
    }

    @Transactional
    public void setStatus(long recipientId, long id, ReadStatus status) {
        Notification notification = notifications.findByIdAndRecipientId(id, recipientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (status == ReadStatus.READ) {
            notification.markAsRead();
        } else {
            notification.markAsUnread();
        }
    }
}

