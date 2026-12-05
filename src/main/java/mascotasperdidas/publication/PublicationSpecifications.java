package mascotasperdidas.publication;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class PublicationSpecifications {
    private PublicationSpecifications() {
    }

    public static Specification<Publication> active() {
        return (root, query, cb) -> cb.equal(root.get("state").get("code"), "ACTIVE");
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
            if (filter.zone() != null) {
                String literal = filter.zone().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
                conditions.add(cb.like(cb.lower(root.get("location").get("description")), "%" + literal + "%", '!'));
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

