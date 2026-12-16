package seeds;

import static mascotasperdidas.publication.PetSize.*;
import static mascotasperdidas.publication.PublicationType.*;
import static mascotasperdidas.publication.Species.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import mascotasperdidas.publication.PetSize;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;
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
    private static final String DEMO_PASSWORD = "pets1234";
    private static final ZoneId ZONE = ZoneId.of("America/Argentina/Buenos_Aires");

    private record Post(long id, long author, OffsetDateTime created) {}

    private final JdbcTemplate db;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public FeedSeeds(JdbcTemplate db) {
        this.db = db;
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
        if (List.of(args).contains("--replace-data")) {
            // Only the explicit local reset replaces accounts and activity. Keep the territorial catalog.
            db.execute("""
                    TRUNCATE pending_registrations, notifications, messages, conversations, comments,
                        sightings, reports, photos, publications, users
                    """);
        } else {
            db.execute("LOCK TABLE users, publications, photos IN SHARE ROW EXCLUSIVE MODE");
        }

        long santiago = user("santiago.dopazo", "ADMIN");
        long melina = user("melina", "USER");
        long juli = user("juli", "USER");
        long aylen = user("aylen", "USER");
        long gaston = user("gaston", "USER");

        // Nagini and Fiona each have two different authors and disjoint sets of photos.
        OffsetDateTime now = OffsetDateTime.now(ZONE);
        Post nagini = post(melina, now.minusDays(4), "Nagini", CAT, LOST, MEDIUM,
                "Nagini salió por el patio. Suele esconderse cuando escucha autos.",
                "Gris", "Pelaje corto y parejo", "caba-almagro", -34.6038, -58.4197,
                "68ff6398-e6fa-4c55-9007-71b652ccdfcb", "ccc3bea1-dd52-410d-80f1-85e787de884f",
                "a7eba920-eafb-45e3-9878-6ea2fefda8c5");
        Post milo = post(melina, now.minusDays(10), "Milo", DOG, FOUND, SMALL,
                "Encontramos a Milo caminando por la vereda. Podemos coordinar para que su familia lo reconozca.",
                "Blanco", "Pelo ondulado", "caba-villa-crespo", -34.5991, -58.4398,
                "f21e710c-ca55-43e5-83c6-1455706dd5bf", "429c06a7-55de-48f6-a719-ff100bbf592d",
                "5230e43d-f336-4a16-a3a8-f0d540c07336");
        Post freya = post(melina, now.minusDays(18), "Freya", DOG, LOST, LARGE,
                "Freya se soltó durante el paseo. Si la ven, avisen en qué esquina y a qué hora.",
                "Negro y fuego", "Marcas claras sobre los ojos", "caba-boedo", -34.6269, -58.416,
                "095e883f-a3dd-4fcd-9780-f1e2f82454a1", "c3b24ab4-0b7b-475e-b785-ddaf6267cd6e");

        post(juli, now.minusDays(1), "Gata gris en Almagro", CAT, FOUND, MEDIUM,
                "Encontré una gata gris a dos cuadras de la plaza Almagro. Está a resguardo.",
                "Gris", "Pelaje corto y parejo", "caba-almagro", -34.6069, -58.4224,
                "bddc44dd-f107-40ad-be94-c5ab80c3f62e", "4b6175f3-60be-41d1-8ac1-540f7ab79a97");
        Post olavo = post(juli, now.minusDays(3), "Olavo", CAT, FOUND, MEDIUM,
                "Este gato se acercó a la entrada del edificio. Está al resguardo de un vecino.",
                "Negro", "Orejas puntiagudas", "caba-caballito", -34.6199, -58.442,
                "1e7182f7-9e7a-42c7-abcf-2de2425210c6", "2413cab2-148b-4616-94b6-df685f745842",
                "a5ad161c-8fd9-4256-b180-e4effb9bcbd5");
        post(juli, now.minusDays(2), "Ringo", DOG, LOST, LARGE,
                "Ringo salió detrás de otro perro. Avisen si pasó por su cuadra.",
                "Blanco y marrón", "Manchas marrones en el lomo", "caba-boedo", -34.631, -58.4192,
                "62610d8f-1b28-4408-a30d-6a6e6b2040f8");
        post(juli, now, "Rocco", DOG, LOST, LARGE,
                "Buscamos a Rocco. Se perdió cerca de Parque Centenario, en Caballito. "
                        + "Es un perro grande de pelo corto y dorado, con orejas caídas y el hocico blanquecino. "
                        + "Si lo viste, por favor mandanos un mensaje con la esquina y la hora. ¡Gracias!",
                "Dorado claro", "Nariz rosada y pelo más claro alrededor del hocico. "
                        + "En las fotos se lo ve con un collar gris y, en una de ellas, con arnés naranja y abrigo azul.",
                "caba-caballito", -34.6064, -58.4358,
                "e552118e-84f5-4c98-a73b-0ae5d1b12400", "2cdcf612-3dac-41da-9f1b-10fbaa1858a8",
                "1d3c88a7-45d4-4f38-8cae-12109e4bc426");

        post(aylen, now.minusDays(5), "Fiona", DOG, LOST, SMALL,
                "Fiona se soltó de la correa en Caballito. Responde a su nombre y se acerca despacio.",
                "Negro", "Pelo rizado", "caba-caballito", -34.6152, -58.4523,
                "163aa38a-35d0-4c4a-bd77-03c48e4bd752", "64d23d90-1a65-4a92-83b8-242e4680664f");
        Post lara = post(aylen, now, "Lara", CAT, FOUND, SMALL,
                "Esta gata entró al hall del edificio. Buscamos a quien pueda reconocerla.",
                "Crema y marrón oscuro", "Cara y orejas oscuras", "gba-lanus", -34.7018, -58.3908,
                "b0dd3d0d-460b-49c4-83da-81c4b2f2bf43", "e8873fa0-6b6a-4cf4-909a-a46c32f870c3",
                "604b817b-8df8-4dad-9aab-22d15c07f9b1", "20182e88-850f-4d3f-a755-2b9ff1ecb5a1");
        Post aria = post(aylen, now.minusDays(15), "Aria", CAT, LOST, MEDIUM,
                "Aria suele quedarse cerca de casa. Pedimos que revisen patios y cocheras.",
                "Atigrado marrón y negro", "Rayas oscuras en los costados", "gba-olivos", -34.5104, -58.4913,
                "e88f716d-f568-4044-9827-3745fbdb8121", "37707b1d-82d9-4ffb-abee-5591d84967c2");

        post(gaston, now.minusDays(2), "Perrita en Caballito", DOG, FOUND, SMALL,
                "Esta perrita estaba en la puerta de un local. Buscamos a alguien que la reconozca.",
                "Negro", "Pelo rizado", "caba-caballito", -34.6175, -58.4492,
                "8df77e49-f678-4fc4-81e3-47954507f0f7", "7768a12d-c781-4373-a08c-b2343cde224f");
        post(gaston, now.minusDays(35), "Chimuelo", CAT, LOST, MEDIUM,
                "Chimuelo salió de casa al atardecer. Si lo ven, por favor no lo corran.",
                "Negro", "Orejas erguidas", "gba-moron", -34.6506, -58.6195,
                "41bd2ebb-a320-44cb-b6ad-bec65bc5670e", "1148912a-745f-454a-af5f-363c292edc21");
        Post coco = post(gaston, now.minusDays(7), "Coco", CAT, FOUND, MEDIUM,
                "Este gato descansaba en la vereda. Tenemos más fotos para que lo reconozcan.",
                "Gris y crema", "Patas claras", "gba-quilmes", -34.7202, -58.254,
                "ff3473ee-bcb7-42d8-a591-1bd575854bf6", "a25d9e68-1484-46e3-9ed8-46eb8e942ddd");

        post(santiago, now.minusDays(8), "Tyler", DOG, LOST, LARGE,
                "Tyler se perdió durante una visita. Puede que no conozca bien el barrio.",
                "Marrón y blanco", "Hocico claro", "caba-almagro", -34.6015, -58.4253,
                "8fcd4d38-a295-4aea-898c-2a0245856d47", "5df7939f-a0e5-45f6-ab0c-f12ee3a0f638",
                "962c6403-cadc-4e1f-8f39-59af6dc992d6");
        post(santiago, now.minusDays(3), "Kira", CAT, FOUND, MEDIUM,
                "Esta gata se dejó acercar en la plaza. Está a salvo mientras buscamos a su familia.",
                "Atigrado", "Rayas en las patas", "caba-caballito", -34.613, -58.438,
                "b45d9354-9bdf-435b-bc60-6309a5f49e2c", "2422763f-e660-466a-b730-e889d9a4ad21");
        post(santiago, now.minusDays(1), "Rosita", DOG, LOST, SMALL,
                "Rosita se asusta con el ruido. Si la reconocen, escriban antes de acercarse.",
                "Negro y marrón", "Orejas oscuras", "gba-san-isidro", -34.4706, -58.5122,
                "919507f3-cbe1-4176-bf95-d5bbe45cfd33", "ec949f7d-636c-456d-b15f-473ba57698b7");

        search(nagini, juli);
        reunion(freya, gaston);
        db.update("UPDATE publications SET contact_email = ?, contact_public = false WHERE id = ?",
                "aylen@pets.com", lara.id());

        report(olavo, melina, "DUPLICATE", "Publicación duplicada",
                "Creo que ya hay otro aviso sobre este gato en Caballito.", "PENDING", 1, santiago);
        report(olavo, gaston, "OTHER", "Zona a confirmar",
                "La descripción que recibí menciona otro barrio.", "PENDING", 2, santiago);
        report(coco, juli, "MISLEADING", "Información falsa o engañosa",
                "La zona mencionada en el aviso parece equivocada.", "PENDING", 1, santiago);
        report(milo, aylen, "DUPLICATE", "Publicación duplicada",
                "Me pareció verlo en otro aviso.", "DISMISSED", 1, santiago);
        report(aria, juli, "PERSONAL_DATA", "Exposición de datos personales",
                "Se compartió información de contacto de otra persona.", "REVIEWED", 1, santiago);
        db.update("UPDATE publications SET withdrawn_by_moderation = true WHERE id = ?", aria.id());
    }

    private long user(String name, String role) {
        String email = name + "@pets.com";
        Long existing = db.query("SELECT id, username, role, confirmed, password FROM users WHERE email = ?", rs -> {
            if (!rs.next()) return null;
            // Never grant admin or overwrite credentials on an unrelated local account.
            if (!name.equals(rs.getString("username")) || !role.equals(rs.getString("role"))
                    || !rs.getBoolean("confirmed") || !passwords.matches(DEMO_PASSWORD, rs.getString("password"))) {
                throw new IllegalStateException("Ya existe otra cuenta con el correo " + email);
            }
            return rs.getLong("id");
        }, email);
        if (existing != null) return existing;
        return db.queryForObject("""
                INSERT INTO users (username, email, password, role, confirmed) VALUES (?, ?, ?, ?, true) RETURNING id
                """, Long.class, name, email, passwords.encode(DEMO_PASSWORD), role);
    }

    private Post post(long author, OffsetDateTime created, String title, Species species, PublicationType type,
            PetSize size, String description, String colors, String marks, String zone, double latitude, double longitude,
            String... photos) throws IOException {
        // An edit can remove the cover. Any remaining original photo identifies this demo post.
        String[] urls = Arrays.stream(photos).map(id -> "/api/public/photos/" + id).toArray(String[]::new);
        Long previous = db.queryForObject("""
                SELECT max(p.id) FROM publications p JOIN photos f ON f.publication_id = p.id
                WHERE p.user_id = ? AND f.url = ANY (?)
                """, Long.class, author, urls);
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
                """, Long.class, previous, author, title, description, species.name(), type.name(),
                size.name(), colors, marks, latitude, longitude, zone,
                created.toLocalDate().atStartOfDay(ZONE).toOffsetDateTime(), created);
        for (int position = 0; position < photos.length; position++) {
            String photo = photos[position];
            byte[] jpeg = Files.readAllBytes(DEMO.resolve("photos").resolve(photo + ".jpg"));
            db.update("INSERT INTO photos (publication_id, position, url, jpeg) VALUES (?, ?, ?, ?)",
                    id, position, urls[position], jpeg);
        }
        return new Post(id, author, created);
    }

    private void search(Post nagini, long juli) {
        long melina = nagini.author();
        OffsetDateTime time = nagini.created().plusHours(1);
        db.update("UPDATE publications SET contact_email = ?, contact_phone = ?, contact_public = true WHERE id = ?",
                "melina@pets.com", "+54 11 0000 0000", nagini.id());
        long sighting = db.queryForObject("""
                INSERT INTO sightings (publication_id, user_id, zone_id, area_id, latitude, longitude, seen_at, landmark, details)
                VALUES (?, ?, 'caba-almagro', '02', -34.6064, -58.4185, ?, ?, ?) RETURNING id
                """, Long.class, nagini.id(), juli, time, "Entrada de la plaza Almagro",
                "Vi una gata de pelaje gris que se escondió debajo de un banco.");
        db.update("""
                INSERT INTO notifications (recipient_id, type, sighting_id, created_at) VALUES (?, 'SIGHTING', ?, ?)
                """, melina, sighting, time);
        long comment = db.queryForObject("""
                INSERT INTO comments (publication_id, user_id, text, created_at) VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, nagini.id(), juli, "Vi una gata gris cerca de la plaza. ¿Sigue perdida?", time);
        db.update("""
                INSERT INTO notifications (recipient_id, type, comment_id, read_status, created_at)
                VALUES (?, 'COMMENT', ?, 'READ', ?)
                """, melina, comment, time);
        db.update("INSERT INTO comments (publication_id, user_id, text, created_at) VALUES (?, ?, ?, ?)",
                nagini.id(), melina, "Sí, seguimos buscando. Gracias por avisar.", time.plusHours(1));
        long thread = conversation(nagini.id(), juli, time.plusHours(2));
        message(thread, juli, melina, "Tengo más detalles de la gata. ¿Estás por la plaza?", time.plusHours(2), "READ");
        message(thread, melina, juli, "Sí, estoy cerca. ¿En qué esquina la viste?", time.plusHours(3), "UNREAD");
    }

    private void reunion(Post freya, long gaston) {
        OffsetDateTime time = freya.created().plusHours(1);
        long thread = conversation(freya.id(), gaston, time);
        message(thread, gaston, freya.author(), "Encontré a Freya. Te espero en la plaza.", time, "READ");
        message(thread, freya.author(), gaston, "¡Ya está en casa! Gracias por ayudar.", time.plusHours(1), "READ");
        db.update("""
                UPDATE publications SET status = 'CLOSED', closure_outcome = 'REUNITED', deactivated_at = ? WHERE id = ?
                """, time.plusHours(2), freya.id());
    }

    private long conversation(long publication, long initiator, OffsetDateTime time) {
        return db.queryForObject("""
                INSERT INTO conversations (publication_id, initiator_id, created_at) VALUES (?, ?, ?) RETURNING id
                """, Long.class, publication, initiator, time);
    }

    private void message(long conversation, long sender, long recipient, String body, OffsetDateTime time, String readStatus) {
        long id = db.queryForObject("""
                INSERT INTO messages (conversation_id, sender_id, body, sent_at) VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, conversation, sender, body, time);
        db.update("""
                INSERT INTO notifications (recipient_id, type, message_id, read_status, created_at)
                VALUES (?, 'MESSAGE', ?, ?, ?)
                """, recipient, id, readStatus, time);
    }

    private void report(Post publication, long reporter, String category, String reason, String details,
            String status, int hours, long admin) {
        OffsetDateTime time = publication.created().plusHours(hours);
        boolean pending = status.equals("PENDING");
        db.update("""
                INSERT INTO reports (publication_id, user_id, category, reason, details, status, created_at, resolved_at, resolved_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, publication.id(), reporter, category, reason, details, status, time,
                pending ? null : time.plusHours(1), pending ? null : admin);
    }
}

