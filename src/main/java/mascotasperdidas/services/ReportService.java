package mascotasperdidas.services;

import mascotasperdidas.api.dto.ReportRequest;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.report.Report;
import mascotasperdidas.report.ReportRepository;
import mascotasperdidas.report.ReportStatus;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final PublicationRepository publicationRepository;
    private final UserRepository userRepository;

    public ReportService(ReportRepository reportRepository,
                         PublicationRepository publicationRepository,
                         UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.publicationRepository = publicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void createReport(Long publicationId, String userEmail, ReportRequest request) {
        Publication publication = publicationRepository.findByIdForUpdate(publicationId)
                .filter(Publication::isPubliclyVisible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        // The publication lock serializes this check with other submissions for the same notice.
        if (reportRepository.existsByPublicationIdAndUserIdAndStatus(publicationId, user.getId(), ReportStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tenés un reporte pendiente para esta publicación.");
        }
        Report report = new Report(publication, user, request.category(), request.reason(), request.details());
        reportRepository.save(report);
    }
}