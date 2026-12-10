package mascotasperdidas.publication;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.ListJoin;
import java.time.Instant;
import java.util.List;
import mascotasperdidas.api.dto.MapPublication;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class NearbyPublicationRepository {
    private final EntityManager entities;

    public NearbyPublicationRepository(EntityManager entities) {
        this.entities = entities;
    }

    public record Candidate(long id, String title, PublicationType type, Species species, String coverUrl,
            long authorId, String authorName, Instant occurredAt, double proximity) {}

    public List<Candidate> closestMatches(Specification<Publication> specification, SearchRadius radius,
            PublicationType candidateType, int limit) {
        var cb = entities.getCriteriaBuilder();
        var query = cb.createQuery(Candidate.class);
        var candidate = query.from(Publication.class);
        var proximity = radius.proximity(candidate.get("location"), cb);
        var date = candidate.get("occurredAt");
        var author = candidate.get("author");
        ListJoin<Publication, Photo> cover = candidate.joinList("photos", JoinType.LEFT);
        cover.on(cb.equal(cover.index(), 0));
        query.select(cb.construct(Candidate.class, candidate.get("id"), candidate.get("title"),
                candidate.get("type"), candidate.get("characteristics").get("species"), cover.get("reference"),
                author.get("id"), author.get("name"), date, proximity));
        query.where(specification.toPredicate(candidate, query, cb))
                .orderBy(cb.desc(proximity), candidateType == PublicationType.FOUND ? cb.asc(date) : cb.desc(date),
                        cb.asc(candidate.get("id")));
        return entities.createQuery(query).setMaxResults(limit).getResultList();
    }

    public List<MapPublication> markers(Specification<Publication> specification) {
        var cb = entities.getCriteriaBuilder();
        var query = cb.createQuery(MapPublication.class);
        var publication = query.from(Publication.class);
        var point = publication.get("location");
        ListJoin<Publication, Photo> cover = publication.joinList("photos", JoinType.LEFT);
        cover.on(cb.equal(cover.index(), 0));
        query.select(cb.construct(MapPublication.class, publication.get("id"), publication.get("title"),
                publication.get("type"), publication.get("characteristics").get("species"),
                point.get("latitude"), point.get("longitude"), cover.get("reference")));
        query.where(specification.toPredicate(publication, query, cb)).orderBy(cb.asc(publication.get("id")));
        return entities.createQuery(query).getResultList();
    }
}
