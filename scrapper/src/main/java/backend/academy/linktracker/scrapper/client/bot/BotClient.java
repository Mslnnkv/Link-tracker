package backend.academy.linktracker.scrapper.client.bot;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class BotClient {

    private final RestClient botRestClient;

    public void sendUpdate(LinkUpdate linkUpdate) {
        botRestClient.post()
            .uri("/updates")
            .body(linkUpdate)
            .retrieve()
            .toBodilessEntity();
    }
}
