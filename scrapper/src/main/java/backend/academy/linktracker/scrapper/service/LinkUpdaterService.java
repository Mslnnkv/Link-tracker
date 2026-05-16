package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import backend.academy.linktracker.scrapper.service.notification.UpdateNotificationSender;
import backend.academy.linktracker.scrapper.service.update.LinkChange;
import backend.academy.linktracker.scrapper.service.update.LinkCheckResult;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdaterService {

    private final TrackedLinkRepository trackedLinkRepository;
    private final LinkCheckerService linkCheckerService;
    private final UpdateNotificationSender notificationSender;
    private final ApplicationConfig applicationConfig;
    private final ExecutorService scrapperExecutor;

    public void checkUpdates() {
        Instant checkedBefore =
                Instant.now().minus(applicationConfig.scheduler().checkDelay());
        int batchSize = applicationConfig.scheduler().batchSize();

        while (true) {
            List<TrackedLink> batch = trackedLinkRepository.findBatchForUpdate(checkedBefore, batchSize);
            if (batch.isEmpty()) {
                return;
            }

            List<CompletableFuture<Void>> futures = batch.stream()
                    .map(link -> CompletableFuture.runAsync(() -> processLink(link), scrapperExecutor))
                    .toList();

            futures.forEach(CompletableFuture::join);
        }
    }

    private void processLink(TrackedLink trackedLink) {
        Instant checkedAt = Instant.now();

        try {
            if (trackedLink.getLastUpdated() == null) {
                Instant actualLastUpdated = linkCheckerService.getLastUpdated(trackedLink.getUrl());
                trackedLinkRepository.updateTimestamps(trackedLink.getId(), checkedAt, actualLastUpdated);
                return;
            }

            LinkCheckResult result =
                    linkCheckerService.checkUpdates(trackedLink.getUrl(), trackedLink.getLastUpdated());
            Instant newLastUpdated = result.actualLastUpdated().isAfter(trackedLink.getLastUpdated())
                    ? result.actualLastUpdated()
                    : trackedLink.getLastUpdated();

            trackedLinkRepository.updateTimestamps(trackedLink.getId(), checkedAt, newLastUpdated);

            for (LinkChange change : result.changes()) {
                notificationSender.sendUpdate(new LinkUpdate(
                        trackedLink.getId(),
                        trackedLink.getUrl(),
                        formatMessage(trackedLink.getUrl(), change),
                        trackedLink.getTgChatIds()));
            }
        } catch (Exception e) {
            trackedLinkRepository.updateTimestamps(trackedLink.getId(), checkedAt, trackedLink.getLastUpdated());

            notificationSender.sendUpdate(new LinkUpdate(
                    trackedLink.getId(),
                    trackedLink.getUrl(),
                    "Не удалось проверить ссылку: " + trackedLink.getUrl() + "\nПричина: " + e.getMessage(),
                    trackedLink.getTgChatIds()));

            log.atError()
                    .setMessage("Link processing failed.")
                    .addKeyValue("link_id", trackedLink.getId())
                    .addKeyValue("url", trackedLink.getUrl())
                    .addKeyValue("exception", e.getMessage())
                    .log();
        }
    }

    private String formatMessage(String url, LinkChange change) {
        return ("Обновление по ссылке: %s%n"
                        + "Тип: %s%n"
                        + "Тема: %s%n"
                        + "Пользователь: %s%n"
                        + "Создано: %s%n"
                        + "%n"
                        + "Превью:%n"
                        + "%s%n")
                .formatted(
                        url, change.source(), change.title(), change.username(), change.createdAt(), change.preview());
    }
}
