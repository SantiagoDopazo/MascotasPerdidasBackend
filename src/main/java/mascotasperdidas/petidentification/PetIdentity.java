package mascotasperdidas.petidentification;

import com.fasterxml.jackson.annotation.JsonProperty;

/// Contains the embedding and the type of the pet (PET_TYPE) in a photo
/// @param embedding the embedding of the pet in the photo (null if no pet detected)
/// @param petTypeDetected the type of the pet detected by the AI (DOG, CAT or NOT_DETECTED).
///             It is NOT_DETECTED if it wasn't possible to detect any dog or cat in the photo
/// @param confidence The confidence with which the AI detected (or failed to detect) the pet in the images
public record PetIdentity(
    float[] embedding,
    @JsonProperty("pet_type_detected")
    PET_TYPE_DETECTED petTypeDetected,
    float confidence
) { }
