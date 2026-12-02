package mascotasperdidas.services; // Si tu carpeta se llama "service", cambialo acá

import mascotasperdidas.api.dto.*;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import mascotasperdidas.security.JwtService;
import mascotasperdidas.security.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userDetails.getUser();

        String accessToken = jwtService.generateAccessToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    public UsuarioResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El email ya está registrado en el sistema.");
        }

        User newUser = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password())
        );

        userRepository.save(newUser);

         mascotasperdidas.dominio.Rol rolDominio;
        if (newUser.getRole().name().equals("USER")) {
            rolDominio = mascotasperdidas.dominio.Rol.USUARIO;
        } else {
            rolDominio = mascotasperdidas.dominio.Rol.ADMIN;
        }

        return new UsuarioResponse(newUser.getId(), newUser.getName(), newUser.getEmail(), rolDominio);
    }

    public AuthResponse refreshToken(String refreshToken) {
        String userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail != null) {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            if (jwtService.isTokenValid(refreshToken, user.getEmail())) {
                String newAccessToken = jwtService.generateAccessToken(user.getEmail());
                return buildAuthResponse(user, newAccessToken, refreshToken);
            }
        }
        throw new RuntimeException("Refresh Token inválido o expirado");
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        mascotasperdidas.dominio.Rol rolDominio;
        if (user.getRole().name().equals("USER")) {
            rolDominio = mascotasperdidas.dominio.Rol.USUARIO;
        } else {
            rolDominio = mascotasperdidas.dominio.Rol.ADMIN;
        }

        UsuarioResponse userResponse = new UsuarioResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                rolDominio
        );

        return AuthResponse.bearer(accessToken, userResponse, refreshToken);
    }
}