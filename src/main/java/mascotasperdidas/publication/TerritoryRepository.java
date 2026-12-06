package mascotasperdidas.publication;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TerritoryRepository extends JpaRepository<Territory, String> {
    List<Territory> findByParent_Id(String parentId);
    List<Territory> findByParentIsNull();
}

