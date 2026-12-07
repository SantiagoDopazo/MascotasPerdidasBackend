package mascotasperdidas.api.dto;

import java.time.Instant;

public record ReportResponse(
        Long id,
        Long publicationId,
        String publicationTitle,
        String reason,
        String details,
        String reporterEmail,
        Instant createdAt
) {}