package mascotasperdidas.api.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import mascotasperdidas.publication.PublicationType;
import mascotasperdidas.publication.Species;

public record PublicacionFiltro(
        Species tipoAnimal,
        PublicationType estado,
        String zona,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {
}