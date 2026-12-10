package mascotasperdidas.sighting;

import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.publication.ZoneRepository;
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

    public SightingService(PublicationRepository publications, ZoneRepository zones, SightingRepository sightings) {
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
        var zone = zones.findById(request.zoneId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La zona no existe."));
        return sightings.save(new Sighting(publication, author, zone, request)).response();
    }

    @Transactional(readOnly = true)
    public PageResponse<SightingResponse> list(long id, int page, int size) {
        publications.findById(id).filter(Publication::isPubliclyVisible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var result = sightings.findByPublicationIdOrderBySeenAtDescIdDesc(id, PageRequest.of(page, size));
        return PageResponse.from(result.map(Sighting::response));
    }
}
