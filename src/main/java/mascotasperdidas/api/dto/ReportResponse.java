package mascotasperdidas.api.dto;

import java.time.Instant;
import mascotasperdidas.report.ReportCategory;

public record ReportResponse(
        Long id,
        Long publicationId,
        String publicationTitle,
        ReportCategory category,
        String reason,
        String details,
        String reporterEmail,
        Instant createdAt
) {}