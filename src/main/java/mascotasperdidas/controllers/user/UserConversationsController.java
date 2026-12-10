package mascotasperdidas.controllers.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.chat.ConversationHistoryResponse;
import mascotasperdidas.chat.ConversationResponse;
import mascotasperdidas.chat.ConversationService;
import mascotasperdidas.chat.MessageRequest;
import mascotasperdidas.chat.MessageResponse;
import mascotasperdidas.security.UserDetailsImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserConversationsController {
    private final ConversationService conversations;

    public UserConversationsController(ConversationService conversations) {
        this.conversations = conversations;
    }

    @PostMapping("/publications/{publicationId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse contact(@PathVariable long publicationId, @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody MessageRequest request) {
        return conversations.contact(publicationId, principal.getUser(), request.body());
    }

    @PostMapping("/conversations/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse reply(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody MessageRequest request) {
        return conversations.reply(id, principal.getUser(), request.body());
    }

    @GetMapping("/conversations")
    public PageResponse<ConversationResponse> inbox(@AuthenticationPrincipal UserDetailsImpl principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return conversations.inbox(principal.getUser().getId(), PageRequest.of(page, size));
    }

    @GetMapping("/conversations/{id}/messages")
    public ConversationHistoryResponse history(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return conversations.history(id, principal.getUser().getId(), PageRequest.of(page, size));
    }
}

