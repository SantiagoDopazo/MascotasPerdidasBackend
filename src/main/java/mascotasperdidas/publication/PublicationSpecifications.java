package mascotasperdidas.publication;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/// Arma la consulta del feed a partir de los filtros elegidos.
/// Siempre trae solo publicaciones ACTIVE; el resto de los filtros son opcionales.
public final class PublicationSpecifications {
    private PublicationSpecifications() {
    }
    public static Specification<Publication> activeWith(PublicationFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            // Siempre: solo publicaciones activas (columna etapa)
            conditions.add(cb.equal(root.get("state").get("code"), "ACTIVE"));
            // Tipo de animal (DOG / CAT)
            if (filter.species() != null) {
                conditions.add(cb.equal(root.get("characteristics").get("species"), filter.species()));
            }
            // Situacion de la mascota (LOST / FOUND)
            if (filter.type() != null) {
                conditions.add(cb.equal(root.get("type"), filter.type()));
            }
            // Zona: busca el texto en cualquier parte, sin distinguir mayusculas
            if (filter.zone() != null) {
                String literal = filter.zone().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
                conditions.add(cb.like(cb.lower(root.get("location").get("description")), "%" + literal + "%", '!'));
            }
            // Rango de fechas (cuando se perdio / encontro)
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
