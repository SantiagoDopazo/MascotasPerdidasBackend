package mascotasperdidas.services;

import mascotasperdidas.api.dto.AuthResponse;
import mascotasperdidas.api.dto.LoginRequest;
import mascotasperdidas.api.dto.RegisterRequest;
import mascotasperdidas.api.dto.RegistrationResponse;
import mascotasperdidas.user.PendingRegistrationRepository;
import mascotasperdidas.user.PendingRegistrationRepository.Registration;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import mascotasperdidas.security.AuthSession;
import mascotasperdidas.security.JwtService;
import mascotasperdidas.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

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
    @Mock
    private PendingRegistrationRepository pending;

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

        var session = mock(AuthSession.class);
        when(jwtService.startSession(user)).thenReturn(session);
        when(jwtService.generateAccessToken(session)).thenReturn("tokenDeAccesoSimulado");
        when(jwtService.generateRefreshToken(session)).thenReturn("tokenDeRefrescoSimulado");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("tokenDeAccesoSimulado", response.token());
        assertEquals("tokenDeRefrescoSimulado", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
    }

    @Test
    void shouldCreateUserOnlyAfterConfirmation() {
        RegisterRequest request = new RegisterRequest("juli", "juli@test.com", "soyuncrack");

        when(passwordEncoder.encode("soyuncrack")).thenReturn("contraseniaEncriptada");

        RegistrationResponse response = authService.register(request);

        assertEquals("PENDING_CONFIRMATION", response.status());
        Registration registration = new Registration("juli", "juli@test.com", "contraseniaEncriptada");
        verify(userRepository, never()).save(any(User.class));
        verify(confirmations).send(registration);

        when(confirmations.consume("token")).thenReturn(registration);
        authService.confirm("token");
        verify(userRepository).save(argThat(user -> user.isConfirmed() && user.getEmail().equals(request.email())));
    }

    @Test
    void shouldThrowExceptionWhenRegisteringExistingEmail() {
        RegisterRequest request = new RegisterRequest("User", "existente@test.com", "password");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }
}

