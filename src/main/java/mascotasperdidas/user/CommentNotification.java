package mascotasperdidas.user;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import mascotasperdidas.publication.Comment;

@Entity
@DiscriminatorValue("COMMENT")
public class CommentNotification extends Notification {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id", unique = true, updatable = false)
    private Comment comment;

    protected CommentNotification() {
    }

    public CommentNotification(Comment comment) {
        super(comment.getPublication().getAuthor(), comment.getCreatedAt());
        this.comment = comment;
    }

    public Comment getComment() { return comment; }
}

