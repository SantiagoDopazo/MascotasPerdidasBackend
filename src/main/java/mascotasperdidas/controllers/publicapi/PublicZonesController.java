package mascotasperdidas.controllers.publicapi;

import java.util.List;
import mascotasperdidas.publication.Zone;
import mascotasperdidas.publication.ZoneRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicZonesController {
    private final ZoneRepository zones;

    public PublicZonesController(ZoneRepository zones) {
        this.zones = zones;
    }

    @GetMapping("/api/public/zones")
    public List<Zone> list() {
        return zones.findAllByOrderByNameAscJurisdictionAsc();
    }
}
