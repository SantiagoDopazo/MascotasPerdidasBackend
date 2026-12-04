package mascotasperdidas.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import mascotasperdidas.user.User;

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
    public LoginRequest {
        email = User.normalizeEmail(email);
    }
}
