package mascotasperdidas.api.dto;

import java.time.LocalDate;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record SimilarPublication(long id, String title, PublicationType type, Species species,
        String zone, LocalDate date, String coverUrl, String photoUrl, double similarity) {}

