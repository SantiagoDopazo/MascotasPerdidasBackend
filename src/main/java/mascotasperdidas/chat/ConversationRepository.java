package mascotasperdidas.chat;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findByPublicationIdAndInitiatorId(long publicationId, long initiatorId);

    @Query("""
            select c from Conversation c where c.id = :id
            and (c.initiator.id = :userId or c.publication.author.id = :userId)
            """)
    Optional<Conversation> findForParticipant(long id, long userId);
}

