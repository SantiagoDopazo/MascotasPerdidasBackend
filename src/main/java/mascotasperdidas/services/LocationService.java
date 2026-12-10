package mascotasperdidas.services;

import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import mascotasperdidas.api.dto.ZoneResponse;
import mascotasperdidas.publication.GeographicArea;
import mascotasperdidas.publication.Location;
import mascotasperdidas.publication.Zone;
import mascotasperdidas.publication.ZoneRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class LocationService {
    public record Resolution(String areaId, String area, boolean exact, List<ZoneResponse> zones) {}
    public record SearchArea(String id, String name, String jurisdiction, double latitude, double longitude) {}
    public record SearchPlace(String id, String kind, String name, String jurisdiction, Double latitude, Double longitude) {}
    private record Center(String id, double latitude, double longitude) {}
    private final JdbcClient db;
    private final ZoneRepository zones;
    private final EntityManager entities;

    public LocationService(JdbcClient db, ZoneRepository zones, EntityManager entities) {
        this.entities = entities;
        this.db = db;
        this.zones = zones;
    }

    public List<SearchPlace> places() {
        var centers = db.sql("""
                SELECT z.zone_id AS id, coalesce(c.latitude, a.latitude) AS latitude,
                       coalesce(c.longitude, a.longitude) AS longitude
                FROM zone_geographic_areas z JOIN geographic_areas a ON a.id = z.area_id
                LEFT JOIN zone_map_centers c USING (zone_id, area_id)
                """).query(Center.class).list().stream().collect(Collectors.toMap(Center::id, Function.identity()));
        var places = new ArrayList<SearchPlace>();
        for (var zone : zones.findAllByOrderByNameAscJurisdictionAsc()) {
            var center = centers.get(zone.getId());
            places.add(new SearchPlace(zone.getId(), "ZONE", zone.getName(), zone.getJurisdiction(),
                    center == null ? null : center.latitude(), center == null ? null : center.longitude()));
        }
        db.sql("""
                SELECT id, name, category || ' · ' || province AS jurisdiction, latitude, longitude
                FROM geographic_areas ORDER BY province, name
                """).query(SearchArea.class).list().forEach(a -> places.add(new SearchPlace(a.id(), "AREA", a.name(),
                        a.jurisdiction(), a.latitude(), a.longitude())));
        return places;
    }

    public Resolution resolve(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || Math.abs(latitude) > 90
                || !Double.isFinite(longitude) || Math.abs(longitude) > 180) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Coordenadas inválidas");
        }
        var area = db.sql("""
                SELECT id, name, province AS jurisdiction, latitude, longitude FROM geographic_areas
                WHERE id = geographic_area_at(?, ?)
                """).params(longitude, latitude).query(SearchArea.class).optional();
        if (area.isEmpty()) return new Resolution(null, null, false, List.of());
        var place = area.get();
        boolean exact = "02".equals(place.id());
        var ids = exact ? db.sql("""
                SELECT b.zone_id FROM boundaries_at(?, ?) b
                JOIN zone_geographic_areas z ON z.zone_id = b.zone_id AND z.area_id = b.area_id
                """).params(longitude, latitude).query(String.class).list()
                : db.sql("SELECT zone_id FROM zone_geographic_areas WHERE area_id = ?")
                        .param(place.id()).query(String.class).list();
        var choices = zones.findAllById(ids).stream().map(ZoneResponse::from)
                .sorted(java.util.Comparator.comparing(ZoneResponse::name)).toList();
        var label = exact ? place.name() : place.name() + ", " + place.jurisdiction();
        return new Resolution(place.id(), label, exact && !choices.isEmpty(), choices);
    }

    public Location forPoint(double latitude, double longitude, String requestedZone) {
        var result = resolve(latitude, longitude);
        String zoneId = requestedZone;
        if (zoneId == null && result.exact() && result.zones().size() == 1) {
            zoneId = result.zones().get(0).id();
        }
        Zone zone = null;
        if (zoneId != null) {
            String selected = zoneId;
            if (result.zones().stream().noneMatch(z -> z.id().equals(selected))) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "La zona no corresponde al punto marcado");
            }
            zone = zones.getReferenceById(zoneId);
        } else if (result.exact()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Elegí uno de los barrios que comparten el límite");
        }
        var area = result.areaId() == null ? null : entities.getReference(GeographicArea.class, result.areaId());
        return new Location(latitude, longitude, zone, area);
    }
}
