
package mascotasperdidas.petidentification;

import java.util.List;
import mascotasperdidas.publication.Publication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PetIdentificationRepository extends JpaRepository<Publication, Long> {

    @Query(value = """
            WITH source_publication AS (
                SELECT
                    id,
                    species,
                    CASE type
                        WHEN 'LOST' THEN 'FOUND'
                        WHEN 'FOUND' THEN 'LOST'
                    END AS target_type
                FROM publications
                WHERE id = :publicationId
                  AND type IN ('LOST', 'FOUND')
            ),
            source_photos AS (
                SELECT
                    photo.id,
                    photo.embedding
                FROM photos photo
                INNER JOIN source_publication source
                    ON source.id = photo.publication_id
                WHERE photo.embedding IS NOT NULL
            ),
            image_similarities AS (
                SELECT
                    source.id AS source_photo_id,
                    target.id AS target_photo_id,
                    target.publication_id,
                    1 - (source.embedding <=> target.embedding) AS similarity
                FROM source_photos source
                CROSS JOIN photos target
                INNER JOIN publications target_publication
                    ON target_publication.id = target.publication_id
                INNER JOIN source_publication source_publication
                    ON target_publication.species = source_publication.species
                   AND target_publication.type = source_publication.target_type
                WHERE target.publication_id <> :publicationId
                  AND target.embedding IS NOT NULL
            ),
            ranked_publications AS (
                SELECT
                    publication_id,
                    similarity,
                    ROW_NUMBER() OVER (
                        PARTITION BY publication_id
                        ORDER BY similarity DESC, source_photo_id, target_photo_id
                    ) AS publication_match_rank
                FROM image_similarities
            )
            SELECT publication.*
            FROM publications publication
            INNER JOIN ranked_publications ranked
                ON ranked.publication_id = publication.id
            WHERE ranked.publication_match_rank = 1
            ORDER BY ranked.similarity DESC, publication.id
            """, nativeQuery = true)
    List<Publication> getSimilarPosts(@Param("publicationId") long publicationId);
}
