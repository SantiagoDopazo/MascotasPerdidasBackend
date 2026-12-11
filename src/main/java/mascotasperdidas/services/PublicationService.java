package mascotasperdidas.services;

import java.time.temporal.ChronoUnit;
import mascotasperdidas.api.dto.PublicationMatch;
import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.api.dto.MapPublication;
import mascotasperdidas.publication.NearbyPublicationRepository;
import mascotasperdidas.publication.SearchRadius;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import mascotasperdidas.api.dto.AutorResponse;
import mascotasperdidas.api.dto.FotoResponse;
import mascotasperdidas.api.dto.PublicationEdit;
import mascotasperdidas.publication.ClosureOutcome;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.PublicacionFiltro;
import mascotasperdidas.api.dto.PublicacionRequest;
import mascotasperdidas.api.dto.PublicacionResponse;
import mascotasperdidas.api.dto.PublicationDetailResponse;
import mascotasperdidas.publication.PetCharacteristics;
import mascotasperdidas.publication.Photo;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationFilter;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.publication.PublicationRepository.FeedPhoto;
import mascotasperdidas.publication.PublicationRepository.ReportSummary;
import mascotasperdidas.publication.PublicationSpecifications;
import mascotasperdidas.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PublicationService {
    private static final ZoneId PUBLICATION_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final Sort FEED_ORDER = Sort.by(Sort.Direction.DESC, "createdAt", "id");
    private final PublicationRepository publications;

    private final LocationService locations;
    private final NearbyPublicationRepository nearby;

    public PublicationService(PublicationRepository publications, LocationService locations, NearbyPublicationRepository nearby) {
        this.nearby = nearby;
        this.locations = locations;
        this.publications = publications;
    }

    @Transactional
    public Long create(User author, PublicacionRequest request) {
        return create(author, request, request.photos());
    }

    Long create(User author, PublicacionRequest request, List<String> photoReferences) {
        if (request.date().isAfter(LocalDate.now(PUBLICATION_ZONE))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha no puede ser futura");
        }
        var pet = new PetCharacteristics(request.species(), request.size(), request.colors(), request.distinctiveMarks());
        var location = locations.forPoint(request.latitude(), request.longitude(), request.zoneId());
        var photos = photoReferences.stream().map(Photo::new).toList();
        var publication = new Publication(author, request.type(), request.title(), request.description(), request.contact(),
                request.contactPhone(), request.contactEmail(), request.contactPublic(),
                pet, location, request.date().atStartOfDay(PUBLICATION_ZONE).toInstant(), photos);
        return publications.save(publication).getId();
    }

    @Transactional
    public void close(long id, User author, ClosureOutcome outcome) {
        Publication publication = lockOwned(id, author);
        try {
            publication.close(outcome);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La publicación ya no está activa", ex);
        }
    }

    private Publication lockOwned(long id, User author) {
        Publication publication = publications.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!publication.getAuthor().getId().equals(author.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return publication;
    }

    private Publication editable(long id, User author) {
        var publication = lockOwned(id, author);
        if (!publication.isPubliclyVisible()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El aviso ya no admite cambios");
        }
        return publication;
    }

    @Transactional
    public PublicationEdit editForm(long id, User author) {
        var p = editable(id, author);
        return new PublicationEdit(p.getEditRevision(), p.getTitle(), p.getDescription(), p.contactFor(true),
                p.contactPhoneFor(true), p.contactEmailFor(true), p.isContactPublic());
    }

    @Transactional
    public void edit(long id, User author, PublicationEdit edit, List<String> additionalPhotos) {
        var p = editable(id, author);
        if (p.getEditRevision() != edit.revision()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El aviso cambió desde que lo abriste");
        }
        if (!additionalPhotos.isEmpty() && p.getPhotos().size() + additionalPhotos.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El aviso admite hasta diez fotos");
        }
        p.revise(edit.title(), edit.description(), edit.contact(), edit.contactPhone(), edit.contactEmail(), edit.contactPublic());
        additionalPhotos.forEach(url -> p.addPhoto(new Photo(url)));
    }

    @Transactional(readOnly = true)
    public PageResponse<PublicacionResponse> listPublic(PublicacionFiltro request, int page, int size) {
        return list(request, page, size, PublicationSpecifications.publiclyVisible(), false);
    }

    @Transactional(readOnly = true)
    public PageResponse<PublicacionResponse> listByAuthor(long authorId, PublicacionFiltro request, int page, int size) {
        return list(request, page, size, PublicationSpecifications.byAuthor(authorId), true);
    }

    @Transactional(readOnly = true)
    public List<MapPublication> map(PublicacionFiltro request) {
        var filter = filter(request);
        if (filter.radius() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elegí un punto y un radio.");
        }
        return nearby.markers(PublicationSpecifications.publiclyVisible().and(PublicationSpecifications.matching(filter)));
    }

    @Transactional(readOnly = true)
    public List<PublicationMatch> matches(long id) {
        var source = publications.findById(id).filter(Publication::isPubliclyVisible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var lost = source.getType() == PublicationType.LOST;
        var opposite = lost ? PublicationType.FOUND : PublicationType.LOST;
        var date = source.getOccurredAt().atZone(PUBLICATION_ZONE).toLocalDate();
        var center = source.getLocation();
        var radius = new SearchRadius(center.latitude(), center.longitude(), 10);
        var filter = new PublicationFilter(source.getCharacteristics().species(), opposite, null, null,
                lost ? date.atStartOfDay(PUBLICATION_ZONE).toInstant() : null,
                lost ? null : date.plusDays(1).atStartOfDay(PUBLICATION_ZONE).toInstant(), radius);
        var visible = PublicationSpecifications.publiclyVisible().and(PublicationSpecifications.matching(filter));
        var candidates = nearby.closestMatches(visible.and((root, query, cb) ->
                cb.notEqual(root.get("author").get("id"), source.getAuthor().getId())), radius, opposite, 5);
        return candidates.stream().map(candidate -> {
            var candidateDate = candidate.occurredAt().atZone(PUBLICATION_ZONE).toLocalDate();
            return new PublicationMatch(candidate.id(), candidate.title(), candidate.type(), candidate.species(),
                    candidate.coverUrl(), new AutorResponse(candidate.authorId(), candidate.authorName()),
                    candidateDate, SearchRadius.distanceMeters(candidate.proximity()),
                    Math.abs(ChronoUnit.DAYS.between(date, candidateDate)));
        }).toList();
    }

    private PublicationFilter filter(PublicacionFiltro request) {
        var from = request.dateFrom();
        var to = request.dateTo();
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dateFrom debe ser anterior o igual a dateTo");
        }

        SearchRadius radius = null;
        if (request.latitude() != null || request.longitude() != null || request.radiusKm() != null) {
            if (request.latitude() == null || request.longitude() == null || request.radiusKm() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "latitude, longitude y radiusKm van juntos.");
            }
            try {
                radius = new SearchRadius(request.latitude(), request.longitude(), request.radiusKm());
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
            }
        }
        return new PublicationFilter(
                request.species(),
                request.type(),
                request.zoneId(), request.areaId(),
                from == null ? null : from.atStartOfDay(PUBLICATION_ZONE).toInstant(),
                to == null ? null : to.plusDays(1).atStartOfDay(PUBLICATION_ZONE).toInstant(), radius);
    }

    private PageResponse<PublicacionResponse> list(PublicacionFiltro request, int page, int size,
            Specification<Publication> visibility, boolean includeStatus) {
        var filter = filter(request);
        Page<Publication> result = publications.findAll(visibility.and(PublicationSpecifications.matching(filter)),
                PageRequest.of(page, size, FEED_ORDER));
        List<Long> ids = result.getContent().stream().map(Publication::getId).toList();
        Map<Long, List<FotoResponse>> photos = ids.isEmpty() ? Map.of() : publications.findFeedPhotos(ids).stream()
                .collect(Collectors.groupingBy(FeedPhoto::getPublicationId,
                        Collectors.mapping(PublicationService::toPhotoResponse, Collectors.toList())));
        Map<Long, String> reports = includeStatus && !ids.isEmpty() ? publications.findReportSummaries(ids).stream()
                .collect(Collectors.toMap(ReportSummary::getPublicationId, ReportSummary::getStatus)) : Map.of();
        return PageResponse.from(result.map(p -> toResponse(p, photos.getOrDefault(p.getId(), List.of()),
                includeStatus ? p.getState().getCode() : null,
                includeStatus && p.isWithdrawnByModeration() ? "WITHDRAWN" : reports.get(p.getId()))));
    }

    @Transactional(readOnly = true)
    public PublicationDetailResponse detail(long id, boolean authenticated) {
        Publication publication = publications.findById(id).filter(Publication::isPubliclyVisible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var photos = publications.findFeedPhotos(List.of(id)).stream().map(PublicationService::toPhotoResponse).toList();
        var pet = publication.getCharacteristics();
        return new PublicationDetailResponse(toResponse(publication, photos, null, null), pet.size(), pet.colors(),
                pet.distinctiveMarks(), publication.contactFor(authenticated), publication.contactPhoneFor(authenticated),
                publication.contactEmailFor(authenticated));
    }

    private static FotoResponse toPhotoResponse(FeedPhoto photo) {
        return new FotoResponse(photo.getId(), photo.getUrl());
    }

    private PublicacionResponse toResponse(Publication publication, List<FotoResponse> photos, String status, String moderationStatus) {
        var author = publication.getAuthor();
        var location = publication.getLocation();
        return new PublicacionResponse(publication.getId(), publication.getCharacteristics().species(),
                publication.getType(), publication.getTitle(), publication.getDescription(),
                location.zone() == null ? null : location.zone().getId(), location.label(), location.latitude(), location.longitude(),
                publication.getOccurredAt().atZone(PUBLICATION_ZONE).toLocalDate(),
                publication.getCreatedAt().atZone(PUBLICATION_ZONE).toLocalDateTime(),
                new AutorResponse(author.getId(), author.getName()), photos, status, moderationStatus,
                status == null ? null : publication.getClosureOutcome());
    }
}
