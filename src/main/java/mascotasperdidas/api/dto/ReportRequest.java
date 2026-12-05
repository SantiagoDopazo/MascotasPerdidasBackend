package mascotasperdidas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportRequest(
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 100, message = "El motivo no puede superar los 100 caracteres")
        String reason,

        @Size(max = 1000, message = "La aclaración no puede superar los 1000 caracteres")
        String details
) {}