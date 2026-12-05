package mascotasperdidas.api.dto;

public record AuthResponse(String token, String tokenType, UsuarioResponse user, String refreshToken) {

    public static AuthResponse bearer(String token, UsuarioResponse user, String refreshToken) {
        return new AuthResponse(token, "Bearer", user, refreshToken);
    }
}

