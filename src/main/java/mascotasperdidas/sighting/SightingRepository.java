package mascotasperdidas.sighting;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface SightingRepository extends JpaRepository<Sighting, Long> {
    @EntityGraph(attributePaths = {"author", "zone", "zone.territory", "area"})
    Page<Sighting> findByPublicationIdOrderBySeenAtDescIdDesc(long publicationId, Pageable pageable);
}
