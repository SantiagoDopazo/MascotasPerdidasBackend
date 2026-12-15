package mascotasperdidas.petidentification;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import mascotasperdidas.publication.SimilarPhoto;
import mascotasperdidas.publication.Species;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PetIdentificationRepository {
    private final JdbcClient db;

    public PetIdentificationRepository(JdbcClient db) {
        this.db = db;
    }

    public record Photo(long id, Species species, byte[] jpeg) {}

    // La misma consulta recoge altas, fotos agregadas al editar y avisos anteriores.
    // Reservar un lote corto permite reiniciar el proceso sin perder fotos pendientes.
    public List<Photo> claimPhotos() {
        return db.sql("""
                WITH pending AS (
                    SELECT f.id, p.species, f.publication_id
                    FROM photos f JOIN publications p ON p.id = f.publication_id
                    WHERE p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation
                      AND f.jpeg IS NOT NULL AND f.embedding IS NULL AND f.detected_species IS NULL
                      AND (f.identification_retry_at IS NULL OR f.identification_retry_at <= now())
                    ORDER BY f.id DESC LIMIT 10 FOR UPDATE OF f SKIP LOCKED
                )
                UPDATE photos f SET identification_retry_at = now() + interval '1 minute'
                FROM pending b WHERE f.id = b.id AND b.publication_id =
                    (SELECT publication_id FROM pending ORDER BY id DESC LIMIT 1)
                RETURNING f.id, b.species, f.jpeg
                """).query(Photo.class).list();
    }

    @Transactional
    public void saveResults(List<Photo> photos, List<PetIdentity> identities) {
        if (identities == null || identities.size() != photos.size()) {
            throw new IllegalArgumentException("La IA debe responder una vez por foto");
        }
        for (int i = 0; i < photos.size(); i++) {
            var photo = photos.get(i);
            var identity = identities.get(i);
            identity.validateFor(photo.species());
            // No guardar si se retiró el aviso o ya se procesó la foto.
            db.sql("""
                    UPDATE photos f SET embedding = CAST(? AS vector), detected_species = ?,
                        detection_confidence = ?, identification_retry_at = NULL
                    FROM publications p WHERE f.id = ? AND f.publication_id = p.id
                      AND p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation
                      AND f.embedding IS NULL AND f.detected_species IS NULL
                    """).params(identity.embedding() == null ? null : Arrays.toString(identity.embedding()),
                            identity.petTypeDetected().name(), identity.confidence(), photo.id()).update();
        }
    }

    public record Progress(boolean detected, boolean pending, boolean candidatesPending) {}

    public Optional<Progress> progress(long publicationId) {
        return db.sql("""
                SELECT EXISTS (SELECT FROM photos WHERE publication_id = p.id AND embedding IS NOT NULL) AS detected,
                       EXISTS (SELECT FROM photos WHERE publication_id = p.id AND jpeg IS NOT NULL
                                AND embedding IS NULL AND detected_species IS NULL) AS pending,
                       EXISTS (SELECT FROM publications c JOIN photos f ON f.publication_id = c.id
                               WHERE c.species = p.species AND c.type <> p.type
                                 AND c.status = 'ACTIVE' AND NOT c.withdrawn_by_moderation
                                 AND f.jpeg IS NOT NULL AND f.embedding IS NULL
                                 AND f.detected_species IS NULL) AS candidates_pending
                FROM publications p
                WHERE p.id = ? AND p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation
                """).param(publicationId).query(Progress.class).optional();
    }

    // De cada aviso opuesto se muestra la foto del par más cercano.
    public List<SimilarPhoto> getSimilarPosts(long publicationId) {
        return db.sql("""
                WITH best AS (
                    SELECT DISTINCT ON (target.publication_id)
                           target.publication_id, target.url AS photo_url,
                           source.embedding <=> target.embedding AS distance
                    FROM publications p
                    JOIN photos source ON source.publication_id = p.id
                    JOIN publications candidate ON candidate.species = p.species AND candidate.type <> p.type
                    JOIN photos target ON target.publication_id = candidate.id
                    WHERE p.id = ? AND p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation
                      AND candidate.status = 'ACTIVE' AND NOT candidate.withdrawn_by_moderation
                      AND source.embedding IS NOT NULL AND target.embedding IS NOT NULL
                    ORDER BY target.publication_id, distance, source.id, target.id
                )
                SELECT publication_id, photo_url, distance,
                       (SELECT url FROM photos WHERE publication_id = best.publication_id
                        ORDER BY position, id LIMIT 1) AS cover_url
                FROM best ORDER BY distance, publication_id
                """).param(publicationId).query(SimilarPhoto.class).list();
    }
}

