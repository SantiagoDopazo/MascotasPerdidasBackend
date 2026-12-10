package mascotasperdidas.user;

import java.time.Instant;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.email = :email")
    Optional<User> lockByEmail(String email);

    @Modifying
    @Query("""
            update User u set u.confirmed = true, u.confirmationHash = null, u.confirmationExpiresAt = null
            where u.confirmed = false and u.confirmationHash = :hash and u.confirmationExpiresAt > :now
            """)
    int confirm(String hash, Instant now);

    boolean existsByEmail(String email);
    boolean existsByName(String name);

}

