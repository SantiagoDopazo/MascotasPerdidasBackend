package mascotasperdidas.services;

import mascotasperdidas.api.dto.ReportRequest;
import mascotasperdidas.publication.Publication;
import mascotasperdidas.publication.PublicationRepository;
import mascotasperdidas.report.Report;
import mascotasperdidas.report.ReportRepository;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.springframework.stereotype.Service;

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

    public void createReport(Long publicationId, String userEmail, ReportRequest request) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Publicación no encontrada"));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        Report report = new Report(publication, user, request.reason(), request.details());
        reportRepository.save(report);
    }
}