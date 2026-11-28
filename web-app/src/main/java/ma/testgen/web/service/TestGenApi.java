package ma.testgen.web.service;

import ma.testgen.web.model.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Appelle les deux microservices : generator-service (8081) et history-service (8082). */
@Service
public class TestGenApi {

    private final RestClient generator;
    private final RestClient history;

    public TestGenApi(@Qualifier("generatorClient") RestClient generator,
                      @Qualifier("historyClient") RestClient history) {
        this.generator = generator;
        this.history = history;
    }

    public GenerateResponse generate(String sourceCode, String extraInstructions) {
        return generator.post().uri("/api/tests/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new GenerateRequest(sourceCode, extraInstructions))
                .retrieve().body(GenerateResponse.class);
    }

    public HistoryEntry save(HistoryCreate req) {
        return history.post().uri("/api/history")
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .retrieve().body(HistoryEntry.class);
    }

    public List<HistoryEntry> list() {
        return history.get().uri("/api/history")
                .retrieve().body(new ParameterizedTypeReference<List<HistoryEntry>>() {});
    }

    public HistoryEntry get(long id) {
        return history.get().uri("/api/history/{id}", id)
                .retrieve().body(HistoryEntry.class);
    }

    public void delete(long id) {
        history.delete().uri("/api/history/{id}", id).retrieve().toBodilessEntity();
    }
}
