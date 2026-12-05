package mascotasperdidas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ZoneRequest(@NotBlank @Size(max = 100) String name,
                          @NotBlank @Size(max = 120) String jurisdiction) {
    public ZoneRequest {
        name = clean(name);
        jurisdiction = clean(jurisdiction);
    }

    private static String clean(String text) {
        return text == null ? null : text.strip().replaceAll("\\s+", " ");
    }
}
