package mascotasperdidas.publication;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.Objects;

@Embeddable
public record Location(
        @Column(nullable = false) double latitude,
        @Column(nullable = false) double longitude,
        @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "zone_id") Zone zone) {
    public Location {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("location.latitude.range");
        }
        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("location.longitude.range");
        }
        Objects.requireNonNull(zone, "location.zone.required");
    }
}

