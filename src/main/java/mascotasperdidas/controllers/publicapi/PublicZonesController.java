package mascotasperdidas.controllers.publicapi;

import java.util.List;
import mascotasperdidas.api.dto.ZoneResponse;
import mascotasperdidas.services.ZoneService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicZonesController {
    private final ZoneService zones;

    public PublicZonesController(ZoneService zones) { this.zones = zones; }

    @GetMapping("/api/public/zones")
    public List<ZoneResponse> list() { return zones.list(); }
}

