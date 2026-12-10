package mascotasperdidas.publication;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "geographic_areas")
public class GeographicArea {
    @Id private String id;
    private String name;
    private String province;

    public String getId() { return id; }

    public String label() {
        return "02".equals(id) ? name : name + ", " + province;
    }
}
