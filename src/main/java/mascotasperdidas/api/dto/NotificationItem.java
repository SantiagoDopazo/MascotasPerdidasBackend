package mascotasperdidas.api.dto;

import java.time.Instant;

public interface NotificationItem {
    Long getId();
    String getType();
    String getReadStatus();
    Instant getCreatedAt();
    String getActor();
    String getPublicationTitle();
    Long getActivePublicationId();
    Long getConversationId();
    Long getSightingId();
    String getLandmark();
    Instant getSeenAt();
}

