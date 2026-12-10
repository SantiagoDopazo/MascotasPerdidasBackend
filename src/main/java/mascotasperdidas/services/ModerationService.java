package mascotasperdidas.services;

import mascotasperdidas.api.dto.ReportResponse;
import mascotasperdidas.report.ReportCategory;
import mascotasperdidas.api.dto.ModerationPreview;
import mascotasperdidas.api.dto.PageResponse;
import mascotasperdidas.api.dto.ReportedPublication;
import org.springframework.data.domain.PageRequest;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.report.Report;
import mascotasperdidas.report.ReportRepository;
import mascotasperdidas.report.ReportStatus;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModerationService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PublicationRepository publicationRepository;

    public ModerationService(ReportRepository reportRepository, UserRepository userRepository, PublicationRepository publicationRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.publicationRepository = publicationRepository;
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getPendingReports() {
        return reportRepository.findByStatus(ReportStatus.PENDING).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportedPublication> pendingPublications(String term, ReportCategory category, boolean repeated, boolean byCount, int page) {
        if (page < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return PageResponse.from(reportRepository.pendingGroups(term.strip(), category == null ? "" : category.name(), repeated ? 2 : 1, byCount,
                PageRequest.of(page, 12)));
    }

    @Transactional(readOnly = true)
    public ModerationPreview preview(long publicationId) {
        var reports = reportRepository.findByPublicationIdAndStatusOrderByCreatedAtDescIdDesc(publicationId, ReportStatus.PENDING);
        if (reports.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        var publication = reports.get(0).getPublication();
        var zone = publication.getLocation().zone();
        var cover = publication.isPubliclyVisible() ? publicationRepository.findFeedPhotos(List.of(publicationId))
                .stream().findFirst().map(PublicationRepository.FeedPhoto::getUrl).orElse(null) : null;
        return new ModerationPreview(publication.getDescription(), zone.getName() + ", " + zone.getJurisdiction(),
                publication.getAuthor().getName(), publication.getType(), publication.getCharacteristics().species(),
                publication.isPubliclyVisible(), cover, reports.stream().map(this::toResponse).toList());
    }

    private ReportResponse toResponse(Report report) {
        return new ReportResponse(report.getId(), report.getPublication().getId(), report.getPublication().getTitle(),
                report.getCategory(), report.getReason(), report.getDetails(), report.getUser().getEmail(), report.getCreatedAt());
    }

    private Report pendingReport(Long id) {
        Report report = reportRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El reporte ya fue resuelto");
        }
        return report;
    }

    @Transactional
    public void dismissReport(Long reportId, String adminEmail) {
        Report report = pendingReport(reportId);
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin no encontrado"));

        report.resolve(ReportStatus.DISMISSED, admin);
    }

    @Transactional
    public void withdrawPublication(Long reportId, String adminEmail) {
        Report report = pendingReport(reportId);
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin no encontrado"));

        Publication publication = publicationRepository.findByIdForUpdate(report.getPublication().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        publication.withdrawFromPublicView();

        report.resolve(ReportStatus.REVIEWED, admin);
    }
}