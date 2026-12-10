package mascotasperdidas.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role = UserRole.USER;

    @Column(nullable = false)
    private boolean confirmed;

    @Column(name = "confirmation_hash", length = 64)
    private String confirmationHash;

    @Column(name = "confirmation_expires_at")
    private Instant confirmationExpiresAt;

    public void issueConfirmation(String hash, Instant expiresAt) {
        this.confirmationHash = hash;
        this.confirmationExpiresAt = expiresAt;
    }

    public Instant getConfirmationExpiresAt() {
        return confirmationExpiresAt;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    @OneToMany(mappedBy = "recipient")
    private List<Notification> notifications = new ArrayList<>();

    void addNotification(Notification notification) {
        notifications.add(notification);
    }

    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    protected User() {
    }

    public User(String name, String email, String passwordHash) {
        this(name, email, passwordHash, UserRole.USER);
    }

    public User(String name, String email, String passwordHash, UserRole role) {
        this.name = name;
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
        this.role = role;
        this.confirmed = role == UserRole.ADMIN;
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }
}

