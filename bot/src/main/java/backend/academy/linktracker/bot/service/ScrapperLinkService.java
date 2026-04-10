package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.dto.response.LinkResponse;
import backend.academy.linktracker.bot.dto.response.ListLinksResponse;
import backend.academy.linktracker.bot.exceptions.ClientException;
import backend.academy.linktracker.bot.exceptions.ServerException;
import backend.academy.linktracker.bot.scrapperClient.LinkWithTags;
import backend.academy.linktracker.bot.scrapperClient.ScrapperClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScrapperLinkService {

    private final ScrapperClient scrapperClient;

    public void registerChat(Long chatId) {
        scrapperClient.registerChat(chatId);
        log.atInfo()
                .setMessage("Chat registered.")
                .addKeyValue("event", "chat_registered")
                .addKeyValue("chat_id", chatId)
                .log();
    }

    public void addLink(Long chatId, String link, List<String> tags) {
        scrapperClient.addLink(chatId, new LinkWithTags(link, tags));
        log.atInfo()
                .setMessage("Link tracking started.")
                .addKeyValue("event", "link_tracking_started")
                .addKeyValue("chat_id", chatId)
                .addKeyValue("link", link)
                .log();
    }

    public void removeLink(Long chatId, String link) {
        scrapperClient.removeLink(chatId, link);
        log.atInfo()
                .setMessage("Link tracking stopped.")
                .addKeyValue("event", "link_tracking_stopped")
                .addKeyValue("chat_id", chatId)
                .addKeyValue("link", link)
                .log();
    }

    public boolean isTracked(Long chatId, String message) {
        try {
            ListLinksResponse listLinksResponse = scrapperClient.getLinks(chatId);
            List<LinkResponse> listLinks = listLinksResponse.links();
            List<String> links = new ArrayList<>();

            for (LinkResponse linkResponse : listLinks) {
                links.add(linkResponse.url());
            }

            for (String link : links) {
                if (link.equals(message)) {
                    return true;
                }
            }

            return false;

        } catch (ClientException e) {
            return false;
        } catch (ServerException e) {
            log.atError().addKeyValue("exception", e.getMessage()).log();
            return false;
        }
    }

    public List<String> getLinksByTag(Long chatId, Optional<String> userTag) {
        try {
            ListLinksResponse listLinksResponse = scrapperClient.getLinks(chatId);
            List<LinkResponse> list = listLinksResponse.links();

            List<LinkWithTags> linksWithTags = list.stream()
                    .map(linkResponse -> new LinkWithTags(linkResponse.url(), linkResponse.tags()))
                    .toList();

            if (userTag.isEmpty()) {
                return linksWithTags.stream().map(LinkWithTags::getLink).toList();
            }

            String userTagString = userTag.orElseThrow(() -> new IllegalArgumentException("Tag is missing"))
                    .trim()
                    .toLowerCase();

            return linksWithTags.stream()
                    .filter(linkWithTags -> linkWithTags.getTags().contains(userTagString))
                    .map(LinkWithTags::getLink)
                    .toList();

        } catch (ClientException e) {
            return List.of();
        } catch (ServerException e) {
            log.atError().addKeyValue("exception", e.getMessage()).log();
            return List.of();
        }
    }
}
