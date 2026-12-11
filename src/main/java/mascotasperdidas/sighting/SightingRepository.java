package mascotasperdidas.sighting;

import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface SightingRepository extends JpaRepository<Sighting, Long> {
    @Query("""
            select count(other) from Sighting target left join Sighting other
              on other.publication = target.publication
             and (other.seenAt > target.seenAt or (other.seenAt = target.seenAt and other.id > target.id))
             where target.publication.id = :publicationId and target.id = :sightingId group by target.id
            """)
    Optional<Long> countPreceding(long publicationId, long sightingId);

    @EntityGraph(attributePaths = {"author", "zone", "zone.territory", "area"})
    Page<Sighting> findByPublicationIdOrderBySeenAtDescIdDesc(long publicationId, Pageable pageable);
}
