package mascotasperdidas.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String EMAIL = "test@test.com";
    private final JwtService jwtService = new JwtService(
            "test-only-key-for-mascotas-perdidas-unit-tests", 43_200_000L, 2_592_000_000L);

    @Test
    void shouldGenerateValidAccessToken() {
        String token = jwtService.generateAccessToken(EMAIL);

        assertEquals(EMAIL, jwtService.readAccessSubject(token));
        assertThrows(BadCredentialsException.class, () -> jwtService.readRefreshSubject(token));
    }

    @Test
    void shouldGenerateValidRefreshToken() {
        String token = jwtService.generateRefreshToken(EMAIL);

        assertEquals(EMAIL, jwtService.readRefreshSubject(token));
        assertThrows(BadCredentialsException.class, () -> jwtService.readAccessSubject(token));
    }
}

