package mascotasperdidas.api.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mascotasperdidas.publication.PetSize;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.UniqueElements;

public record PublicacionRequest(
        @NotNull Species tipoAnimal,
        @NotNull PublicationType estado,
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 2000) String descripcion,
        @NotBlank @Size(max = 100) String zona,
        @NotNull LocalDate fecha,
        @NotNull PetSize size,
        @NotBlank String colors,
        String distinctiveMarks,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @UniqueElements List<@NotBlank @Size(max = 500) @URL(regexp = "https?://[^/\\s?#]+(?:[/?#]\\S*)?") String> fotos) {
    public PublicacionRequest {
        fotos = fotos == null ? List.of() : fotos;
    }
}
