package mascotasperdidas.api.dto;

import java.util.List;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record ModerationPreview(String description, String zone, String author, PublicationType type,
        Species species, boolean visible, String coverUrl, List<ReportResponse> reports) {}
