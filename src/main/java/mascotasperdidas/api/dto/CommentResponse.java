package mascotasperdidas.api.dto;

import java.time.Instant;
import mascotasperdidas.publication.Comment;

public record CommentResponse(Long id, String text, Instant createdAt, AutorResponse author) {
    public static CommentResponse from(Comment comment) {
        var author = comment.getAuthor();
        return new CommentResponse(comment.getId(), comment.getText(), comment.getCreatedAt(),
                new AutorResponse(author.getId(), author.getName()));
    }
}

