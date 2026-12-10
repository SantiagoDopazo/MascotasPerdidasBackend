package mascotasperdidas.controllers;

import jakarta.validation.Valid;
import mascotasperdidas.api.dto.*;
import mascotasperdidas.services.AuthService;
import mascotasperdidas.services.EmailConfirmationService;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final EmailConfirmationService confirmations;

    public AuthController(AuthService authService, EmailConfirmationService confirmations) {
        this.confirmations = confirmations;
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    public record ConfirmationRequest(@NotBlank @Size(max = 100) String token) {}

    @PostMapping("/confirm")
    public ResponseEntity<Void> confirm(@Valid @RequestBody ConfirmationRequest request) {
        confirmations.confirm(request.token());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/resend-confirmation")
    public ResponseEntity<Void> resend(@Valid @RequestBody LoginRequest request) {
        authService.resendConfirmation(request);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> authError(ResponseStatusException error) {
        var status = org.springframework.http.HttpStatus.valueOf(error.getStatusCode().value());
        return ResponseEntity.status(status).body(ErrorResponse.of(status.value(), status.getReasonPhrase(), error.getReason()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestParam String refreshToken) {
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}

