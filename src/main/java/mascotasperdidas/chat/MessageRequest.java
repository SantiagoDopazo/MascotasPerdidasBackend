package mascotasperdidas.chat;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.CodePointLength;

public record MessageRequest(@NotBlank @CodePointLength(max = 2000) String body) {}

