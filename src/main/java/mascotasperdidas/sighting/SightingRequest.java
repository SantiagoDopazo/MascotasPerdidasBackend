package mascotasperdidas.sighting;

import java.time.Instant;
import jakarta.validation.constraints.*;

public record SightingRequest(@NotNull @PastOrPresent Instant seenAt, @NotBlank @Size(max = 80) String zoneId,
        @NotBlank @Size(max = 160) String landmark, @NotBlank @Size(max = 500) String details) {}
