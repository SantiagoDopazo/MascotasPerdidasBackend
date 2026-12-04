package mascotasperdidas.api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicacionRequest(
        @NotNull Species tipoAnimal,
        @NotNull PublicationType estado,
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 2000) String descripcion,
        @NotBlank @Size(max = 100) String zona,
        @NotNull @PastOrPresent LocalDate fecha) {
}