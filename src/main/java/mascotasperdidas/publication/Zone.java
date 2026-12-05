package mascotasperdidas.publication;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "zones")
public class Zone {
    @Id
    private String id;
    private String name;
    private String jurisdiction;

    protected Zone() {}

    public Zone(String id, String name, String jurisdiction) {
        this.id = id;
        rename(name, jurisdiction);
    }

    public void rename(String name, String jurisdiction) {
        this.name = name;
        this.jurisdiction = jurisdiction;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getJurisdiction() { return jurisdiction; }
}
