package mascotasperdidas.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import mascotasperdidas.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private static final String KEY = "test-only-key-for-mascotas-perdidas-unit-tests";
    private final AuthSessionRepository sessions = mock(AuthSessionRepository.class);
    private final JwtService jwt = new JwtService(KEY, 60_000, 120_000, sessions);
    private final User user = User.confirmedUser("test", "test@example.test", "test-hash");
    private final AuthSession session = new AuthSession(user, Instant.now().plusSeconds(120));

    JwtServiceTest() {
        ReflectionTestUtils.setField(session, "id", UUID.randomUUID());
    }

    @Test
    void accessAndRefreshAreNotInterchangeable() {
        when(sessions.findActive(eq(session.getId()), any())).thenReturn(Optional.of(session));
        String access = jwt.generateAccessToken(session);
        String refresh = jwt.generateRefreshToken(session);

        assertSame(user, jwt.readAccessUser(access));
        assertSame(session, jwt.readRefreshSession(refresh));
        assertThrows(BadCredentialsException.class, () -> jwt.readRefreshSession(access));
        assertThrows(BadCredentialsException.class, () -> jwt.readAccessUser(refresh));
        jwt.logout(refresh);
        verify(sessions, never()).revoke(any());
    }

    @Test
    void bothTokensRequireAnActiveSessionForTheSameAccount() {
        String access = jwt.generateAccessToken(session);
        String refresh = jwt.generateRefreshToken(session);
        var other = User.confirmedUser("other", "other@example.test", "test-hash");
        when(sessions.findActive(eq(session.getId()), any()))
                .thenReturn(Optional.of(new AuthSession(other, session.getExpiresAt())));

        assertThrows(BadCredentialsException.class, () -> jwt.readAccessUser(access));
        assertThrows(BadCredentialsException.class, () -> jwt.readRefreshSession(refresh));
    }

    @Test
    void expiredAccessCanOnlyCloseItsSession() {
        var expired = new JwtService(KEY, -60_000, 120_000, sessions);
        String access = expired.generateAccessToken(session);

        assertThrows(BadCredentialsException.class, () -> jwt.readAccessUser(access));
        verifyNoInteractions(sessions);
        jwt.logout(access);
        verify(sessions).revoke(session.getId());
    }

    @Test
    void invalidSignaturesAndExpiredRefreshCannotRevoke() {
        var differentKey = new JwtService(KEY + "-other", -60_000, 120_000, sessions);
        jwt.logout(differentKey.generateAccessToken(session));
        ReflectionTestUtils.setField(session, "expiresAt", Instant.now().minusSeconds(60));
        String refresh = jwt.generateRefreshToken(session);
        jwt.logout(refresh);
        assertThrows(BadCredentialsException.class, () -> jwt.readRefreshSession(refresh));
        verifyNoInteractions(sessions);
    }

    @Test
    void legacyTokensWithoutSessionRequireNewLogin() {
        String legacy = Jwts.builder().subject(user.getEmail()).claim("token_use", "access")
                .expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(KEY.getBytes(StandardCharsets.UTF_8))).compact();

        assertThrows(BadCredentialsException.class, () -> jwt.readAccessUser(legacy));
        jwt.logout(legacy);
        verifyNoInteractions(sessions);
    }
}
