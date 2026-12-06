package mascotasperdidas.services;

import mascotasperdidas.publication.Comment;
import mascotasperdidas.user.CommentNotification;
import mascotasperdidas.user.NotificationRepository;
import org.springframework.stereotype.Service;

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
}

