package mascotasperdidas.publication;

import java.time.Instant;

public record PublicationFilter(Species species, PublicationType type, String zoneId, Instant from, Instant until) {
    public PublicationFilter {
        zoneId = (zoneId == null || zoneId.isBlank()) ? null : zoneId.strip();
    }
}
