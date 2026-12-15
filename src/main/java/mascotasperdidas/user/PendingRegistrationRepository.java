package mascotasperdidas.user;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PendingRegistrationRepository {
    private final JdbcClient db;

    public PendingRegistrationRepository(JdbcClient db) {
        this.db = db;
    }

    public record Registration(String username, String email, String passwordHash) {}

    public Optional<String> findPasswordHash(String email) {
        return db.sql("SELECT password_hash FROM pending_registrations WHERE email = ? AND expires_at > now()")
                .param(email).query(String.class).optional();
    }

    public Optional<Registration> lockByEmail(String email) {
        return db.sql("""
                SELECT username, email, password_hash FROM pending_registrations
                WHERE email = ? AND expires_at > now() FOR UPDATE
                """)
                .param(email).query(Registration.class).optional();
    }

    public boolean issue(Registration registration, String hash, Instant expiry, Instant previousExpiryLimit) {
        // La restricción por email también serializa dos pedidos simultáneos.
        return db.sql("""
                INSERT INTO pending_registrations (username, email, password_hash, token_hash, expires_at)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (email) DO UPDATE SET username = excluded.username,
                    password_hash = excluded.password_hash, token_hash = excluded.token_hash,
                    expires_at = excluded.expires_at
                WHERE pending_registrations.expires_at <= ?
                """).params(registration.username(), registration.email(), registration.passwordHash(), hash,
                        Timestamp.from(expiry), Timestamp.from(previousExpiryLimit)).update() == 1;
    }

    public void removeExpired(Instant now) {
        db.sql("DELETE FROM pending_registrations WHERE expires_at <= ?").param(Timestamp.from(now)).update();
    }

    public Optional<Registration> consume(String hash, Instant now) {
        return db.sql("""
                DELETE FROM pending_registrations WHERE token_hash = ? AND expires_at > ?
                RETURNING username, email, password_hash
                """).params(hash, Timestamp.from(now)).query(Registration.class).optional();
    }
}

