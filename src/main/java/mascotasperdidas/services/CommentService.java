package mascotasperdidas.services;

import mascotasperdidas.api.dto.CommentResponse;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.publication.Comment;
import mascotasperdidas.publication.CommentRepository;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentService {
    private final PublicationRepository publications;
    private final CommentRepository comments;

    private final NotificationService notifications;

    public CommentService(PublicationRepository publications, CommentRepository comments,
            NotificationService notifications) {
        this.publications = publications;
        this.comments = comments;
        this.notifications = notifications;
    }

    @Transactional
    public CommentResponse create(long publicationId, User author, String text) {
        Publication publication = publications.findByIdForUpdate(publicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Comment comment;
        try {
            comment = publication.addComment(author, text);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La publicación ya no está disponible", ex);
        }
        Comment saved = comments.save(comment);
        notifications.notifyPublicationAuthor(saved);
        return CommentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> listPublic(long publicationId, int page, int size) {
        publications.findById(publicationId).filter(Publication::isPubliclyVisible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var pageable = PageRequest.of(page, size, Sort.by("createdAt", "id"));
        return PageResponse.from(comments.findByPublicationId(publicationId, pageable).map(CommentResponse::from));
    }
}

