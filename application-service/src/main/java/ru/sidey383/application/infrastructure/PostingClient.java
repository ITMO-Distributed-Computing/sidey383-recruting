package ru.sidey383.application.infrastructure;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;

@Component
public class PostingClient {
    private final RestClient client;
    public record VacancyInfo(Long id, Long employerId, String status) {}
    public record ResumeInfo(Long id, Long jobSeekerId, String downloadUrl) {}
    public PostingClient(@Value("${posting.base-url}") String base,
                         @Value("${platform.internal-token}") String token) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        client = RestClient.builder().baseUrl(base).defaultHeader("X-Internal-Token", token).requestFactory(factory).build();
    }
    public VacancyInfo vacancy(Long id) { return get("/internal/vacancies/" + id, VacancyInfo.class); }
    public ResumeInfo resume(Long id) { return get("/internal/resumes/" + id, ResumeInfo.class); }
    private <T> T get(String path, Class<T> type) {
        try { return client.get().uri(path).retrieve().body(type); }
        catch (HttpClientErrorException.NotFound ex) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Posting resource not found"); }
        catch (RestClientException ex) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Posting service is unavailable"); }
    }
}
