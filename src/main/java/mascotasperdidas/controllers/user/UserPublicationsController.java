package mascotasperdidas.controllers.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.CommentRequest;
import mascotasperdidas.api.dto.ClosePublicationRequest;
import mascotasperdidas.api.dto.PublicationEdit;
import org.springframework.web.bind.annotation.PutMapping;
import mascotasperdidas.api.dto.CommentResponse;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionRequest;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.api.dto.PublicationCreatedResponse;
import mascotasperdidas.api.dto.PublicationDetailResponse;
import mascotasperdidas.security.UserDetailsImpl;
import mascotasperdidas.services.CommentService;
import mascotasperdidas.services.PublicationService;
import mascotasperdidas.services.PublicationImages;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/user/publications")
public class UserPublicationsController {
    private final PublicationService publications;

    private final PublicationImages images;

    private final CommentService comments;

    public UserPublicationsController(PublicationService publications, PublicationImages images, CommentService comments) {
        this.comments = comments;
        this.images = images;
        this.publications = publications;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationCreatedResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody PublicacionRequest request) {
        return new PublicationCreatedResponse(publications.create(principal.getUser(), request));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationCreatedResponse upload(@AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestPart("publication") PublicacionRequest request,
            @RequestPart("photos") List<MultipartFile> photos) {
        return new PublicationCreatedResponse(images.create(principal.getUser(), request, photos));
    }

    @GetMapping("/{id}/edit")
    public PublicationEdit editForm(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal) {
        return publications.editForm(id, principal.getUser());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestPart("publication") PublicationEdit edit,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos) {
        images.edit(id, principal.getUser(), edit, photos == null ? List.of() : photos);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse createComment(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody CommentRequest request) {
        return comments.create(id, principal.getUser(), request.text());
    }

    @PostMapping("/{id}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody(required = false) ClosePublicationRequest request) {
        publications.close(id, principal.getUser(), request == null ? null : request.outcome());
    }

    @GetMapping(value = "/{id}/photos/{photoId}", produces = MediaType.IMAGE_JPEG_VALUE)
    public org.springframework.http.ResponseEntity<byte[]> ownerPhoto(@PathVariable long id, @PathVariable long photoId,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return org.springframework.http.ResponseEntity.ok().cacheControl(org.springframework.http.CacheControl.noStore())
                .body(images.ownerPhoto(id, photoId, principal.getUser().getId()));
    }

    @GetMapping("/{id}")
    public PublicationDetailResponse detail(@PathVariable long id) {
        return publications.detail(id, true);
    }

    @GetMapping
    public PageResponse<PublicacionResponse> list(@AuthenticationPrincipal UserDetailsImpl principal,
            @ModelAttribute PublicacionFiltro filter,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return publications.listByAuthor(principal.getUser().getId(), filter, page, size);
    }
}
