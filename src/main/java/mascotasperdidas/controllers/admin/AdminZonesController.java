package mascotasperdidas.controllers.admin;

import jakarta.validation.Valid;
import mascotasperdidas.api.dto.ZoneRequest;
import mascotasperdidas.publication.Zone;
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
    public Zone create(@Valid @RequestBody ZoneRequest request) {
        return zones.create(request);
    }

    @PutMapping("/{id}")
    public Zone update(@PathVariable String id, @Valid @RequestBody ZoneRequest request) {
        return zones.update(id, request);
    }
}
