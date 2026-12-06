package mascotasperdidas.controllers.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import mascotasperdidas.api.dto.NotificationItem;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.security.UserDetailsImpl;
import mascotasperdidas.services.NotificationService;
import mascotasperdidas.user.ReadStatus;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/notifications")
public class UserNotificationsController {
    public record StatusRequest(@NotNull ReadStatus readStatus) {}
    public record CountResponse(long unreadCount) {}

    private final NotificationService service;

    public UserNotificationsController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<NotificationItem> list(@AuthenticationPrincipal UserDetailsImpl principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(principal.getUser().getId(), page, size);
    }

    @GetMapping("/unread-count")
    public CountResponse unreadCount(@AuthenticationPrincipal UserDetailsImpl principal) {
        return new CountResponse(service.unreadCount(principal.getUser().getId()));
    }

    @PutMapping("/{id}/read-status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setStatus(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable long id,
            @Valid @RequestBody StatusRequest request) {
        service.setStatus(principal.getUser().getId(), id, request.readStatus());
    }
}

