package mascotasperdidas.publication;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Embeddable
public record Location(
        @Column(nullable = false) double latitude,
        @Column(nullable = false) double longitude,
        @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "zone_id") Zone zone,
        @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "area_id", insertable = false, updatable = false) GeographicArea area) {
    public Location(double latitude, double longitude, Zone zone) {
        this(latitude, longitude, zone, null);
    }

    public String label() {
        if (zone != null) return zone.getName() + ", " + zone.getJurisdiction();
        return area == null ? "Zona sin identificar" : area.label();
    }

    public Location {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("location.latitude.range");
        }
        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("location.longitude.range");
        }
    }
}

