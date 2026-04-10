package backend.academy.linktracker.scrapper.service.orm;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotExistException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.ChatLinkEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.ChatLinkTagEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.repository.orm.jpa.ChatJpaRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.ChatLinkJpaRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.LinkJpaRepository;
import backend.academy.linktracker.scrapper.service.LinkResolver;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "ORM")
public class OrmLinkService implements LinkService {

    private final ChatJpaRepository chatJpaRepository;
    private final LinkJpaRepository linkJpaRepository;
    private final ChatLinkJpaRepository chatLinkJpaRepository;
    private final LinkResolver linkResolver;

    @Override
    @Transactional
    public void addChat(long id) {
        if (chatJpaRepository.existsByChatId(id)) {
            throw new ChatAlreadyExistException();
        }

        chatJpaRepository.save(new ChatEntity(id));
        log.atInfo()
                .setMessage("Chat saved.")
                .addKeyValue("event", "chat_saved")
                .addKeyValue("chat_id", id)
                .log();
    }

    @Override
    @Transactional
    public void removeChat(long id) {
        ChatEntity chat = chatJpaRepository.findByChatId(id).orElseThrow(ChatNotExistException::new);

        chatJpaRepository.delete(chat);
        chatJpaRepository.flush();
        linkJpaRepository.deleteOrphanLinks();
        log.atInfo()
                .setMessage("Chat removed.")
                .addKeyValue("event", "chat_removed")
                .addKeyValue("chat_id", id)
                .log();
    }

    @Override
    @Transactional(readOnly = true)
    public ListLinksResponse getLinks(long chatId) {
        if (!chatJpaRepository.existsByChatId(chatId)) {
            throw new ChatNotExistException();
        }

        List<LinkResponse> links = chatLinkJpaRepository.findAllByChatChatId(chatId).stream()
                .map(chatLink -> new LinkResponse(
                        chatLink.getLink().getId(), chatLink.getLink().getUrl(), extractTags(chatLink)))
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    @Override
    @Transactional
    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        ChatEntity chat = chatJpaRepository.findByChatId(chatId).orElseThrow(ChatNotExistException::new);

        if (chatLinkJpaRepository.existsByChatChatIdAndLinkUrl(chatId, request.link())) {
            throw new LinkAlreadyTrackedException();
        }

        LinkEntity link = linkJpaRepository
                .findByUrl(request.link())
                .orElseGet(() -> linkJpaRepository.save(new LinkEntity(
                        linkResolver.resolveLinkType(request.link()),
                        request.link(),
                        Instant.now(),
                        null,
                        linkResolver.activeStatus())));

        ChatLinkEntity chatLink = new ChatLinkEntity();
        chatLink.setChat(chat);
        chatLink.setLink(link);
        chatLink = chatLinkJpaRepository.save(chatLink);

        List<String> tags = normalizeTags(request.tags());
        for (String tag : tags) {
            chatLink.getTags().add(new ChatLinkTagEntity(chatLink, tag));
        }
        chatLinkJpaRepository.save(chatLink);

        log.atInfo()
                .setMessage("Link saved.")
                .addKeyValue("event", "link_saved")
                .addKeyValue("chat_id", chatId)
                .addKeyValue("link_id", link.getId())
                .addKeyValue("url", link.getUrl())
                .log();
        return new LinkResponse(link.getId(), link.getUrl(), tags);
    }

    @Override
    @Transactional
    public LinkResponse removeLink(long chatId, String link) {
        if (!chatJpaRepository.existsByChatId(chatId)) {
            throw new ChatNotExistException();
        }

        ChatLinkEntity chatLink =
                chatLinkJpaRepository.findByChatChatIdAndLinkUrl(chatId, link).orElseThrow(LinkNotFoundException::new);

        LinkResponse response =
                new LinkResponse(chatLink.getLink().getId(), chatLink.getLink().getUrl(), extractTags(chatLink));

        chatLinkJpaRepository.delete(chatLink);
        chatLinkJpaRepository.flush();
        linkJpaRepository.deleteOrphanLinks();

        log.atInfo()
                .setMessage("Link removed.")
                .addKeyValue("event", "link_removed")
                .addKeyValue("chat_id", chatId)
                .addKeyValue("link_id", response.id())
                .addKeyValue("url", response.url())
                .log();
        return response;
    }

    private List<String> extractTags(ChatLinkEntity chatLink) {
        return chatLink.getTags().stream()
                .map(ChatLinkTagEntity::getTag)
                .sorted()
                .toList();
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return new ArrayList<>(new LinkedHashSet<>(tags));
    }
}
