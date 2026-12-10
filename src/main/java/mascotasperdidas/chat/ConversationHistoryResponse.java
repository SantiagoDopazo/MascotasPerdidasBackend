package mascotasperdidas.chat;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import mascotasperdidas.api.dto.PageResponse;

public record ConversationHistoryResponse(
        long publicationId, String publicationTitle, boolean publicationActive, String otherUsername,
        @JsonUnwrapped PageResponse<MessageResponse> messages) {
}

