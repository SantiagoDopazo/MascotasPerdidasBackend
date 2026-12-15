package mascotasperdidas.publication;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PublicationRepository extends JpaRepository<Publication, Long>, JpaSpecificationExecutor<Publication> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Publication p where p.id = :id")
    Optional<Publication> findByIdForUpdate(long id);

    @Query("select p from Publication p where type(p.state) = :stateType order by p.createdAt desc, p.id desc")
    Page<Publication> findByStateType(Class<? extends PublicationState> stateType, Pageable pageable);

    default Page<Publication> findActive(Pageable pageable) {
        return findByStateType(ActivePublication.class, pageable);
    }

    @Override
    @EntityGraph(attributePaths = {"author", "location.zone", "location.area"})
    Page<Publication> findAll(Specification<Publication> spec, Pageable pageable);

    @Query(value = """
            SELECT publication_id AS "publicationId", id, url FROM photos
            WHERE publication_id IN (:ids) ORDER BY publication_id, position, id
            """, nativeQuery = true)
    List<FeedPhoto> findFeedPhotos(List<Long> ids);

    @Query(value = """
            SELECT publication_id AS "publicationId",
                   CASE WHEN bool_or(status = 'PENDING') THEN 'PENDING' ELSE 'REVIEWED' END AS status
            FROM reports WHERE publication_id IN (:ids) AND status IN ('PENDING', 'REVIEWED')
            GROUP BY publication_id
            """, nativeQuery = true)
    List<ReportSummary> findReportSummaries(List<Long> ids);

    interface ReportSummary {
        Long getPublicationId();
        String getStatus();
    }

    interface FeedPhoto {
        Long getPublicationId();
        Long getId();
        String getUrl();
    }
}

