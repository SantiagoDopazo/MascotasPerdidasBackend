package mascotasperdidas.publication;

import java.time.Instant;

public record PublicationFilter(Species species, PublicationType type, String zoneId, String areaId, Instant from, Instant until) {
    public PublicationFilter {
        zoneId = (zoneId == null || zoneId.isBlank()) ? null : zoneId.strip();
    }
}
