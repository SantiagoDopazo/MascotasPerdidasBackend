package mascotasperdidas.controllers;

import java.util.UUID;
import mascotasperdidas.services.PublicationImages;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicPhotosController {
    private final PublicationImages images;

    public PublicPhotosController(PublicationImages images) {
        this.images = images;
    }

    @GetMapping(value = "/api/public/photos/{id}", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] photo(@PathVariable UUID id) {
        return images.activePhoto(id);
    }
}

