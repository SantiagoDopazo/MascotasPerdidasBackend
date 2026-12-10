package seeds;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public class FeedSeeds implements CommandLineRunner {
    private static final Path DEMO = Path.of("demo");
    private static final String DEMO_PASSWORD = "Mascotas-Demo-2026";

    record Example(String title, String description, String species, String type, String size, String colors,
            String distinctiveMarks, double latitude, double longitude, String zoneId, OffsetDateTime date,
            OffsetDateTime createdAt, List<UUID> photos) {}

    private final JdbcTemplate db;
    private final ObjectMapper mapper;

    public FeedSeeds(JdbcTemplate db, ObjectMapper mapper) {
        this.db = db;
        this.mapper = mapper;
    }

    public static void main(String[] args) {
        new SpringApplicationBuilder(FeedSeeds.class).web(WebApplicationType.NONE).run(args).close();
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(String... args) throws IOException {
        List<Example> examples = mapper.readValue(DEMO.resolve("publications.json").toFile(), new TypeReference<>() {});
        db.execute("LOCK TABLE users, publications, photos IN SHARE ROW EXCLUSIVE MODE");
        long owner = demoUser("santiago.dopazo", "santiago.dopazo@pets.com");
        long finder = demoUser("Astora", "astora@feed.example.invalid");
        for (Example example : examples) {
            if (example.photos().isEmpty()) {
                throw new IllegalArgumentException("Missing seed cover: " + example.title());
            }
            String cover = photoUrl(example.photos().get(0));
            if (Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS (SELECT FROM photos WHERE url = ?)",
                    Boolean.class, cover))) {
                continue;
            }
            long author = example.type().equals("FOUND") ? finder : owner;
            long publication = db.queryForObject("""
                    INSERT INTO publications (user_id, title, description, species, type, size, colors,
                        distinctive_marks, latitude, longitude, zone_id, date, created_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id
                    """, Long.class, author, example.title(), example.description(), example.species(),
                    example.type(), example.size(), example.colors(), example.distinctiveMarks(),
                    example.latitude(), example.longitude(), example.zoneId(), example.date(), example.createdAt());
            for (int position = 0; position < example.photos().size(); position++) {
                UUID photo = example.photos().get(position);
                byte[] jpeg = Files.readAllBytes(DEMO.resolve("photos").resolve(photo + ".jpg"));
                db.update("INSERT INTO photos (publication_id, position, url, jpeg) VALUES (?, ?, ?, ?)",
                        publication, position, photoUrl(photo), jpeg);
            }
        }
    }

    private long demoUser(String name, String email) {
        db.update("INSERT INTO users (username, email, password) VALUES (?, ?, ?) ON CONFLICT (email) DO NOTHING",
                name, email, new BCryptPasswordEncoder().encode(DEMO_PASSWORD));
        return db.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
    }

    private static String photoUrl(UUID id) {
        return "/api/public/photos/" + id;
    }
}
