package mascotasperdidas.publication;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;

public record SearchRadius(double latitude, double longitude, double km) {
    private static final double EARTH_RADIUS_KM = 6371.0088;

    public SearchRadius {
        if (!Double.isFinite(latitude) || Math.abs(latitude) > 90
                || !Double.isFinite(longitude) || Math.abs(longitude) > 180
                || !Double.isFinite(km) || km < 0.1 || km > 50) {
            throw new IllegalArgumentException("Indicá coordenadas válidas y un radio entre 0,1 y 50 km.");
        }
    }

    // The cosine of the central angle increases as two points get closer.
    public Expression<Double> proximity(Path<Location> location, CriteriaBuilder cb) {
        var lat = cb.function("radians", Double.class, location.get("latitude"));
        var deltaLon = cb.function("radians", Double.class, cb.diff(location.<Double>get("longitude"), longitude));
        double centerLat = Math.toRadians(latitude);
        var north = cb.prod(Math.sin(centerLat), cb.function("sin", Double.class, lat));
        var east = cb.prod(Math.cos(centerLat), cb.function("cos", Double.class, lat));
        return cb.sum(north, cb.prod(east, cb.function("cos", Double.class, deltaLon)));
    }

    public static int distanceMeters(double proximity) {
        double angle = Math.acos(Math.max(-1, Math.min(1, proximity)));
        return (int) Math.round(EARTH_RADIUS_KM * 1000 * angle);
    }

    double minimumProximity() {
        return Math.cos(km / EARTH_RADIUS_KM);
    }
}
