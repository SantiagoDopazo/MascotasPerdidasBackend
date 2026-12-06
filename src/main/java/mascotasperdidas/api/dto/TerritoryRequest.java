package mascotasperdidas.api.dto;

import jakarta.validation.constraints.*;
import mascotasperdidas.publication.TerritoryKind;

public record TerritoryRequest(@NotNull TerritoryKind kind, @NotBlank @Size(max = 100) String name,
                               @Size(max = 80) String parentId) {
    public TerritoryRequest {
        name = name == null ? null : name.strip().replaceAll("\\s+", " ");
    }
}

