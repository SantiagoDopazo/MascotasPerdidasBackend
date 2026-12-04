package mascotasperdidas.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private final String SECRET = "ClaveSecretaMascotasPerdidas2026LargaParaSeguridad";
    private final String EMAIL = "test@test.com";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtService, "accessExpiration", 43200000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 2592000000L);
    }

    @Test
    void shouldGenerateValidAccessToken() {
        String token = jwtService.generateAccessToken(EMAIL);
        assertNotNull(token);
        assertEquals(EMAIL, jwtService.extractUsername(token));
    }

    @Test
    void shouldValidateTokenCorrectly() {
        String token = jwtService.generateAccessToken(EMAIL);
        assertTrue(jwtService.isTokenValid(token, EMAIL));
        assertFalse(jwtService.isTokenValid(token, "test2@test.com"));
    }
}