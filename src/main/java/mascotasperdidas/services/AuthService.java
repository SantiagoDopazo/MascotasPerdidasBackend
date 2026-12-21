package mascotasperdidas.services; // Si tu carpeta se llama "service", cambialo acá

import mascotasperdidas.api.dto.*;
import mascotasperdidas.dominio.Rol;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRole;
import mascotasperdidas.user.UserRepository;
import mascotasperdidas.user.PendingRegistrationRepository;
import mascotasperdidas.user.PendingRegistrationRepository.Registration;
import mascotasperdidas.security.JwtService;
import mascotasperdidas.security.UserDetailsImpl;
import java.sql.SQLException;
import java.time.Instant;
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
    private final PendingRegistrationRepository pending;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder,
                       EmailConfirmationService confirmations,
                       PendingRegistrationRepository pending) {
        this.pending = pending;
        this.confirmations = confirmations;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest request) {
        User user;
        try {
            user = authenticate(request);
        } catch (BadCredentialsException invalid) {
            if (pendingCredentialsMatch(request)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Confirmá tu correo antes de iniciar sesión.");
            }
            throw invalid;
        }
        requireConfirmed(user);

        var session = jwtService.startSession(user);
        String accessToken = jwtService.generateAccessToken(session);
        String refreshToken = jwtService.generateRefreshToken(session);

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

    private boolean pendingCredentialsMatch(LoginRequest request) {
        return pending.findPasswordHash(request.email())
                .map(hash -> passwordEncoder.matches(request.password(), hash))
                .orElse(false);
    }

    @Transactional
    public void resendConfirmation(LoginRequest request) {
        var registration = pending.lockByEmail(request.email());
        if (registration.isEmpty() || userRepository.existsByEmail(request.email())) {
            authenticate(request);
            return;
        }
        if (!passwordEncoder.matches(request.password(), registration.get().passwordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        confirmations.send(registration.get());
    }

    @Transactional
    public RegistrationResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email()) || userRepository.existsByName(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email o usuario ya está registrado.");
        }
        pending.removeExpired(Instant.now());
        confirmations.send(new Registration(request.username(), request.email(), encodedPassword(request)));
        return new RegistrationResponse(request.email(), "PENDING_CONFIRMATION");
    }

    @Transactional
    public void confirm(String token) {
        Registration registration = confirmations.consume(token);
        saveAccount(User.confirmedUser(registration.username(), registration.email(), registration.passwordHash()));
    }

    public UsuarioResponse createAdministrator(RegisterRequest request) {
        return saveAccount(new User(request.username(), request.email(), encodedPassword(request), UserRole.ADMIN));
    }

    private String encodedPassword(RegisterRequest request) {
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera los 72 bytes.");
        }
        return passwordEncoder.encode(request.password());
    }

    private UsuarioResponse saveAccount(User newUser) {
        try {
            userRepository.save(newUser);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El email o usuario ya está registrado.", ex);
            }
            throw ex;
        }

        return userResponse(newUser);
    }

    public AuthResponse refreshToken(String refreshToken) {
        var session = jwtService.readRefreshSession(refreshToken);
        User user = session.getUser();
        requireConfirmed(user);
        return buildAuthResponse(user, jwtService.generateAccessToken(session), refreshToken);
    }

    public void logout(String accessToken) {
        jwtService.logout(accessToken);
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

