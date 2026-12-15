package mascotasperdidas.petidentification.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import mascotasperdidas.petidentification.PetIdentification;
import mascotasperdidas.petidentification.PetIdentity;
import mascotasperdidas.publication.Species;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.io.Resource;

@Service
public class PetIdentificationHTTP implements PetIdentification {

    private final RestTemplate restTemplate;
    private final String pythonApiUrl;

    public PetIdentificationHTTP(@Value("${python.api.base-url:}") String pythonApiUrl) {
        this.pythonApiUrl = pythonApiUrl.replaceFirst("/+$", "");
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(30000);
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    public CompletableFuture<List<PetIdentity>> identifyPetAsync(
        List<Resource> images,
        Species petType
    ) {
        return CompletableFuture.supplyAsync(
            () -> identifyPet(images, petType)
        );
    }


    @Override
    public List<PetIdentity> identifyPet(
        List<Resource> images,
        Species petType
    ) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        for (Resource image : images) {
            body.add("images", image);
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

