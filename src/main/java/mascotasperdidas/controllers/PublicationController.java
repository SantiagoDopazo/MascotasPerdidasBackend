package mascotasperdidas.controllers;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.services.PublicationFeedService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicationController {
    private final PublicationFeedService feed;

    public PublicationController(PublicationFeedService feed) {
        this.feed = feed;
    }

    @GetMapping
    public PageResponse<PublicacionResponse> list(@ModelAttribute PublicacionFiltro filter,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return feed.list(filter, page, size);
    }
}
