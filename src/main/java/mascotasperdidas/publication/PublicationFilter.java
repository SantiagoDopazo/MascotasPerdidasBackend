package mascotasperdidas.publication;

import java.time.Instant;

public record PublicationFilter(Species species, PublicationType type, String zone, Instant from, Instant until) {
    public PublicationFilter {
        zone = (zone == null || zone.isBlank()) ? null : zone.strip();
    }
}
