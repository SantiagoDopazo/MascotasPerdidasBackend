package mascotasperdidas.publication;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "zones")
public class Zone {
    @Id private String id;
    private String name;
    private String jurisdiction;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "territory_id")
    private Territory territory;

    protected Zone() {}

    public Zone(String id, String name, String jurisdiction) {
        this.id = id;
        rename(name, jurisdiction);
    }

    public void rename(String name, String jurisdiction) {
        this.name = name;
        this.jurisdiction = jurisdiction;
        territory = null;
    }

    public void locate(String name, Territory territory) {
        this.name = name;
        this.territory = territory;
        jurisdiction = null;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getJurisdiction() { return territory == null ? jurisdiction : territory.jurisdictionLabel(); }

    @JsonIgnore
    public String getTerritoryId() { return territory == null ? null : territory.getId(); }
}

