package mascotasperdidas.services;

import mascotasperdidas.api.dto.ReportResponse;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.report.Report;
import mascotasperdidas.report.ReportRepository;
import mascotasperdidas.report.ReportStatus;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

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
                .map(r -> new ReportResponse(
                        r.getId(),
                        r.getPublication().getId(),
                        r.getPublication().getTitle(),
                        r.getReason(),
                        r.getDetails(),
                        r.getUser().getEmail(),
                        r.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void dismissReport(Long reportId, String adminEmail) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Reporte no encontrado"));
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin no encontrado"));

        report.resolve(ReportStatus.DISMISSED, admin);
        reportRepository.save(report);
    }

    @Transactional
    public void reviewedPublication(Long reportId, String adminEmail) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Reporte no encontrado"));
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin no encontrado"));

        Publication publication = report.getPublication();
        publication.close();
        publicationRepository.save(publication);

        report.resolve(ReportStatus.REVIEWED, admin);
        reportRepository.save(report);
    }
}