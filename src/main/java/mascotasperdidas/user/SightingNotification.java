package mascotasperdidas.user;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import java.time.Instant;
import mascotasperdidas.sighting.Sighting;

@Entity
@DiscriminatorValue("SIGHTING")
public class SightingNotification extends Notification {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sighting_id", unique = true, updatable = false)
    private Sighting sighting;

    protected SightingNotification() {}

    public SightingNotification(Sighting sighting, User recipient) {
        super(recipient, Instant.now());
        this.sighting = sighting;
    }
}
