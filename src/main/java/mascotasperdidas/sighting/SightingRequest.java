package mascotasperdidas.sighting;

import java.time.Instant;
import jakarta.validation.constraints.*;

public record SightingRequest(@NotNull @PastOrPresent Instant seenAt, @Size(max = 80) String zoneId,
        @NotBlank @Size(max = 160) String landmark, @NotBlank @Size(max = 500) String details,
        @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @DecimalMin("-180") @DecimalMax("180") Double longitude) {}
