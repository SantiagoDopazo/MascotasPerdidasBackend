package mascotasperdidas.services;

import java.util.UUID;
import mascotasperdidas.api.dto.ZoneRequest;
import mascotasperdidas.publication.Zone;
import mascotasperdidas.publication.ZoneRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ZoneService {
    private final ZoneRepository zones;

    public ZoneService(ZoneRepository zones) {
        this.zones = zones;
    }

    public Zone create(ZoneRequest request) {
        return save(new Zone(UUID.randomUUID().toString(), request.name(), request.jurisdiction()));
    }

    public Zone update(String id, ZoneRequest request) {
        Zone zone = zones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        zone.rename(request.name(), request.jurisdiction());
        return save(zone);
    }

    private Zone save(Zone zone) {
        try {
            return zones.saveAndFlush(zone);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe esa zona en la jurisdicción", ex);
        }
    }
}
