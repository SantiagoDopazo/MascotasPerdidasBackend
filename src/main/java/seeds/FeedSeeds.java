package seeds;

import java.time.Instant;
import java.util.List;
import mascotasperdidas.publication.Location;
import mascotasperdidas.publication.ZoneRepository;
import mascotasperdidas.publication.PetCharacteristics;
import mascotasperdidas.publication.PetSize;
import mascotasperdidas.publication.Photo;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
@EntityScan(basePackageClasses = {User.class, Publication.class})
@EnableJpaRepositories(basePackageClasses = {UserRepository.class, PublicationRepository.class})
public class FeedSeeds implements CommandLineRunner {
    private static final String DEMO_PASSWORD = "Mascotas-Demo-2026";

    private final UserRepository users;
    private final PublicationRepository publications;

    private final ZoneRepository zones;

    public FeedSeeds(UserRepository users, PublicationRepository publications, ZoneRepository zones) {
        this.zones = zones;
        this.users = users;
        this.publications = publications;
    }

    public static void main(String[] args) {
        new SpringApplicationBuilder(FeedSeeds.class).web(WebApplicationType.NONE).run(args).close();
    }

    @Override
    @Transactional
    public void run(String... args) {
        var encoder = new BCryptPasswordEncoder();
        var santiago = users.save(new User("santiago.dopazo", "santiago.dopazo@pets.com", encoder.encode(DEMO_PASSWORD)));
        var astora = users.save(new User("Astora", "astora@feed.example.invalid", encoder.encode(DEMO_PASSWORD)));

        publications.save(new Publication(astora, PublicationType.FOUND, "Perro en Boedo", "Mestizo sin collar cerca de la plaza.",
                new PetCharacteristics(Species.DOG, PetSize.MEDIUM, "Marrón", ""),
                new Location(-34.630, -58.416, zones.getReferenceById("caba-boedo")), Instant.parse("2026-11-08T19:30:00Z"), List.of()));
        publications.save(new Publication(santiago, PublicationType.LOST, "Mora en Almagro", "Gata negra con una pata blanca.",
                new PetCharacteristics(Species.CAT, PetSize.SMALL, "Negro y blanco", ""),
                new Location(-34.600, -58.421, zones.getReferenceById("caba-almagro")), Instant.parse("2026-11-09T17:00:00Z"), List.of()));
        publications.save(new Publication(santiago, PublicationType.LOST, "Luna en Almagro", "Labradora con collar azul.",
                new PetCharacteristics(Species.DOG, PetSize.LARGE, "Dorado", ""),
                new Location(-34.604, -58.422, zones.getReferenceById("caba-almagro")), Instant.parse("2026-11-11T02:55:00Z"),
                List.of(new Photo("https://example.org/mascotas/luna-frente.jpg"),
                        new Photo("https://example.org/mascotas/luna-collar.jpg"))));
        publications.save(new Publication(astora, PublicationType.FOUND, "Gato en Caballito", "Se acercó a la puerta de casa.",
                new PetCharacteristics(Species.CAT, PetSize.SMALL, "Atigrado", ""),
                new Location(-34.618, -58.443, zones.getReferenceById("caba-caballito")), Instant.parse("2026-11-11T03:05:00Z"),
                List.of(new Photo("https://example.org/mascotas/gato.jpg"))));

        var toby = new Publication(santiago, PublicationType.LOST, "Toby volvió a casa", "Su familia ya lo encontró.",
                new PetCharacteristics(Species.DOG, PetSize.MEDIUM, "Blanco", ""),
                new Location(-34.606, -58.425, zones.getReferenceById("caba-almagro")), Instant.parse("2026-11-10T13:00:00Z"), List.of());
        toby.close();
        publications.save(toby);

        var withdrawn = new Publication(astora, PublicationType.FOUND, "Aviso cancelado", "El autor retiró el aviso.",
                new PetCharacteristics(Species.CAT, PetSize.SMALL, "Gris", ""),
                new Location(-34.620, -58.440, zones.getReferenceById("caba-caballito")), Instant.parse("2026-11-11T11:30:00Z"), List.of());
        withdrawn.cancel();
        publications.save(withdrawn);
    }
}

