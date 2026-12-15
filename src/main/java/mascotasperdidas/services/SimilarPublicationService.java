package mascotasperdidas.services;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import mascotasperdidas.api.dto.SimilarPublication;
import mascotasperdidas.petidentification.PetIdentificationRepository;
import mascotasperdidas.publication.SimilarPhoto;
import mascotasperdidas.petidentification.PhotoIdentificationWorker;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.publication.PublicationSpecifications;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SimilarPublicationService {
    private final PetIdentificationRepository photos;
    private final PublicationRepository publications;
    private final PhotoIdentificationWorker worker;

    public SimilarPublicationService(PetIdentificationRepository photos, PublicationRepository publications,
            PhotoIdentificationWorker worker) {
        this.photos = photos;
        this.publications = publications;
        this.worker = worker;
    }

    public record Search(List<SimilarPublication> items, boolean processing) {}

    @Transactional(readOnly = true)
    public Search search(long id) {
        var progress = photos.progress(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!progress.detected() && !progress.pending()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No hay fotos comparables.");
        }

        var matches = progress.detected() ? photos.getSimilarPosts(id) : List.<SimilarPhoto>of();
        boolean processing = progress.pending() || progress.candidatesPending();
        if (matches.isEmpty()) {
            if (processing && !worker.available()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
            return new Search(List.of(), processing);
        }

        var ids = matches.stream().map(SimilarPhoto::publicationId).toList();
        var visible = PublicationSpecifications.publiclyVisible().and((root, query, cb) -> root.get("id").in(ids));
        Map<Long, Publication> byId = publications.findAll(visible, Pageable.unpaged()).stream()
                .collect(Collectors.toMap(Publication::getId, Function.identity()));
        var items = matches.stream().filter(m -> byId.containsKey(m.publicationId())).map(m -> {
            var p = byId.get(m.publicationId());
            return new SimilarPublication(p.getId(), p.getTitle(), p.getType(), p.getCharacteristics().species(),
                    p.getLocation().label(), p.getOccurredAt().atZone(PublicationService.PUBLICATION_ZONE).toLocalDate(),
                    m.coverUrl(), m.photoUrl(), m.similarity());
        }).toList();
        return new Search(items, processing && worker.available());
    }
}

