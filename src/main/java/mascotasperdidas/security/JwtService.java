package mascotasperdidas.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import mascotasperdidas.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final String TOKEN_USE = "token_use";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final AuthSessionRepository sessions;
    private final SecretKey signingKey;
    private final JwtParser parser;
    private final long accessExpiration;
    private final long refreshExpiration;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.access.expiration}") long accessExpiration,
                      @Value("${jwt.refresh.expiration}") long refreshExpiration,
                      AuthSessionRepository sessions) {
        this.sessions = sessions;
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parser().verifyWith(signingKey).build();
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    @Transactional
    public AuthSession startSession(User user) {
        Instant now = Instant.now();
        sessions.removeExpired(now);
        return sessions.save(new AuthSession(user, now.plusMillis(refreshExpiration)));
    }

    public String generateAccessToken(AuthSession session) {
        Instant expiry = Instant.now().plusMillis(accessExpiration);
        return buildToken(session, ACCESS, expiry.isBefore(session.getExpiresAt()) ? expiry : session.getExpiresAt());
    }

    public String generateRefreshToken(AuthSession session) {
        return buildToken(session, REFRESH, session.getExpiresAt());
    }

    public User readAccessUser(String token) {
        return activeSession(token, ACCESS).getUser();
    }

    public AuthSession readRefreshSession(String token) {
        return activeSession(token, REFRESH);
    }

    private AuthSession activeSession(String token, String use) {
        Claims claims = verifiedClaims(token, use, false);
        return sessions.findActive(sessionId(claims), Instant.now())
                .filter(session -> session.getUser().getEmail().equals(claims.getSubject()))
                .orElseThrow(() -> new BadCredentialsException("Invalid session"));
    }

    @Transactional
    public void logout(String accessToken) {
        UUID id;
        try {
            id = sessionId(verifiedClaims(accessToken, ACCESS, true));
        } catch (BadCredentialsException invalid) {
            return;
        }
        sessions.revoke(id);
    }

    private UUID sessionId(Claims claims) {
        if (claims.get("sid") instanceof String id) {
            try {
                return UUID.fromString(id);
            } catch (IllegalArgumentException invalid) {
                throw new BadCredentialsException("Invalid session", invalid);
            }
        }
        throw new BadCredentialsException("Missing session");
    }

    private Claims verifiedClaims(String token, String expectedUse, boolean allowExpired) {
        Claims claims;
        try {
            claims = parser.parseSignedClaims(token).getPayload();
        } catch (ExpiredJwtException expired) {
            // Sólo para cerrar la sesión cuando venció el acceso pero aún se puede renovar.
            if (!allowExpired) throw new BadCredentialsException("Expired token", expired);
            claims = expired.getClaims();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid token", ex);
        }
        if (!expectedUse.equals(claims.get(TOKEN_USE)) || claims.getExpiration() == null
                || claims.getSubject() == null || claims.getSubject().isBlank()) {
            throw new BadCredentialsException("Invalid token");
        }
        return claims;
    }

    private String buildToken(AuthSession session, String use, Instant expiry) {
        return Jwts.builder()
                .subject(session.getUser().getEmail())
                .claim("sid", session.getId().toString())
                .claim(TOKEN_USE, use)
                .issuedAt(new Date())
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }
}
