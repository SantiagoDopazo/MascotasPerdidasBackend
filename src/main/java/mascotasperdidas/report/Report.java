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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ReportCategory category;

    @Column(nullable = false, length = 100)
    private String reason;

    @Column(columnDefinition = "text")
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    public Report() {}

    public Report(Publication publication, User user, ReportCategory category, String reason, String details) {
        this.publication = publication;
        this.user = user;
        this.category = category;
        this.reason = category == ReportCategory.OTHER ? reason.strip() : category.label();
        this.details = details;
    }

    public void resolve(ReportStatus newStatus, User admin) {
        this.status = newStatus;
        this.resolvedBy = admin;
        this.resolvedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Publication getPublication() { return publication; }
    public User getUser() { return user; }
    public ReportCategory getCategory() { return category; }
    public String getReason() { return reason; }
    public String getDetails() { return details; }
    public ReportStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public User getResolvedBy() { return resolvedBy; }
}