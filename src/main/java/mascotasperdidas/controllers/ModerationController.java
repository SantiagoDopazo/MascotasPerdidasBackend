package mascotasperdidas.controllers;

import mascotasperdidas.api.dto.ReportResponse;
import mascotasperdidas.report.ReportCategory;
import mascotasperdidas.api.dto.ModerationPreview;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.ReportedPublication;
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

    @GetMapping("/publications")
    public PageResponse<ReportedPublication> publications(@RequestParam(defaultValue = "") String term,
            @RequestParam(defaultValue = "false") boolean repeated, @RequestParam(defaultValue = "false") boolean byCount,
            @RequestParam(required = false) ReportCategory category, @RequestParam(defaultValue = "0") int page) {
        return moderationService.pendingPublications(term, category, repeated, byCount, page);
    }

    @GetMapping("/publications/{id}")
    public ModerationPreview preview(@PathVariable long id) {
        return moderationService.preview(id);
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
    public ResponseEntity<Void> withdrawPublication(@PathVariable Long id, Authentication authentication) {
        moderationService.withdrawPublication(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}