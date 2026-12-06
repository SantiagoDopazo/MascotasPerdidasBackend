package mascotasperdidas.controllers;

import mascotasperdidas.api.dto.ReportResponse;
import mascotasperdidas.services.ModerationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/moderation")
public class ModerationController {

    private final ModerationService moderationService;

    public ModerationController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> getPendingReports() {
        return ResponseEntity.ok(moderationService.getPendingReports());
    }

    @PostMapping("/reports/{id}/dismiss")
    public ResponseEntity<Void> dismissReport(@PathVariable Long id, Authentication authentication) {
        moderationService.dismissReport(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reports/{id}/reviewed")
    public ResponseEntity<Void> reviewedPublication(@PathVariable Long id, Authentication authentication) {
        moderationService.reviewedPublication(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}