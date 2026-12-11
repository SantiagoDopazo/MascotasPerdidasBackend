package mascotasperdidas.sighting;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.security.UserDetailsImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class SightingController {
    private final SightingService sightings;

    public SightingController(SightingService sightings) {
        this.sightings = sightings;
    }

    @PostMapping("/api/user/publications/{id}/sightings")
    @ResponseStatus(HttpStatus.CREATED)
    public SightingResponse create(@PathVariable long id, @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody SightingRequest request) {
        return sightings.create(id, principal.getUser(), request);
    }

    @GetMapping("/api/public/publications/{id}/sightings")
    public PageResponse<SightingResponse> list(@PathVariable long id,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int size,
            @RequestParam(required = false) @Min(1) Long containingId) {
        return sightings.list(id, page, size, containingId);
    }
}
