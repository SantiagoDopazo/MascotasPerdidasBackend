package mascotasperdidas.controllers.admin;

import jakarta.validation.Valid;
import mascotasperdidas.api.dto.RegisterRequest;
import mascotasperdidas.api.dto.UsuarioResponse;
import mascotasperdidas.services.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/administrators")
public class AdminAccountsController {
    private final AuthService authService;

    public AdminAccountsController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse create(@Valid @RequestBody RegisterRequest request) {
        return authService.createAdministrator(request);
    }
}

