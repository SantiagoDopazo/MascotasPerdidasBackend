package mascotasperdidas.sighting;

import java.time.Instant;

public record SightingResponse(long id, String username, String zone, Instant seenAt, String landmark, String details) {}
