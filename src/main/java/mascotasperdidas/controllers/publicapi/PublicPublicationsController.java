package mascotasperdidas.controllers.publicapi;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.api.dto.PublicationDetailResponse;
import mascotasperdidas.services.PublicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/publications")
public class PublicPublicationsController {
    private final PublicationService publications;

    public PublicPublicationsController(PublicationService publications) {
        this.publications = publications;
    }

    @GetMapping
    public PageResponse<PublicacionResponse> list(@ModelAttribute PublicacionFiltro filter,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return publications.listPublic(filter, page, size);
    }

    @GetMapping("/{id}")
    public PublicationDetailResponse detail(@PathVariable long id) {
        return publications.detail(id);
    }
}

