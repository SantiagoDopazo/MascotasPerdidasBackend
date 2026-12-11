package mascotasperdidas.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PublicationEdit(
        @NotNull @PositiveOrZero Long revision,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 150) String contact,
        @Size(max = 40) @Pattern(regexp = "(?:\\+|00)[1-9](?:[ ().-]*[0-9]){7,14}") String contactPhone,
        @Size(max = 150) @Email String contactEmail,
        @NotNull Boolean contactPublic) {}
