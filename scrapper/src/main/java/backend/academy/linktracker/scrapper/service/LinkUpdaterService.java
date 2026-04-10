package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.bot.BotClient;
import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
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
                Instant checkedAt = Instant.now();

                if (trackedLink.getLastUpdated() == null) {
                    trackedLinkRepository.updateTimestamps(trackedLink.getId(), checkedAt, actualLastUpdated);
                    continue;
                }

                if (actualLastUpdated.isAfter(trackedLink.getLastUpdated())) {
                    trackedLinkRepository.updateTimestamps(trackedLink.getId(), checkedAt, actualLastUpdated);

                    log.atInfo()
                            .setMessage("Link update detected.")
                            .addKeyValue("event", "link_update_detected")
                            .addKeyValue("link_id", trackedLink.getId())
                            .addKeyValue("url", trackedLink.getUrl())
                            .log();

                    botClient.sendUpdate(new LinkUpdate(
                            trackedLink.getId(), trackedLink.getUrl(), "Update detected", trackedLink.getTgChatIds()));
                    continue;
                }

                trackedLinkRepository.updateTimestamps(trackedLink.getId(), checkedAt, trackedLink.getLastUpdated());
            } catch (Exception e) {
                log.atError().addKeyValue("exception", e.getMessage()).log();
            }
        }
    }
}
