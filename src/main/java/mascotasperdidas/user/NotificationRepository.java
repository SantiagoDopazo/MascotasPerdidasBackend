package mascotasperdidas.user;

import java.util.Optional;
import mascotasperdidas.api.dto.NotificationItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    long countByRecipientIdAndReadStatus(long recipientId, ReadStatus status);

    Optional<Notification> findByIdAndRecipientId(long id, long recipientId);

    @Query(value = """
            SELECT n.id, n.type, n.read_status AS "readStatus", n.created_at AS "createdAt",
                   s.id AS "sightingId", s.landmark AS landmark, s.seen_at AS "seenAt",
                   m.conversation_id AS "conversationId", u.username AS actor, p.title AS "publicationTitle",
                   CASE WHEN p.status = 'ACTIVE' AND NOT p.withdrawn_by_moderation THEN p.id END AS "activePublicationId"
              FROM notifications n
              LEFT JOIN comments c ON c.id = n.comment_id
              LEFT JOIN sightings s ON s.id = n.sighting_id
              LEFT JOIN messages m ON m.id = n.message_id
              LEFT JOIN conversations t ON t.id = m.conversation_id
              LEFT JOIN users u ON u.id = COALESCE(c.user_id, m.sender_id, s.user_id)
              LEFT JOIN publications p ON p.id = COALESCE(c.publication_id, t.publication_id, s.publication_id)
             WHERE n.recipient_id = :recipientId
             ORDER BY n.created_at DESC, n.id DESC
            """, countQuery = "SELECT count(*) FROM notifications WHERE recipient_id = :recipientId", nativeQuery = true)
    Page<NotificationItem> inbox(long recipientId, Pageable pageable);
}

