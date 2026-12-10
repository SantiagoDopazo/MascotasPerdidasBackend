package mascotasperdidas.publication;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.ListJoin;
import java.util.List;
import mascotasperdidas.api.dto.MapPublication;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class PublicationMapRepository {
    private final EntityManager entities;

    public PublicationMapRepository(EntityManager entities) {
        this.entities = entities;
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
