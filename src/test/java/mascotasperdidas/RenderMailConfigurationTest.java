package mascotasperdidas;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

class RenderMailConfigurationTest {
    @Test
    void renderNeedsOnlyTheMailPassword() {
        var environment = new StandardEnvironment();
        environment.getPropertySources().replace("systemEnvironment", new SystemEnvironmentPropertySource(
                "systemEnvironment", Map.of("SPRING_PROFILES_INCLUDE", "render", "SPRING_MAIL_PASSWORD", "test-only")));
        ConfigDataEnvironmentPostProcessor.applyTo(environment);
        var mail = Binder.get(environment).bind("spring.mail", MailProperties.class).get();
        assertThat(mail.getHost()).isEqualTo("smtp.gmail.com");
        assertThat(mail.getPort()).isEqualTo(587);
        assertThat(mail.getPassword()).isEqualTo("test-only");
        assertThat(mail.getProperties()).containsEntry("mail.smtp.auth", "true")
                .containsEntry("mail.smtp.starttls.enable", "true").containsEntry("mail.smtp.starttls.required", "true");
        assertThat(mail.getUsername()).isEqualTo("mascotasperdidas.utn@gmail.com");
        assertThat(environment.getProperty("app.confirmation.from")).isEqualTo(mail.getUsername());
        assertThat(environment.getProperty("app.confirmation.page"))
                .isEqualTo("https://mascotasperdidasfrontend.onrender.com/confirmar.html");
    }
}
