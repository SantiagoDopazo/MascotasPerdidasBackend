package mascotasperdidas.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(@NotBlank String text) { }

