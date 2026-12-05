package mascotasperdidas.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionRequest;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.api.dto.PublicationCreatedResponse;
import mascotasperdidas.api.dto.PublicationDetailResponse;
import mascotasperdidas.security.UserDetailsImpl;
import mascotasperdidas.services.PublicationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicationController {
    private final PublicationService publications;

    public PublicationController(PublicationService publications) {
        this.publications = publications;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationCreatedResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody PublicacionRequest request) {
        return new PublicationCreatedResponse(publications.create(principal.getUser(), request));
    }

    @PostMapping("/{id}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal) {
        publications.close(id, principal.getUser());
    }

    @GetMapping
    public PageResponse<PublicacionResponse> list(@ModelAttribute PublicacionFiltro filter,
            @RequestParam(defaultValue = "false") boolean mine, @AuthenticationPrincipal UserDetailsImpl principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        if (mine && principal == null) {
            throw new InsufficientAuthenticationException("Authentication required for personal publications");
        }
        return publications.list(filter, page, size, mine ? principal.getUser().getId() : null);
    }

    @GetMapping("/{id}")
    public PublicationDetailResponse detail(@PathVariable long id) {
        return publications.detail(id);
    }
}

