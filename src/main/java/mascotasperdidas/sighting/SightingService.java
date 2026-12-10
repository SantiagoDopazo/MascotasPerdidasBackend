package mascotasperdidas.sighting;

import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.publication.ZoneRepository;
import mascotasperdidas.services.LocationService;
import mascotasperdidas.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SightingService {
    private final PublicationRepository publications;
    private final ZoneRepository zones;
    private final SightingRepository sightings;
    private final LocationService locations;

    public SightingService(PublicationRepository publications, ZoneRepository zones,
            SightingRepository sightings, LocationService locations) {
        this.locations = locations;
        this.publications = publications;
        this.zones = zones;
        this.sightings = sightings;
    }

    @Transactional
    public SightingResponse create(long id, User author, SightingRequest request) {
        var publication = publications.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!publication.isPubliclyVisible()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta publicación ya no recibe avistamientos.");
        }
        if (request.latitude() != null && request.longitude() != null) {
            var location = locations.forPoint(request.latitude(), request.longitude(), request.zoneId());
            return sightings.save(new Sighting(publication, author, location.zone(), location.area(), request)).response();
        }
        if (request.latitude() != null || request.longitude() != null || request.zoneId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indicá las dos coordenadas del avistamiento.");
        }
        var zone = zones.findById(request.zoneId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La zona no existe."));
        return sightings.save(new Sighting(publication, author, zone, null, request)).response();
    }

    @Transactional(readOnly = true)
    public PageResponse<SightingResponse> list(long id, int page, int size) {
        publications.findById(id).filter(Publication::isPubliclyVisible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var result = sightings.findByPublicationIdOrderBySeenAtDescIdDesc(id, PageRequest.of(page, size));
        return PageResponse.from(result.map(Sighting::response));
    }
}
