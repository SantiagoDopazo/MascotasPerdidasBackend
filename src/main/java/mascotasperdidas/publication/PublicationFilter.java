package mascotasperdidas.publication;

import java.time.Instant;

/// Filtros opcionales del feed. Si un campo es null, ese filtro no se aplica.
/// @param species  tipo de animal (DOG / CAT)
/// @param type     situacion de la mascota (LOST / FOUND)
/// @param zone     texto a buscar en la zona (no distingue mayusculas)
/// @param from     fecha desde (inclusive)
/// @param until    comienzo del día siguiente a fechaHasta (exclusivo)
public record PublicationFilter(Species species, PublicationType type, String zone, Instant from, Instant until) {
    public PublicationFilter {
        zone = (zone == null || zone.isBlank()) ? null : zone.strip();
    }
}
