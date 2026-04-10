package backend.academy.linktracker.scrapper.client.bot;

import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class BotClient {

    private final RestClient botRestClient;

    public void sendUpdate(LinkUpdate linkUpdate) {
        try {
            botRestClient.post().uri("/updates").body(linkUpdate).retrieve().toBodilessEntity();
        } catch (RestClientResponseException e) {
            log.atError().addKeyValue("exception", e.getResponseBodyAsString()).log();
            throw e;
        }
    }
}
