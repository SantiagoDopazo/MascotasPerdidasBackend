package mascotasperdidas.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailConfirmationService {
    private static final Duration VALIDITY = Duration.ofHours(24);
    private static final Duration RESEND_INTERVAL = Duration.ofMinutes(1);
    private final UserRepository users;
    private final JavaMailSender mail;
    private final String from;
    private final String page;
    private final String template;
    private final ClassPathResource illustration = new ClassPathResource("mail/confirmation-paw.png");

    public EmailConfirmationService(UserRepository users, JavaMailSender mail,
                                    @Value("${app.confirmation.from}") String from,
                                    @Value("${app.confirmation.page}") String page) throws IOException {
        this.users = users;
        this.mail = mail;
        this.from = from;
        this.page = page;
        this.template = new ClassPathResource("mail/confirmation.html").getContentAsString(StandardCharsets.UTF_8);
    }

    @Transactional
    public void resend(String email) {
        User user = users.lockByEmail(email).orElseThrow();
        if (!user.isConfirmed()) send(user);
    }

    void send(User user) {
        Instant now = Instant.now();
        Instant previousExpiry = user.getConfirmationExpiresAt();
        if (previousExpiry != null && previousExpiry.minus(VALIDITY).plus(RESEND_INTERVAL).isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Esperá un minuto antes de reenviar el correo.");
        }

        String token = UUID.randomUUID().toString();
        user.issueConfirmation(hash(token), now.plus(VALIDITY));
        String link = page + "#token=" + token;
        String plainText = "Para activar tu cuenta, abrí este enlace y confirmá tu correo:\n\n" + link
                + "\n\nEl enlace vence en 24 horas. Si no creaste esta cuenta, podés ignorar este correo.";
        try {
            mail.send(mime -> {
                var message = new MimeMessageHelper(mime, MimeMessageHelper.MULTIPART_MODE_RELATED, "UTF-8");
                message.setFrom(from);
                message.setTo(user.getEmail());
                message.setSubject("Confirmá tu correo en Mascotas Perdidas");
                message.setText(plainText, template.replace("{{confirmationUrl}}", HtmlUtils.htmlEscape(link)));
                message.addInline("confirmation-paw", illustration, "image/png");
            });
        } catch (MailException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo enviar el correo de confirmación. Volvé a intentar.", e);
        }
    }

    @Transactional
    public void confirm(String token) {
        if (users.confirm(hash(token), Instant.now()) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El enlace es inválido, ya se usó o venció.");
        }
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

