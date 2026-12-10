package mascotasperdidas.api.dto;

import java.time.Instant;

public interface ReportedPublication {
    Long getPublicationId();
    String getTitle();
    long getReportCount();
    Instant getLastReportedAt();
}
