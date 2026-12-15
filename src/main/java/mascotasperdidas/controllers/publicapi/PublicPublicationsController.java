package mascotasperdidas.controllers.publicapi;

import java.util.List;
import mascotasperdidas.api.dto.MapPublication;
import mascotasperdidas.api.dto.PublicationMatch;
import mascotasperdidas.api.dto.SimilarPublication;
import mascotasperdidas.services.SimilarPublicationService;
import org.springframework.http.ResponseEntity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.CommentResponse;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.api.dto.PublicationDetailResponse;
import mascotasperdidas.services.CommentService;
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

    private final CommentService comments;

    private final SimilarPublicationService similar;

    public PublicPublicationsController(PublicationService publications, CommentService comments,
            SimilarPublicationService similar) {
        this.similar = similar;
        this.comments = comments;
        this.publications = publications;
    }

    @GetMapping
    public PageResponse<PublicacionResponse> list(@ModelAttribute PublicacionFiltro filter,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return publications.listPublic(filter, page, size);
    }

    @GetMapping("/map")
    public List<MapPublication> map(@ModelAttribute PublicacionFiltro filter) {
        return publications.map(filter);
    }

    @GetMapping("/{id}/matches")
    public List<PublicationMatch> matches(@PathVariable long id) {
        return publications.matches(id);
    }

    @GetMapping("/{id}/similar")
    public ResponseEntity<List<SimilarPublication>> similar(@PathVariable long id) {
        var search = similar.search(id);
        return search.processing() ? ResponseEntity.accepted().header("Retry-After", "3").body(search.items())
                : ResponseEntity.ok(search.items());
    }

    @GetMapping("/{id}/comments")
    public PageResponse<CommentResponse> listComments(@PathVariable long id,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return comments.listPublic(id, page, size);
    }

    @GetMapping("/{id}")
    public PublicationDetailResponse detail(@PathVariable long id) {
        return publications.detail(id, false);
    }
}

