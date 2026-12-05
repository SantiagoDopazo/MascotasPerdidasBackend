package mascotasperdidas.controllers.admin;

import jakarta.validation.Valid;
import mascotasperdidas.api.dto.ZoneRequest;
import mascotasperdidas.api.dto.ZoneResponse;
import mascotasperdidas.services.ZoneService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/zones")
public class AdminZonesController {
    private final ZoneService zones;

    public AdminZonesController(ZoneService zones) {
        this.zones = zones;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZoneResponse create(@Valid @RequestBody ZoneRequest request) {
        return zones.create(request);
    }

    @PutMapping("/{id}")
    public ZoneResponse update(@PathVariable String id, @Valid @RequestBody ZoneRequest request) {
        return zones.update(id, request);
    }
}
