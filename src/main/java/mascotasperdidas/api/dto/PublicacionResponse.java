package mascotasperdidas.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicacionResponse(
        Long id,
        Species tipoAnimal,
        PublicationType estado,
        String titulo,
        String descripcion,
        String zona,
        LocalDate fecha,
        LocalDateTime fechaCreacion,
        AutorResponse autor,
        List<FotoResponse> fotos) {
}