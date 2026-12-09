package mascotasperdidas.chat;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByConversationIdOrderByIdDesc(long conversationId, Pageable pageable);

    @EntityGraph(attributePaths = {"conversation.publication.author", "conversation.initiator"})
    @Query("""
            select m from Message m where
            (m.conversation.initiator.id = :userId or m.conversation.publication.author.id = :userId)
            and m.id = (select max(last.id) from Message last where last.conversation = m.conversation)
            order by m.id desc
            """)
    Page<Message> findLatestForParticipant(long userId, Pageable pageable);
}

