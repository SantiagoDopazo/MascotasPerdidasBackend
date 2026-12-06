package mascotasperdidas.api.dto;

import jakarta.validation.constraints.NotBlank;
import mascotasperdidas.publication.Comment;
import org.hibernate.validator.constraints.CodePointLength;

public record CommentRequest(@NotBlank @CodePointLength(max = Comment.MAX_TEXT_LENGTH) String text) { }

