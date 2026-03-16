package backend.academy.linktracker.scrapper.client.stackoverflow;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class StackOverflowClient {

    private final RestClient stackOverflowRestClient;
    private final ApplicationConfig applicationConfig;

    public Instant getLastUpdate(long questionId) {
        String key = applicationConfig.stackoverflow().key();

        StackOverflowResponse response = stackOverflowRestClient
                .get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/2.3/questions/{id}").queryParam("site", "stackoverflow");
                    builder.queryParam("key", key);
                    return builder.build(questionId);
                })
                .retrieve()
                .body(StackOverflowResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            throw new IllegalStateException("response is empty");
        }

        long lastActivityDate = response.items().getFirst().lastActivityDate();
        return Instant.ofEpochSecond(lastActivityDate);
    }
}
