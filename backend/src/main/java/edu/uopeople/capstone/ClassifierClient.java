package edu.uopeople.capstone;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClassifierClient {
    private final RestClient client;
    private final String token;
    public ClassifierClient(RestClient classifierRestClient, @Value("${app.classifier.token}") String token) {
        this.client = classifierRestClient;
        this.token = token;
    }

    public Prediction predict(String text) {
        if (token.isBlank()) return null;
        try {
            Prediction response = client.post().uri("/predict")
                .header("X-Service-Token", token).body(new PredictionRequest(text))
                .retrieve().body(Prediction.class);
            if (response == null || response.category() == null || response.method() == null ||
                response.method().isBlank() || response.modelVersion() == null || response.modelVersion().isBlank()) return null;
            Category.valueOf(response.category());
            return response;
        } catch (RestClientException | IllegalArgumentException ex) {
            return null;
        }
    }

    record PredictionRequest(String text) {}
    public record Prediction(String category, String method, String modelVersion) {}
}
