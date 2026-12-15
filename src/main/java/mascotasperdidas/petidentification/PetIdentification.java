package mascotasperdidas.petidentification;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import mascotasperdidas.publication.Species;
import org.springframework.core.io.Resource;


/// Identify a pet from a photo using AI and returns their
/// embedding and the type of pet detected (DOG, CAT or NOT_DETECTED)
public interface PetIdentification {

    /// Generates the embeddings of the pet from a list of .jpg images converted to a sequence of bytes
    /// @param images the list of .jpg images, each with a filename
    /// @param petType the type of the pet, if it's a DOG or a CAT
    /// @return the embedding and the type of pet detected (DOG, CAT or NOT_DETECTED)
    List<PetIdentity> identifyPet(List<Resource> images, Species petType);


    /// Generates the embeddings of the pet from a list of .jpg images converted to a sequence of bytes
    /// @param images the list of pet images, each one in Resource format
    /// @param petType the type of the pet, if it's a DOG or a CAT
    /// @return the embedding and the type of pet detected (DOG, CAT or NOT_DETECTED), in an async format (using CompletableFuture)
    CompletableFuture<List<PetIdentity>> identifyPetAsync(List<Resource> images, Species petType);
}

