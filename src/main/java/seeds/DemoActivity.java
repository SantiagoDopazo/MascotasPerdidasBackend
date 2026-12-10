package seeds;

import java.time.OffsetDateTime;
import org.springframework.jdbc.core.JdbcTemplate;

record DemoActivity(JdbcTemplate db, long luz, long tomi, long neighbor, long admin) {
    void populate(String scenario, long publication, OffsetDateTime created) {
        switch (scenario) {
            case "chat" -> {
                db.update("""
                        INSERT INTO sightings (publication_id, user_id, zone_id, area_id, latitude, longitude, seen_at, landmark, details)
                        VALUES (?, ?, 'caba-almagro', '02', -34.6064, -58.4185, ?, ?, ?)
                        """, publication, tomi, created.plusHours(1), "Entrada de la plaza Almagro",
                        "Vi una gata de pelaje gris que se escondió debajo de un banco.");
                db.update("UPDATE publications SET contact_email = ?, contact_phone = ?, contact_public = true WHERE id = ?",
                        "luz@demo.example.invalid", "+54 11 0000 0000", publication);
                long comment = db.queryForObject("""
                        INSERT INTO comments (publication_id, user_id, text, created_at) VALUES (?, ?, ?, ?) RETURNING id
                        """, Long.class, publication, tomi, "Vi una gata gris cerca de la plaza. ¿Sigue perdida?", created.plusHours(1));
                db.update("""
                        INSERT INTO notifications (recipient_id, type, comment_id, created_at)
                        VALUES (?, 'COMMENT', ?, ?)
                        """, luz, comment, created.plusHours(1));
                db.update("INSERT INTO comments (publication_id, user_id, text, created_at) VALUES (?, ?, ?, ?)",
                        publication, luz, "Sí, seguimos buscando. Gracias por avisar.", created.plusHours(2));
                long thread = conversation(publication, tomi, created.plusHours(3));
                message(thread, tomi, luz, "Tengo más detalles de la gata. ¿Estás por la plaza?", created.plusHours(3), "READ");
                message(thread, luz, tomi, "Sí, estoy cerca. ¿En qué esquina la viste?", created.plusHours(4), "UNREAD");
            }
            case "reports" -> {
                report(publication, luz, "DUPLICATE", "Publicación duplicada",
                        "Creo que ya hay otro aviso sobre este gato en Caballito.", "PENDING", created.plusHours(1));
                report(publication, neighbor, "OTHER", "Zona a confirmar",
                        "La descripción que recibí menciona otro barrio.", "PENDING", created.plusHours(2));
            }
            case "closed" -> {
                long thread = conversation(publication, tomi, created.plusHours(1));
                message(thread, tomi, luz, "Encontré a Freya. Te espero en la plaza.", created.plusHours(1), "READ");
                message(thread, luz, tomi, "¡Ya está en casa! Gracias por ayudar.", created.plusHours(2), "READ");
                db.update("UPDATE publications SET status = 'CLOSED', deactivated_at = ? WHERE id = ?",
                        created.plusHours(3), publication);
            }
            case "dismissed" -> report(publication, luz, "DUPLICATE", "Publicación duplicada",
                    "Me pareció verlo en otro aviso.", "DISMISSED", created.plusHours(1));
            case "single-report" -> report(publication, luz, "MISLEADING", "Información falsa o engañosa",
                    "La zona mencionada en el aviso parece equivocada.", "PENDING", created.plusHours(1));
            case "withdrawn" -> {
                report(publication, tomi, "PERSONAL_DATA", "Exposición de datos personales",
                        "Se compartió información de contacto de otra persona.", "REVIEWED", created.plusHours(1));
                db.update("UPDATE publications SET withdrawn_by_moderation = true WHERE id = ?", publication);
            }
            case "close" -> db.update("UPDATE publications SET contact_email = ?, contact_public = false WHERE id = ?",
                    "tomi@demo.example.invalid", publication);
            default -> throw new IllegalArgumentException("Unknown seed scenario: " + scenario);
        }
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

    private void report(long publication, long reporter, String category, String reason, String details,
            String status, OffsetDateTime time) {
        boolean pending = status.equals("PENDING");
        db.update("""
                INSERT INTO reports (publication_id, user_id, category, reason, details, status, created_at, resolved_at, resolved_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, publication, reporter, category, reason, details, status, time,
                pending ? null : time.plusHours(1), pending ? null : admin);
    }
}
