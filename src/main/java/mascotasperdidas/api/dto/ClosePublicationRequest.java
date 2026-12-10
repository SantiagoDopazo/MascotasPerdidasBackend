package mascotasperdidas.api.dto;

import jakarta.validation.constraints.NotNull;
import mascotasperdidas.publication.ClosureOutcome;

public record ClosePublicationRequest(@NotNull ClosureOutcome outcome) {}
