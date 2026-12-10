package mascotasperdidas.services;

import mascotasperdidas.api.dto.AuthResponse;
import mascotasperdidas.api.dto.LoginRequest;
import mascotasperdidas.api.dto.RegisterRequest;
import mascotasperdidas.api.dto.UsuarioResponse;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import mascotasperdidas.security.JwtService;
import mascotasperdidas.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private Authentication authentication;

    @Mock
    private EmailConfirmationService confirmations;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldLoginSuccessfully() {
        LoginRequest request = new LoginRequest("test@test.com", "avengers2026");
        User user = mock(User.class);
        when(user.isConfirmed()).thenReturn(true);
        when(user.getEmail()).thenReturn("test@test.com");
        when(user.getRole()).thenReturn(mascotasperdidas.user.UserRole.USER);
        UserDetailsImpl userDetails = new UserDetailsImpl(user);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.generateAccessToken("test@test.com")).thenReturn("tokenDeAccesoSimulado");
        when(jwtService.generateRefreshToken("test@test.com")).thenReturn("tokenDeRefrescoSimulado");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("tokenDeAccesoSimulado", response.token());
        assertEquals("tokenDeRefrescoSimulado", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
    }

    @Test
    void shouldRegisterSuccessfully() {
        RegisterRequest request = new RegisterRequest("juli", "juli@test.com", "soyuncrack");

        when(passwordEncoder.encode("soyuncrack")).thenReturn("contraseniaEncriptada");

        UsuarioResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("juli", response.username());
        verify(userRepository, times(1)).save(any(User.class));
        verify(confirmations).send(argThat(user -> !user.isConfirmed()));
    }

    @Test
    void shouldThrowExceptionWhenRegisteringExistingEmail() {
        RegisterRequest request = new RegisterRequest("User", "existente@test.com", "password");
        when(passwordEncoder.encode(request.password())).thenReturn("passwordHash");
        SQLException duplicateEmail = new SQLException("Duplicate email", "23505");
        when(userRepository.save(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate email", duplicateEmail));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }
}

