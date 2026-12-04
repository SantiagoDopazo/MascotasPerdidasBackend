package mascotasperdidas.services;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import mascotasperdidas.api.dto.AutorResponse;
import mascotasperdidas.api.dto.FotoResponse;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionRequest;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.publication.Location;
import mascotasperdidas.publication.PetCharacteristics;
import mascotasperdidas.publication.Photo;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationFilter;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.publication.PublicationRepository.FeedPhoto;
import mascotasperdidas.publication.PublicationSpecifications;
import mascotasperdidas.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PublicationService {
    private static final ZoneId PUBLICATION_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final Sort FEED_ORDER = Sort.by(Sort.Direction.DESC, "createdAt", "id");
    private final PublicationRepository publications;

    public PublicationService(PublicationRepository publications) {
        this.publications = publications;
    }

    @Transactional
    public Long create(User author, PublicacionRequest request) {
        if (request.fecha().isAfter(LocalDate.now(PUBLICATION_ZONE))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha no puede ser futura");
        }
        var pet = new PetCharacteristics(request.tipoAnimal(), request.size(), request.colors(), request.distinctiveMarks());
        var location = new Location(request.latitude(), request.longitude(), request.zona());
        var photos = request.fotos().stream().map(Photo::new).toList();
        var publication = new Publication(author, request.estado(), request.titulo(), request.descripcion(),
                pet, location, request.fecha().atStartOfDay(PUBLICATION_ZONE).toInstant(), photos);
        return publications.save(publication).getId();
    }

    @Transactional(readOnly = true)
    public PageResponse<PublicacionResponse> list(PublicacionFiltro request, int page, int size) {
        var from = request.fechaDesde();
        var to = request.fechaHasta();
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fechaDesde debe ser anterior o igual a fechaHasta");
        }

        var filter = new PublicationFilter(
                request.tipoAnimal(),
                request.estado(),
                request.zona(),
                from == null ? null : from.atStartOfDay(PUBLICATION_ZONE).toInstant(),
                to == null ? null : to.plusDays(1).atStartOfDay(PUBLICATION_ZONE).toInstant());
        Page<Publication> result = publications.findAll(PublicationSpecifications.activeWith(filter),
                PageRequest.of(page, size, FEED_ORDER));
        List<Long> ids = result.getContent().stream().map(Publication::getId).toList();
        Map<Long, List<FotoResponse>> photos = ids.isEmpty() ? Map.of() : publications.findFeedPhotos(ids).stream()
                .collect(Collectors.groupingBy(FeedPhoto::getPublicationId,
                        Collectors.mapping(row -> new FotoResponse(row.getId(), row.getUrl()), Collectors.toList())));
        return PageResponse.from(result.map(p -> toResponse(p, photos.getOrDefault(p.getId(), List.of()))));
    }

    private PublicacionResponse toResponse(Publication publication, List<FotoResponse> photos) {
        var author = publication.getAuthor();
        return new PublicacionResponse(publication.getId(), publication.getCharacteristics().species(),
                publication.getType(), publication.getTitle(), publication.getDescription(),
                publication.getLocation().description(), publication.getOccurredAt().atZone(PUBLICATION_ZONE).toLocalDate(),
                publication.getCreatedAt().atZone(PUBLICATION_ZONE).toLocalDateTime(),
                new AutorResponse(author.getId(), author.getName()), photos);
    }
}
