package mascotasperdidas.report;

import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import mascotasperdidas.api.dto.ReportedPublication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Report r where r.id = :id")
    Optional<Report> findByIdForUpdate(long id);

    boolean existsByPublicationIdAndUserIdAndStatus(long publicationId, long userId, ReportStatus status);

    String PENDING_GROUPS = """
            FROM reports r JOIN publications p ON p.id = r.publication_id
            JOIN users u ON u.id = r.user_id
            WHERE r.status = 'PENDING'
            GROUP BY p.id, p.title
            HAVING count(*) >= :minimum
              AND bool_or((:category = '' OR r.category = :category)
                AND (cast(p.id as text) = :term OR
                     strpos(lower(concat_ws(' ', p.title, r.reason, r.details, u.email)), lower(:term)) > 0))
            """;

    @Query(value = """
            SELECT p.id AS "publicationId", p.title AS title, count(*) AS "reportCount",
                   max(r.created_at) AS "lastReportedAt"
            """ + PENDING_GROUPS + """
            ORDER BY CASE WHEN :byCount THEN count(*) END DESC,
                     max(r.created_at) DESC, p.id DESC
            """, countQuery = "SELECT count(*) FROM (SELECT p.id " + PENDING_GROUPS + ") groups_found",
            nativeQuery = true)
    Page<ReportedPublication> pendingGroups(String term, String category, int minimum, boolean byCount, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "publication", "publication.author", "publication.location.zone"})
    List<Report> findByPublicationIdAndStatusOrderByCreatedAtDescIdDesc(Long publicationId, ReportStatus status);

    List<Report> findByStatus(ReportStatus status);
}