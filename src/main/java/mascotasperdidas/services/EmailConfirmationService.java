package mascotasperdidas.services;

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
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailConfirmationService {
    private static final Duration VALIDITY = Duration.ofHours(24);
    private static final Duration RESEND_INTERVAL = Duration.ofMinutes(1);
    private final UserRepository users;
    private final JavaMailSender mail;
    private final String from;
    private final String page;

    public EmailConfirmationService(UserRepository users, JavaMailSender mail,
                                    @Value("${app.confirmation.from}") String from,
                                    @Value("${app.confirmation.page}") String page) {
        this.users = users;
        this.mail = mail;
        this.from = from;
        this.page = page;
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
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(user.getEmail());
        message.setSubject("Confirmá tu correo en Mascotas Perdidas");
        message.setText("Para activar tu cuenta, abrí este enlace y confirmá tu correo:\n\n"
                + page + "#token=" + token
                + "\n\nEl enlace vence en 24 horas. Si no creaste esta cuenta, ignorá este mensaje.");
        try {
            mail.send(message);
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

