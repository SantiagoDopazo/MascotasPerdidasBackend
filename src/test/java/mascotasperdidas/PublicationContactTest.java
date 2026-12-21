package mascotasperdidas;

import java.time.Instant;
import java.util.List;
import mascotasperdidas.publication.*;
import mascotasperdidas.security.JwtService;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Transactional
class PublicationContactTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ZoneRepository zones;
    @Autowired PublicationRepository publications;
    @Autowired JwtService jwt;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void enforcesContactVisibilityAtTheApi(boolean contactPublic) throws Exception {
        var author = users.save(new User("Autor contacto", "author@example.test", "test-hash"));
        var reader = users.save(User.confirmedUser("Lector contacto", "reader@example.test", "test-hash"));
        var zone = zones.save(new Zone("test-contact", "Zona de prueba", "CABA"));
        var pet = new PetCharacteristics(Species.DOG, PetSize.SMALL, "negro", "");
        String contact = "contact@example.test";
        var publication = publications.saveAndFlush(new Publication(author, PublicationType.LOST, "Milo",
                "Perro perdido", contact, "+54 9 11 1234 5678", "nuevo@example.test", contactPublic, pet, new Location(-34.6, -58.4, zone),
                Instant.now(), List.of()));
        long id = publication.getId();

        mvc.perform(get("/api/public/publications/{id}", id))
                .andExpect(status().isOk())
                .andExpect(contactPublic ? jsonPath("$.contactPhone").value("+54 9 11 1234 5678") : jsonPath("$.contactPhone").doesNotExist())
                .andExpect(contactPublic ? jsonPath("$.contactEmail").value("nuevo@example.test") : jsonPath("$.contactEmail").doesNotExist())
                .andExpect(contactPublic ? jsonPath("$.contact").value(contact) : jsonPath("$.contact").doesNotExist());
        mvc.perform(get("/api/user/publications/{id}", id))
                .andExpect(status().isUnauthorized());
        String bearer = "Bearer " + jwt.generateAccessToken(jwt.startSession(reader));
        mvc.perform(get("/api/user/publications/{id}", id).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactPhone").value("+54 9 11 1234 5678"))
                .andExpect(jsonPath("$.contactEmail").value("nuevo@example.test"))
                .andExpect(jsonPath("$.contact").value(contact));

        mvc.perform(post("/api/auth/logout").header("Authorization", bearer))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/user/publications/{id}", id).header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }
}

