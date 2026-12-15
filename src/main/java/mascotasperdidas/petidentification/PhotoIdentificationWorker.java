package mascotasperdidas.petidentification;

import java.time.Duration;
import java.time.Instant;
import mascotasperdidas.petidentification.PetIdentificationRepository.Photo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class PhotoIdentificationWorker {
    private static final Logger log = LoggerFactory.getLogger(PhotoIdentificationWorker.class);
    private final PetIdentification identification;
    private final PetIdentificationRepository photos;
    private final boolean enabled;
    private volatile Instant retryAt;

    public PhotoIdentificationWorker(PetIdentification identification, PetIdentificationRepository photos,
            @Value("${python.api.base-url:}") String baseUrl) {
        this.identification = identification;
        this.photos = photos;
        this.enabled = !baseUrl.isBlank();
    }

    // Sólo el servidor web procesa fotos, no los tests de contexto ni las seeds.
    @EventListener
    public void start(WebServerInitializedEvent event) {
        if (enabled) {
            event.getApplicationContext().getBean(TaskScheduler.class)
                    .scheduleWithFixedDelay(this::processNext, Duration.ofSeconds(1));
        }
    }

    public boolean available() {
        return enabled && retryAt == null;
    }

    private void processNext() {
        if (retryAt != null && Instant.now().isBefore(retryAt)) return;
        var batch = photos.claimPhotos();
        if (batch.isEmpty()) return;
        try {
            var images = batch.stream().map(PhotoIdentificationWorker::image).toList();
            // No mantener una transacción abierta durante la llamada HTTP.
            var identities = identification.identifyPet(images, batch.get(0).species());
            photos.saveResults(batch, identities);
            retryAt = null;
        } catch (RuntimeException failure) {
            retryAt = Instant.now().plusSeconds(15);
            log.warn("No se pudieron identificar las fotos del lote {}. Se reintentará ({})",
                    batch.get(0).id(), failure.getClass().getSimpleName());
        }
    }

    private static Resource image(Photo photo) {
        return new ByteArrayResource(photo.jpeg()) {
            @Override public String getFilename() { return photo.id() + ".jpg"; }
        };
    }
}

