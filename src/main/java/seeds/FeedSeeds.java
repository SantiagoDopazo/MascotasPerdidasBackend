package seeds;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public class FeedSeeds implements CommandLineRunner {
    private static final Path DEMO = Path.of("demo");
    private static final String DEMO_PASSWORD = "Mascotas-Demo-2026";
    private static final ZoneId ZONE = ZoneId.of("America/Argentina/Buenos_Aires");

    record Example(String title, String description, String species, String type, String size, String colors,
            String distinctiveMarks, double latitude, double longitude, String zoneId, int daysAgo,
            String scenario, List<UUID> photos) {}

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
        db.execute((ConnectionCallback<Void>) connection -> {
            var url = java.net.URI.create(connection.getMetaData().getURL().substring("jdbc:".length()));
            if (!List.of("localhost", "127.0.0.1", "[::1]").contains(url.getHost())
                    || (url.getPort() != -1 && url.getPort() != 5432)
                    || !"/mascotas_perdidas".equals(url.getPath())) {
                throw new IllegalStateException("Las seeds requieren mascotas_perdidas en localhost:5432.");
            }
            return null;
        });
        List<Example> examples = mapper.readValue(DEMO.resolve("publications.json").toFile(), new TypeReference<>() {});
        db.execute("LOCK TABLE users, publications, photos IN SHARE ROW EXCLUSIVE MODE");
        String password = new BCryptPasswordEncoder().encode(DEMO_PASSWORD);
        // Keep the original demo logins available to existing Postman examples.
        user("santiago.dopazo", "santiago.dopazo@pets.com", "USER", password, false);
        long neighbor = user("Astora", "astora@feed.example.invalid", "USER", password, false);
        long luz = user("Luz Demo", "luz@demo.example.invalid", "USER", password, true);
        long tomi = user("Tomi Demo", "tomi@demo.example.invalid", "USER", password, true);
        long admin = user("Moderación Demo", "moderacion@demo.example.invalid", "ADMIN", password, true);

        OffsetDateTime now = OffsetDateTime.now(ZONE);
        DemoActivity activity = new DemoActivity(db, luz, tomi, neighbor, admin);
        for (Example example : examples) {
            long author = example.type().equals("FOUND") ? tomi : luz;
            OffsetDateTime created = now.minusDays(example.daysAgo());
            long publication = reloadPublication(example, author, created);
            if (example.scenario() != null) {
                activity.populate(example.scenario(), publication, created);
            }
        }
    }

    private long reloadPublication(Example example, long author, OffsetDateTime created) throws IOException {
        String cover = photoUrl(example.photos().get(0));
        Long previous = db.queryForObject("SELECT max(publication_id) FROM photos WHERE url = ?", Long.class, cover);
        if (previous != null) {
            // Messages and conversations restrict deletion. Other dependent rows cascade.
            db.update("DELETE FROM messages WHERE conversation_id IN (SELECT id FROM conversations WHERE publication_id = ?)", previous);
            db.update("DELETE FROM conversations WHERE publication_id = ?", previous);
            db.update("DELETE FROM publications WHERE id = ?", previous);
        }
        long id = db.queryForObject("""
                INSERT INTO publications (id, user_id, title, description, species, type, size, colors,
                    distinctive_marks, latitude, longitude, zone_id, date, created_at)
                VALUES (COALESCE(?, nextval(pg_get_serial_sequence('publications','id'))), ?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, previous, author, example.title(), example.description(), example.species(),
                example.type(), example.size(), example.colors(), example.distinctiveMarks(), example.latitude(),
                example.longitude(), example.zoneId(), created.toLocalDate().atStartOfDay(ZONE).toOffsetDateTime(), created);
        for (int position = 0; position < example.photos().size(); position++) {
            UUID photo = example.photos().get(position);
            byte[] jpeg = Files.readAllBytes(DEMO.resolve("photos").resolve(photo + ".jpg"));
            db.update("INSERT INTO photos (publication_id, position, url, jpeg) VALUES (?, ?, ?, ?)",
                    id, position, photoUrl(photo), jpeg);
        }
        return id;
    }

    private long user(String name, String email, String role, String password, boolean resetLogin) {
        String onConflict = resetLogin
                ? "DO UPDATE SET username = excluded.username, password = excluded.password, role = excluded.role, confirmed = true, confirmation_hash = null, confirmation_expires_at = null"
                : "DO NOTHING";
        db.update("INSERT INTO users (username, email, password, role, confirmed) VALUES (?, ?, ?, ?, true) ON CONFLICT (email) "
                + onConflict, name, email, password, role);
        return db.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
    }

    private static String photoUrl(UUID id) {
        return "/api/public/photos/" + id;
    }
}

