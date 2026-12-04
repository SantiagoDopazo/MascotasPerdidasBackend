package mascotasperdidas.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicacionResponse(
        Long id,
        Species species,
        PublicationType type,
        String title,
        String description,
        String zone,
        LocalDate occurredOn,
        LocalDateTime createdAt,
        AutorResponse author,
        List<FotoResponse> photos) {
}