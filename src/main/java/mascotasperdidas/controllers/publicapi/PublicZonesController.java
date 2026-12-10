package mascotasperdidas.controllers.publicapi;

import java.util.List;
import mascotasperdidas.api.dto.ZoneResponse;
import mascotasperdidas.services.ZoneService;
import mascotasperdidas.services.LocationService;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicZonesController {
    private final ZoneService zones;

    private final LocationService locations;

    public PublicZonesController(ZoneService zones, LocationService locations) {
        this.zones = zones;
        this.locations = locations;
    }

    @GetMapping("/api/public/places")
    public List<LocationService.SearchPlace> places() { return locations.places(); }

    @GetMapping("/api/public/zones/resolve")
    public LocationService.Resolution resolve(@RequestParam double latitude, @RequestParam double longitude) {
        return locations.resolve(latitude, longitude);
    }

    @GetMapping("/api/public/zones")
    public List<ZoneResponse> list() { return zones.list(); }
}

