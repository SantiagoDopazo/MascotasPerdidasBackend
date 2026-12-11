package mascotasperdidas.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import mascotasperdidas.publication.ClosureOutcome;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicacionResponse(
        Long id,
        Species species,
        PublicationType type,
        String title,
        String description,
        String zoneId,
        String zone,
        double latitude,
        double longitude,
        LocalDate date,
        LocalDateTime createdAt,
        AutorResponse author,
        List<FotoResponse> photos,
        @JsonInclude(JsonInclude.Include.NON_NULL) String status,
        @JsonInclude(JsonInclude.Include.NON_NULL) String moderationStatus,
        @JsonInclude(JsonInclude.Include.NON_NULL) ClosureOutcome closureOutcome) {
}
