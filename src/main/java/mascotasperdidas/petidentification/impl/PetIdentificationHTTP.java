package mascotasperdidas.petidentification.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import mascotasperdidas.petidentification.PetIdentification;
import mascotasperdidas.petidentification.PetIdentity;
import mascotasperdidas.publication.Species;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PetIdentificationHTTP implements PetIdentification {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${python.api.base-url}")
    private String pythonApiUrl;

    @Override
    public CompletableFuture<List<PetIdentity>> identifyPetAsync(
        List<MultipartFile> images,
        Species petType
    ) {
        return CompletableFuture.supplyAsync(
            () -> identifyPet(images, petType)
        );
    }


    @Override
    public List<PetIdentity> identifyPet(
        List<MultipartFile> images,
        Species petType
    ) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        for (MultipartFile image : images) {
            body.add("images", image.getResource());
        }

        body.add("pet_type", petType.name());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request =
            new HttpEntity<>(body, headers);

        return restTemplate.exchange(
            pythonApiUrl + "/api/pets/embedding",
            HttpMethod.POST,
            request,
            new ParameterizedTypeReference<List<PetIdentity>>() {}
        ).getBody();
    }
}
