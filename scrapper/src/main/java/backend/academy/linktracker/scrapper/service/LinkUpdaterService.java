package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.bot.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.model.TrackedLink;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdaterService {

    private final TrackedLinkRepository trackedLinkRepository;
    private final LinkCheckerService linkCheckerService;
    private final BotClient botClient;

    public void checkUpdates() {
        List<TrackedLink> trackedLinks = trackedLinkRepository.findAll();

        for (TrackedLink trackedLink : trackedLinks) {
            try {
                Instant actualLastUpdated = linkCheckerService.getLastUpdated(trackedLink.getUrl());

                if (trackedLink.getLastUpdated() == null
                    || actualLastUpdated.isAfter(trackedLink.getLastUpdated())) {

                    trackedLink.setLastUpdated(actualLastUpdated);

                    botClient.sendUpdate(new LinkUpdate(
                        trackedLink.getId(),
                        trackedLink.getUrl(),
                        "Обнаружено обновление",
                        trackedLink.getTgChatIds()
                    ));

                    log.info("Detected update for url={}", trackedLink.getUrl());
                }
            } catch (Exception e) {
                log.warn("Failed to check updates for url={}", trackedLink.getUrl(), e);
            }
        }
    }
}
