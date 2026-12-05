package mascotasperdidas.services;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import mascotasperdidas.api.dto.*;
import mascotasperdidas.publication.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ZoneService {
    private final ZoneRepository zones;
    private final TerritoryRepository territories;

    public ZoneService(ZoneRepository zones, TerritoryRepository territories) {
        this.zones = zones;
        this.territories = territories;
    }

    @Transactional(readOnly = true)
    public List<ZoneResponse> list() {
        return zones.findAllByOrderByNameAscJurisdictionAsc().stream().map(ZoneResponse::from).toList();
    }

    public ZoneResponse create(ZoneRequest request) {
        return save(new Zone(UUID.randomUUID().toString(), request.name(), request.jurisdiction()), request);
    }

    public ZoneResponse update(String id, ZoneRequest request) {
        Zone zone = zones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return save(zone, request);
    }

    private ZoneResponse save(Zone zone, ZoneRequest request) {
        String label = key(request.jurisdiction());
        // Older clients send a display label. Keep the chosen parent on a name-only correction.
        if (zone.getTerritoryId() != null && key(zone.getJurisdiction()).equals(label)) {
            zone.locate(request.name(), territories.getReferenceById(zone.getTerritoryId()));
        } else {
            List<Territory> parents = territories.findAll().stream()
                    .filter(place -> TerritoryKind.LOCALITY.accepts(place.getKind()))
                    .filter(place -> key(place.jurisdictionLabel()).equals(label))
                    .sorted(Comparator.comparing(Territory::getKind).reversed()).toList();
            if (parents.size() > 1 && !(parents.size() == 2 && parents.get(0).getParent() != null
                    && parents.get(0).getParent().getId().equals(parents.get(1).getId()))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Elegí la jurisdicción por ID");
            }
            if (parents.isEmpty()) zone.rename(request.name(), request.jurisdiction());
            else zone.locate(request.name(), parents.get(0));
        }
        try {
            return ZoneResponse.from(zones.saveAndFlush(zone));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe esa zona en la jurisdicción", ex);
        }
    }

    private static String key(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}

