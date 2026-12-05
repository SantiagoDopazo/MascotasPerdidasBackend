package mascotasperdidas.controllers;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.security.UserDetailsImpl;
import mascotasperdidas.services.PublicationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/me/publicaciones")
public class MyPublicationsController {
    private final PublicationService publications;

    public MyPublicationsController(PublicationService publications) {
        this.publications = publications;
    }

    @GetMapping
    public PageResponse<PublicacionResponse> list(@AuthenticationPrincipal UserDetailsImpl principal,
            @ModelAttribute PublicacionFiltro filter,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return publications.listByAuthor(principal.getUser().getId(), filter, page, size);
    }
}

