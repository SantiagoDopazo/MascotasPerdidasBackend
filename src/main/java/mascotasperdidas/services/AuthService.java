package mascotasperdidas.services; // Si tu carpeta se llama "service", cambialo acá

import mascotasperdidas.api.dto.*;
import mascotasperdidas.user.User;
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
import org.springframework.web.server.ResponseStatusException;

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
        User newUser = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password())
        );

        try {
            userRepository.save(newUser);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El email o usuario ya está registrado.", ex);
            }
            throw ex;
        }

         mascotasperdidas.dominio.Rol rolDominio;
        if (newUser.getRole().name().equals("USER")) {
            rolDominio = mascotasperdidas.dominio.Rol.USUARIO;
        } else {
            rolDominio = mascotasperdidas.dominio.Rol.ADMIN;
        }

        return new UsuarioResponse(newUser.getId(), newUser.getName(), newUser.getEmail(), rolDominio);
    }

    public AuthResponse refreshToken(String refreshToken) {
        String userEmail = jwtService.readRefreshSubject(refreshToken);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        return buildAuthResponse(user, jwtService.generateAccessToken(userEmail), refreshToken);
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
