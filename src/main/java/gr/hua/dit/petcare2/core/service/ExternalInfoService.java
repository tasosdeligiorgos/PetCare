package gr.hua.dit.petcare2.core.service;

import gr.hua.dit.petcare2.web.external.dto.CatFactResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExternalInfoService {

    private final RestTemplate restTemplate = new RestTemplate();

    public String getRandomCatFact() {
        try {
            CatFactResponse resp = restTemplate.getForObject(
                    "https://catfact.ninja/fact",
                    CatFactResponse.class
            );
            return (resp != null && resp.getFact() != null) ? resp.getFact()
                    : "No fact available right now.";
        } catch (Exception ex) {
            return "External service unavailable. Please try again later.";
        }
    }
}

