package mascotasperdidas.services;

import jakarta.persistence.EntityManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;
import mascotasperdidas.api.dto.PublicacionRequest;
import mascotasperdidas.api.dto.PublicationEdit;
import mascotasperdidas.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PublicationImages {
    private static final String PATH = "/api/public/photos/";
    private final PublicationService publications;
    private final EntityManager entities;
    private final JdbcTemplate jdbc;

    public PublicationImages(PublicationService publications, EntityManager entities, JdbcTemplate jdbc) {
        this.publications = publications;
        this.entities = entities;
        this.jdbc = jdbc;
    }

    @Transactional
    public long create(User author, PublicacionRequest request, List<MultipartFile> files) {
        if (!request.photos().isEmpty() || files.isEmpty() || files.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adjuntá entre una y diez fotos");
        }
        var urls = files.stream().map(file -> PATH + UUID.randomUUID()).toList();
        long id = publications.create(author, request, urls);
        storePhotos(id, files, urls);
        return id;
    }

    @Transactional
    public void edit(long id, User author, PublicationEdit edit, List<MultipartFile> files) {
        var urls = files.stream().map(file -> PATH + UUID.randomUUID()).toList();
        publications.edit(id, author, edit, urls);
        storePhotos(id, files, urls);
    }

    private void storePhotos(long id, List<MultipartFile> files, List<String> urls) {
        entities.flush();
        for (int i = 0; i < files.size(); i++) {
            int updated = jdbc.update("UPDATE photos SET jpeg = ? WHERE publication_id = ? AND url = ?",
                    jpeg(files.get(i)), id, urls.get(i));
            if (updated != 1) throw new IllegalStateException("No se pudo guardar la foto");
        }
    }

    private byte[] jpeg(MultipartFile file) {
        try (var input = file.getInputStream(); var stream = ImageIO.createImageInputStream(input)) {
            var reader = ImageIO.getImageReadersByFormatName("JPEG").next();
            try {
                reader.setInput(stream, true, true);
                if (reader.getWidth(0) > 1920 || reader.getHeight(0) > 1920) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto supera los 1920 píxeles");
                }
                var output = new ByteArrayOutputStream();
                ImageIO.write(reader.read(0), "JPEG", output);
                return output.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto debe ser un JPEG válido", ex);
        }
    }

    public byte[] ownerPhoto(long publicationId, long photoId, long ownerId) {
        return jdbc.query("""
                SELECT f.jpeg FROM photos f JOIN publications p ON p.id = f.publication_id
                WHERE p.id = ? AND f.id = ? AND p.user_id = ? AND f.jpeg IS NOT NULL
                """, (rs, row) -> rs.getBytes(1), publicationId, photoId, ownerId).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public byte[] activePhoto(UUID id) {
        return jdbc.query("""
                SELECT f.jpeg FROM photos f JOIN publications p ON p.id = f.publication_id
                WHERE f.url = ? AND f.jpeg IS NOT NULL AND p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation
                """, (rs, row) -> rs.getBytes(1), PATH + id).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
