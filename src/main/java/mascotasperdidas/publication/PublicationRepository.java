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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;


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


        int EMBEDDING_SIZE = 512;

        /// Guarda el embedding de una foto. Si la IA devolvio NOT_DETECTED,
        /// no se llama a este metodo y la foto queda sin embedding (NULL).
        default void saveEmbedding(long photoId, float[] embedding) {
            updateEmbedding(photoId, toVectorLiteral(embedding));
        }

        /// Devuelve las fotos mas parecidas al embedding recibido, de la mas
        /// parecida a la menos parecida. Solo busca en publicaciones ACTIVE
        /// y en fotos que tengan embedding.
        default List<SimilarPhoto> findSimilarPhotos(float[] embedding, int limit) {
            if (limit < 1) {
                throw new IllegalArgumentException("photo.similar.limit");
            }
            return findSimilarPhotosByVector(toVectorLiteral(embedding), limit);
        }

        @Modifying
        @Transactional
        @Query(value = "UPDATE photos SET embedding = CAST(:embedding AS vector) WHERE id = :photoId",
                nativeQuery = true)
        int updateEmbedding(long photoId, String embedding);

        @Query(value = """
            SELECT ph.publication_id AS "publicationId",
                   ph.url AS "url",
                   ph.position AS "position",
                   ph.embedding <=> CAST(:embedding AS vector) AS "distance"
            FROM photos ph
            JOIN publications p ON p.id = ph.publication_id
            WHERE p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation
              AND ph.embedding IS NOT NULL
            ORDER BY "distance", ph.id
            LIMIT :limit
            """, nativeQuery = true)
        List<SimilarPhoto> findSimilarPhotosByVector(String embedding, int limit);

        /// Convierte el float[] de la IA al formato de pgvector: "[0.1,0.2,...]"
        private static String toVectorLiteral(float[] embedding) {
            if (embedding == null || embedding.length != EMBEDDING_SIZE) {
                throw new IllegalArgumentException("photo.embedding.size");
            }
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < embedding.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(embedding[i]);
            }
            return sb.append(']').toString();
        }
    }
}



