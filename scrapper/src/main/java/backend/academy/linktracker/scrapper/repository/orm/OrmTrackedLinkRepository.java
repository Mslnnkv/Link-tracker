package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import backend.academy.linktracker.scrapper.repository.orm.entity.ChatLinkEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.repository.orm.jpa.ChatLinkJpaRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.LinkJpaRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "ORM")
public class OrmTrackedLinkRepository implements TrackedLinkRepository {

    private final ChatLinkJpaRepository chatLinkJpaRepository;
    private final LinkJpaRepository linkJpaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TrackedLink> findAll() {
        Map<Long, TrackedLink> trackedLinks = new LinkedHashMap<>();

        for (ChatLinkEntity chatLink : chatLinkJpaRepository.findAll()) {
            LinkEntity link = chatLink.getLink();

            TrackedLink trackedLink = trackedLinks.get(link.getId());
            if (trackedLink == null) {
                trackedLink = new TrackedLink();
                trackedLink.setId(link.getId());
                trackedLink.setUrl(link.getUrl());
                trackedLink.setLastUpdated(link.getLastUpdatedAt());
                trackedLinks.put(link.getId(), trackedLink);
            }

            trackedLink.getTgChatIds().add(chatLink.getChat().getChatId());
        }

        return new ArrayList<>(trackedLinks.values());
    }

    @Override
    @Transactional
    public void updateTimestamps(long linkId, Instant checkedAt, Instant lastUpdatedAt) {
        linkJpaRepository.findById(linkId).ifPresent(link -> {
            link.setCheckedAt(checkedAt);
            link.setLastUpdatedAt(lastUpdatedAt);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackedLink> findBatchForUpdate(Instant checkedBefore, int limit) {
        List<LinkEntity> links = linkJpaRepository.findBatchForUpdate(checkedBefore, limit);
        List<Long> linkIds = links.stream().map(LinkEntity::getId).toList();

        Map<Long, TrackedLink> trackedLinks = new LinkedHashMap<>();
        for (LinkEntity link : links) {
            TrackedLink trackedLink = new TrackedLink();
            trackedLink.setId(link.getId());
            trackedLink.setUrl(link.getUrl());
            trackedLink.setLastUpdated(link.getLastUpdatedAt());
            trackedLinks.put(link.getId(), trackedLink);
        }

        for (ChatLinkEntity chatLink : chatLinkJpaRepository.findAllByLinkIdIn(linkIds)) {
            trackedLinks
                    .get(chatLink.getLink().getId())
                    .getTgChatIds()
                    .add(chatLink.getChat().getChatId());
        }

        return new ArrayList<>(trackedLinks.values());
    }
}
