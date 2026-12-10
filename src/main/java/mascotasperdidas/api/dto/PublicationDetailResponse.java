package mascotasperdidas.api.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import mascotasperdidas.publication.PetSize;

public record PublicationDetailResponse(
        @JsonUnwrapped PublicacionResponse summary,
        PetSize size,
        String colors,
        String distinctiveMarks,
        String contact,
        String contactPhone,
        String contactEmail) {
}

