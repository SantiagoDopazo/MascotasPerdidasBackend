package mascotasperdidas.report;

import jakarta.persistence.*;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.user.User;

import java.time.Instant;

@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publication_id", nullable = false)
    private Publication publication;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String reason; // motivo

    @Column(columnDefinition = "text")
    private String details; // aclaracion opcional

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Report() {}

    public Report(Publication publication, User user, String reason, String details) {
        this.publication = publication;
        this.user = user;
        this.reason = reason;
        this.details = details;
    }

    public Long getId() { return id; }
    public Publication getPublication() { return publication; }
    public User getUser() { return user; }
    public String getReason() { return reason; }
    public String getDetails() { return details; }
    public ReportStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}