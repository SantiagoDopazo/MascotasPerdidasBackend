package mascotasperdidas.petidentification;

import com.fasterxml.jackson.annotation.JsonProperty;
import mascotasperdidas.publication.Species;

/// Contains the embedding and the type of the pet in a photo.
/// The embedding is null when no pet could be detected.
public record PetIdentity(
    float[] embedding,
    @JsonProperty("pet_type_detected") PET_TYPE_DETECTED petTypeDetected,
    Float confidence
) {
    void validateFor(Species expected) {
        if (confidence == null || !Float.isFinite(confidence) || confidence < 0 || confidence > 1) {
            throw new IllegalArgumentException("Invalid detection confidence");
        }
        if (petTypeDetected == PET_TYPE_DETECTED.NOT_DETECTED && embedding == null) return;
        if (petTypeDetected == null || !petTypeDetected.name().equals(expected.name())
                || embedding == null || embedding.length != 512) {
            throw new IllegalArgumentException("Invalid pet identification");
        }
        boolean nonzero = false;
        for (float value : embedding) {
            if (!Float.isFinite(value)) throw new IllegalArgumentException("Invalid embedding");
            nonzero |= value != 0;
        }
        if (!nonzero) throw new IllegalArgumentException("Empty embedding");
    }
}

