package mascotasperdidas.sighting;

import jakarta.persistence.*;
import java.time.Instant;
import mascotasperdidas.publication.GeographicArea;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.Zone;
import mascotasperdidas.user.User;

@Entity
@Table(name = "sightings")
public class Sighting {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Publication publication;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id")
    private User author;
    @ManyToOne(fetch = FetchType.LAZY)
    private Zone zone;
    @ManyToOne(fetch = FetchType.LAZY)
    private GeographicArea area;
    private Double latitude;
    private Double longitude;
    private Instant seenAt;
    private String landmark;
    private String details;

    protected Sighting() {}

    Sighting(Publication publication, User author, Zone zone, GeographicArea area, SightingRequest request) {
        this.publication = publication;
        this.author = author;
        this.zone = zone;
        this.area = area;
        this.latitude = request.latitude();
        this.longitude = request.longitude();
        this.seenAt = request.seenAt();
        this.landmark = request.landmark().strip();
        this.details = request.details().strip();
    }

    SightingResponse response() {
        String place = area == null ? "Zona sin identificar" : area.label();
        if (zone != null) place = zone.getName() + ", " + zone.getJurisdiction();
        return new SightingResponse(id, author.getName(), place, seenAt, landmark, details, latitude, longitude);
    }
}
