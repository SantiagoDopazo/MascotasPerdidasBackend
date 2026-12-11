package mascotasperdidas.api.dto;

import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record MapPublication(long id, String title, PublicationType type, Species species,
        double latitude, double longitude, String coverUrl) {}
