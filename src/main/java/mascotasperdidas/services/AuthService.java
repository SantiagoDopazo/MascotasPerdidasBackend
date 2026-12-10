package mascotasperdidas.services; // Si tu carpeta se llama "service", cambialo acá

import mascotasperdidas.api.dto.*;
import mascotasperdidas.dominio.Rol;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRole;
import mascotasperdidas.user.UserRepository;
import mascotasperdidas.security.JwtService;
import mascotasperdidas.security.UserDetailsImpl;
import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final EmailConfirmationService confirmations;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder,
                       EmailConfirmationService confirmations) {
        this.confirmations = confirmations;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest request) {
        User user = authenticate(request);
        requireConfirmed(user);

        String accessToken = jwtService.generateAccessToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    private User authenticate(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userDetails.getUser();
    }

    private void requireConfirmed(User user) {
        if (!user.isConfirmed()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Confirmá tu correo antes de iniciar sesión.");
        }
    }

    public void resendConfirmation(LoginRequest request) {
        User user = authenticate(request);
        confirmations.resend(user.getEmail());
    }

    @Transactional
    public UsuarioResponse register(RegisterRequest request) {
        return createAccount(request, UserRole.USER);
    }

    public UsuarioResponse createAdministrator(RegisterRequest request) {
        return createAccount(request, UserRole.ADMIN);
    }

    private UsuarioResponse createAccount(RegisterRequest request, UserRole role) {
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera los 72 bytes.");
        }
        User newUser = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                role
        );

        try {
            userRepository.save(newUser);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El email o usuario ya está registrado.", ex);
            }
            throw ex;
        }

        if (!newUser.isConfirmed()) confirmations.send(newUser);
        return userResponse(newUser);
    }

    public AuthResponse refreshToken(String refreshToken) {
        String userEmail = jwtService.readRefreshSubject(refreshToken);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        requireConfirmed(user);
        return buildAuthResponse(user, jwtService.generateAccessToken(userEmail), refreshToken);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.bearer(accessToken, userResponse(user), refreshToken);
    }

    private UsuarioResponse userResponse(User user) {
        Rol role = switch (user.getRole()) {
            case USER -> Rol.USUARIO;
            case ADMIN -> Rol.ADMIN;
        };
        return new UsuarioResponse(user.getId(), user.getName(), user.getEmail(), role);
    }
}

