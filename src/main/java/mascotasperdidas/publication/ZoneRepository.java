package mascotasperdidas.publication;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZoneRepository extends JpaRepository<Zone, String> {
    interface LocalityName {
        String getId();
        String getName();
    }

    List<LocalityName> findByTerritory_Id(String territoryId);

    List<Zone> findAllByOrderByNameAscJurisdictionAsc();
}
