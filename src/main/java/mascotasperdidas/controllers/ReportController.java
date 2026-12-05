package mascotasperdidas.controllers;

import jakarta.validation.Valid;
import mascotasperdidas.api.dto.ReportRequest;
import mascotasperdidas.services.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/publicaciones")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/{id}/reportes")
    public ResponseEntity<Void> reportPublication(
            @PathVariable Long id,
            @RequestBody @Valid ReportRequest request,
            Authentication authentication) {

        String userEmail = authentication.getName();
        reportService.createReport(id, userEmail, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}