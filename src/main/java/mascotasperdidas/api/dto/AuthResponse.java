package mascotasperdidas.api.dto;

public record AuthResponse(String token, String tipo, UsuarioResponse usuario, String refreshToken) {

    public static AuthResponse bearer(String token, UsuarioResponse usuario, String refreshToken) {
        return new AuthResponse(token, "Bearer", usuario, refreshToken);
    }
}