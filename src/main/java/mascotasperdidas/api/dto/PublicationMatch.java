package mascotasperdidas.api.dto;

import java.time.LocalDate;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicationMatch(long id, String title, PublicationType type, Species species, String coverUrl,
        AutorResponse author, LocalDate date, int distanceMeters, long daysApart) {}
