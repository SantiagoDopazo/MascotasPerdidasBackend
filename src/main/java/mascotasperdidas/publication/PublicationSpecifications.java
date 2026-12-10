package mascotasperdidas.publication;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class PublicationSpecifications {
    private PublicationSpecifications() {
    }

    public static Specification<Publication> publiclyVisible() {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("state").get("code"), "ACTIVE"),
                cb.isFalse(root.get("withdrawnByModeration")));
    }

    public static Specification<Publication> byAuthor(long authorId) {
        return (root, query, cb) -> cb.equal(root.get("author").get("id"), authorId);
    }

    public static Specification<Publication> matching(PublicationFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (filter.species() != null) {
                conditions.add(cb.equal(root.get("characteristics").get("species"), filter.species()));
            }
            if (filter.type() != null) {
                conditions.add(cb.equal(root.get("type"), filter.type()));
            }
            if (filter.zoneId() != null) {
                conditions.add(cb.equal(root.get("location").get("zone").get("id"), filter.zoneId()));
            }
            if (filter.areaId() != null && !filter.areaId().isBlank()) {
                conditions.add(cb.equal(root.get("location").get("area").get("id"), filter.areaId()));
            }
            if (filter.radius() != null) {
                var radius = filter.radius();
                conditions.add(cb.ge(radius.proximity(root.get("location"), cb), radius.minimumProximity()));
            }
            if (filter.from() != null) {
                conditions.add(cb.greaterThanOrEqualTo(root.get("occurredAt"), filter.from()));
            }
            if (filter.until() != null) {
                conditions.add(cb.lessThan(root.get("occurredAt"), filter.until()));
            }
            return cb.and(conditions.toArray(new Predicate[0]));
        };
    }
}

