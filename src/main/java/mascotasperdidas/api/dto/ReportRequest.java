package mascotasperdidas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import mascotasperdidas.report.ReportCategory;

public record ReportRequest(
        ReportCategory category,
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 100, message = "El motivo no puede superar los 100 caracteres")
        String reason,

        @Size(max = 1000, message = "La aclaración no puede superar los 1000 caracteres")
        String details
) {
    public ReportRequest {
        // Older clients send only a free-text reason.
        if (category == null) category = ReportCategory.OTHER;
        if (category != ReportCategory.OTHER && reason == null) reason = category.label();
    }
}