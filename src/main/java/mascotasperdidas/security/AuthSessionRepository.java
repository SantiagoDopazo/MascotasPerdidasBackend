package mascotasperdidas.security;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface AuthSessionRepository extends Repository<AuthSession, UUID> {
    AuthSession save(AuthSession session);

    @Query("select s from AuthSession s join fetch s.user where s.id = :id and s.expiresAt > :now")
    Optional<AuthSession> findActive(UUID id, Instant now);

    @Modifying
    @Query("delete from AuthSession s where s.id = :id")
    void revoke(UUID id);

    @Modifying
    @Query("delete from AuthSession s where s.expiresAt <= :now")
    void removeExpired(Instant now);
}
