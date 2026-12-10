package mascotasperdidas;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import mascotasperdidas.chat.ConversationService;
import mascotasperdidas.publication.*;
import mascotasperdidas.services.NotificationService;
import mascotasperdidas.user.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
class MessageNotificationTest {
    @Autowired ConversationService chat;
    @Autowired NotificationService notifications;
    @Autowired UserRepository users;
    @Autowired PublicationRepository publications;
    @Autowired ZoneRepository zones;

    private User participant() {
        String name = UUID.randomUUID().toString();
        return users.save(new User(name, name + "@example.invalid", "!"));
    }

    @Test void eachMessageNotifiesOnlyTheOtherParticipant() {
        User owner = participant();
        User finder = participant();
        var publication = publications.save(new Publication(owner, PublicationType.LOST, "Polo", "Perro blanco",
                new PetCharacteristics(Species.DOG, PetSize.MEDIUM, "Blanco", ""),
                new Location(-34.6, -58.4, zones.getReferenceById("caba-almagro")), Instant.now(), List.of()));
        var first = chat.contact(publication.getId(), finder, "Lo vi en la plaza");
        assertThat(notifications.unreadCount(owner.getId())).isOne();
        assertThat(notifications.unreadCount(finder.getId())).isZero();
        var notice = notifications.list(owner.getId(), 0, 10).content().get(0);
        assertThat(notice.getType()).isEqualTo("MESSAGE");
        assertThat(notice.getActor()).isEqualTo(finder.getName());
        assertThat(notice.getPublicationTitle()).isEqualTo("Polo");
        assertThat(notice.getConversationId()).isEqualTo(first.conversationId());
        notifications.setStatus(owner.getId(), notice.getId(), ReadStatus.READ);

        chat.reply(first.conversationId(), owner, "Gracias");
        assertThat(notifications.unreadCount(owner.getId())).isZero();
        assertThat(notifications.unreadCount(finder.getId())).isOne();
        assertThat(notifications.list(finder.getId(), 0, 10).content().get(0).getConversationId())
                .isEqualTo(first.conversationId());
    }
}
