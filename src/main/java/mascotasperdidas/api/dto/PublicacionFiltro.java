package mascotasperdidas.api.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicacionFiltro(
        Species species,
        PublicationType type,
        String zoneId,
        String areaId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        Double latitude, Double longitude, Double radiusKm) {
}

