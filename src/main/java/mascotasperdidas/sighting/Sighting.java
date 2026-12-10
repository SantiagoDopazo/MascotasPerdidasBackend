package mascotasperdidas.sighting;

import jakarta.persistence.*;
import java.time.Instant;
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
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Zone zone;
    private Instant seenAt;
    private String landmark;
    private String details;

    protected Sighting() {}

    Sighting(Publication publication, User author, Zone zone, SightingRequest request) {
        this.publication = publication;
        this.author = author;
        this.zone = zone;
        this.seenAt = request.seenAt();
        this.landmark = request.landmark().strip();
        this.details = request.details().strip();
    }

    SightingResponse response() {
        return new SightingResponse(id, author.getName(), zone.getName() + ", " + zone.getJurisdiction(),
                seenAt, landmark, details);
    }
}
