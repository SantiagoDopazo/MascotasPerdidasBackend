package mascotasperdidas.api.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mascotasperdidas.publication.PetSize;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.UniqueElements;

public record PublicacionRequest(
        @NotNull Species species,
        @NotNull PublicationType type,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 150) String contact,
        @Size(max = 40) @Pattern(regexp = "(?:\\+|00)[1-9](?:[ ().-]*[0-9]){7,14}") String contactPhone,
        @Size(max = 150) @Email String contactEmail,
        boolean contactPublic,
        @NotBlank @Size(max = 100) String zoneId,
        @NotNull LocalDate date,
        @NotNull PetSize size,
        @NotBlank String colors,
        String distinctiveMarks,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @UniqueElements List<@NotBlank @Size(max = 500) @URL(regexp = "https?://[^/\\s?#]+(?:[/?#]\\S*)?") String> photos) {
    public PublicacionRequest {
        photos = photos == null ? List.of() : photos;
    }
}

