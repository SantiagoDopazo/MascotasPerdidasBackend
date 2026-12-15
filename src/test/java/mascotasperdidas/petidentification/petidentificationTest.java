package mascotasperdidas.petidentification;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import mascotasperdidas.publication.Species;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.multipart.MultipartFile;

@SpringBootTest
@ActiveProfiles("local")
class PetIdentificationTest {

    @Autowired
    private PetIdentification petIdentification;

    private List<MultipartFile> images;

    @BeforeEach
    void setUp() throws IOException {
        Path imagesDirectory = Path.of("src/test/java/mascotasperdidas/petidentification/images");

        try (var files = Files.list(imagesDirectory)) {
            images = files
                .filter(Files::isRegularFile)
                .sorted()
                .map(this::toMultipartFile)
                .toList();
        }

        assertFalse(images.isEmpty(), "No images found in test directory");
    }

    private MultipartFile toMultipartFile(Path path) {
        try {
            return new MockMultipartFile(
                "images",
                path.getFileName().toString(),
                "image/jpeg",
                Files.readAllBytes(path)
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void identifyPet() {
        System.out.println("---------------- IdentifyPet sync ----------------");

        long startTime = System.nanoTime();

        List<PetIdentity> results = petIdentification.identifyPet(
            images,
            Species.DOG
        );

        long endTime = System.nanoTime();

        System.out.println(
            "Execution time: " +
                TimeUnit.NANOSECONDS.toMillis(endTime - startTime) +
                " ms"
        );

        validateResults(results);

    }

    @Test
    void identifyPetAsync() throws Exception {
        System.out.println("---------------- IdentifyPet async ----------------");

        long startTime = System.nanoTime();

        List<PetIdentity> results = petIdentification
            .identifyPetAsync(images, Species.DOG)
            .get(120, TimeUnit.SECONDS);

        long endTime = System.nanoTime();

        System.out.println(
            "Execution time: " +
                TimeUnit.NANOSECONDS.toMillis(endTime - startTime) +
                " ms"
        );

        validateResults(results);
    }

    private void validateResults(List<PetIdentity> results) {
        assertNotNull(results);
        assertEquals(images.size(), results.size());

        for (PetIdentity identity : results) {
            assertNotNull(identity.petTypeDetected());

            assertTrue(
                identity.confidence() >= 0 &&
                    identity.confidence() <= 1
            );

            if (identity.petTypeDetected() == PET_TYPE_DETECTED.DOG) {
                assertNotNull(identity.embedding());
                assertEquals(512, identity.embedding().length);
            }

            if (identity.petTypeDetected() == PET_TYPE_DETECTED.NOT_DETECTED) {
                assertNull(identity.embedding());
            }

            System.out.println("Detected: " + identity.petTypeDetected());
            System.out.println("Confidence: " + identity.confidence());
            System.out.println(
                "Embedding dimensions: " +
                    (identity.embedding() == null
                        ? "null"
                        : identity.embedding().length)
            );
            System.out.println("--------------------------------");
        }
    }
}