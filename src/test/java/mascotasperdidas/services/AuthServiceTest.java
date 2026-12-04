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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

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

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldLoginSuccessfully() {
        LoginRequest request = new LoginRequest("test@test.com", "avengers2026");
        User user = new User("Test", "test@test.com", "contraseniaEncriptada");
        UserDetailsImpl userDetails = new UserDetailsImpl(user);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.generateAccessToken("test@test.com")).thenReturn("tokenDeAccesoSimulado");
        when(jwtService.generateRefreshToken("test@test.com")).thenReturn("tokenDeRefrescoSimulado");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("tokenDeAccesoSimulado", response.token());
        assertEquals("tokenDeRefrescoSimulado", response.refreshToken());
        assertEquals("Bearer", response.tipo());
    }

    @Test
    void shouldRegisterSuccessfully() {
        RegisterRequest request = new RegisterRequest("juli", "juli@test.com", "soyuncrack");;

        when(userRepository.existsByEmail("juli@test.com")).thenReturn(false);
        when(passwordEncoder.encode("soyuncrack")).thenReturn("contraseniaEncriptada");

        UsuarioResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("juli", response.username());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenRegisteringExistingEmail() {
        RegisterRequest request = new RegisterRequest("User", "existente@test.com", "pass");
        when(userRepository.existsByEmail("existente@test.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> {
            authService.register(request);
        });
        verify(userRepository, never()).save(any(User.class));
    }
}