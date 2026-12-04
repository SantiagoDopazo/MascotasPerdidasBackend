package mascotasperdidas.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final String TOKEN_USE = "token_use";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey signingKey;
    private final long accessExpiration;
    private final long refreshExpiration;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.access.expiration}") long accessExpiration,
                      @Value("${jwt.refresh.expiration}") long refreshExpiration) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateAccessToken(String email) {
        return buildToken(email, ACCESS, accessExpiration);
    }

    public String generateRefreshToken(String email) {
        return buildToken(email, REFRESH, refreshExpiration);
    }

    public String readAccessSubject(String token) {
        return readSubject(token, ACCESS);
    }

    public String readRefreshSubject(String token) {
        return readSubject(token, REFRESH);
    }

    private String readSubject(String token, String expectedUse) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .require(TOKEN_USE, expectedUse)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (claims.getExpiration() == null || claims.getSubject() == null || claims.getSubject().isBlank()) {
                throw new BadCredentialsException("Invalid token");
            }
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid token", ex);
        }
    }

    private String buildToken(String email, String use, long expiration) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .claim(TOKEN_USE, use)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiration))
                .signWith(signingKey)
                .compact();
    }
}
