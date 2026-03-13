package backend.academy.linktracker.bot.handlers;

import static backend.academy.linktracker.bot.handlers.State.TRACK_WAITING_LINK;
import static backend.academy.linktracker.bot.handlers.State.TRACK_WAITING_TAG;
import static backend.academy.linktracker.bot.handlers.State.UNTRACK_WAITING_LINK;
import static backend.academy.linktracker.bot.handlers.State.WAITING_COMMAND;

import backend.academy.linktracker.bot.MessageSender;
import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.Unknown;
import backend.academy.linktracker.bot.draft.DraftStore;
import backend.academy.linktracker.bot.draft.LinkDraft;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.exceptions.ChatAlreadyExistsClientException;
import backend.academy.linktracker.bot.exceptions.ClientException;
import backend.academy.linktracker.bot.exceptions.ServerException;
import backend.academy.linktracker.bot.scrapperClient.LinkWithTags;
import backend.academy.linktracker.bot.scrapperClient.ScrapperClient;
import com.pengrad.telegrambot.model.Update;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DialogueService {

    private final ChatsState chatsState;
    private final List<Command> commandList;
    private final MessageSender messageSender;
    private final ScrapperClient scrapperClient;
    private final DraftStore draftStore;

    private final Unknown unknown = new Unknown();

    public void processUpdate(Update update) {
        Long chatId = update.message().chat().id();
        String message = update.message().text();
        State state = chatsState.getState(chatId);

        if (message.startsWith("/")) {
            Command command = foundCommand(message);
            if (command != null) {
                Optional<String> tag = foundTag(message);
                processBotCommand(command, chatId, state, tag);
            } else {
                messageSender.sendAnswer(chatId, unknown.getMessage());
            }
        } else {
            processNotCommand(message, chatId, state);
        }
    }

    private Optional<String> foundTag(String text) {
        String[] commandAndTag = text.split(" ");

        if (commandAndTag.length == 1) {

            return Optional.empty();
        }

        return Optional.of(commandAndTag[1]);
    }

    private void processNotCommand(String message, Long chatId, State state) {
        switch (state) {

            case WAITING_COMMAND -> messageSender.sendAnswer(chatId, unknown.getMessage());

            case TRACK_WAITING_LINK -> {
                if (isLink(message)) {
                    if (isTracked(chatId, message)) {
                        chatsState.setState(chatId, TRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, "Ссылка уже отслеживается. Введите новую ссылку.");
                    } else {
                        chatsState.setState(chatId, TRACK_WAITING_TAG);
                        messageSender.sendAnswer(chatId, "Ссылка получена. Введите теги.");

                        LinkDraft linkDraft = new LinkDraft();
                        linkDraft.setLink(message);
                        draftStore.putDraft(chatId, linkDraft);
                    }
                } else {
                    messageSender.sendAnswer(chatId, "Ссылка не поддерживается. Введите корректную ссылку.");
                }
            }

            case TRACK_WAITING_TAG -> {
                List<String> tags = getTags(message);
                LinkDraft linkDraft = draftStore.getLinkDraft(chatId);
                linkDraft.setTags(tags);

                draftStore.putDraft(chatId, linkDraft);

                try {
                    scrapperClient.addLink(
                            chatId,
                            new LinkWithTags(draftStore.getLinkDraft(chatId).getLink(), tags));
                    messageSender.sendAnswer(chatId, "Ссылка добавлена для отслеживания");
                } catch (ClientException e) {
                    handleAddLinkClientException(chatId, e);
                } catch (ServerException e) {
                    messageSender.sendAnswer(chatId, "Ошибка сервера. Попробуйте позже.");
                }

                chatsState.setState(chatId, WAITING_COMMAND);
                draftStore.clear(chatId);
            }

            case UNTRACK_WAITING_LINK -> {
                if (isLink(message)) {
                    try {
                        scrapperClient.removeLink(chatId, message);
                        messageSender.sendAnswer(chatId, "Ссылка больше не отслеживается.");
                    } catch (ClientException e) {
                        handleRemoveLinkClientException(chatId, e);
                    } catch (ServerException e) {
                        messageSender.sendAnswer(chatId, "Ошибка сервера. Попробуйте позже.");
                    }
                } else {
                    messageSender.sendAnswer(
                            chatId,
                            "Ссылка не поддерживается. Введите корректную ссылку. Используйте /list для просмотра отслеживаемых ссылок.");
                }
            }
        }
    }

    private void handleAddLinkClientException(Long chatId, ClientException e) {
        if (e.getStatus() == HttpStatus.CONFLICT) {
            messageSender.sendAnswer(chatId, "Ссылка уже отслеживается");
            return;
        }

        if (e.getStatus() == HttpStatus.NOT_FOUND) {
            messageSender.sendAnswer(chatId, "Чат не зарегистрирован. Используйте /start");
            return;
        }

        if (e.getDescription() != null) {
            messageSender.sendAnswer(chatId, e.getDescription());
            return;
        }

        messageSender.sendAnswer(chatId, "Ошибка при добавлении ссылки");
    }

    private void handleRemoveLinkClientException(Long chatId, ClientException e) {
        if (e.getStatus() == HttpStatus.NOT_FOUND) {
            if ("LinkNotFoundException".equals(e.getExceptionName())) {
                messageSender.sendAnswer(
                        chatId, "Ссылка не найдена. Воспользуйтесь /list, чтобы посмотреть ваши ссылки");
                return;
            }

            if ("ChatNotExistException".equals(e.getExceptionName())) {
                messageSender.sendAnswer(chatId, "Чат не зарегистрирован. Используйте /start");
                return;
            }
        }

        if (e.getDescription() != null) {
            messageSender.sendAnswer(chatId, e.getDescription());
            return;
        }

        messageSender.sendAnswer(chatId, "Ошибка при удалении ссылки");
    }

    private boolean isTracked(Long chatId, String message) {
        try {
            ListLinksResponse listLinksResponse = scrapperClient.getLinks(chatId);
            List<LinkResponse> listLinks = listLinksResponse.getLinks();
            List<String> links = new ArrayList<>();

            for (LinkResponse linkResponse : listLinks) {
                links.add(linkResponse.getUrl());
            }

            for (String link : links) {
                if (link.equals(message)) {
                    return true;
                }
            }

            return false;

        } catch (ClientException e) {
            if (e.getStatus() == HttpStatus.NOT_FOUND) {
                return false;
            }
            return false;
        } catch (ServerException e) {
            return false;
        }
    }

    private List<String> getTags(String message) {
        String[] tagsArray = message.split(",");

        return Arrays.stream(tagsArray)
                .map(String::toLowerCase)
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList();
    }

    private boolean isLink(String message) {
        message = message.trim();

        return message.startsWith("http://") || message.startsWith("https://");
    }

    private void processBotCommand(Command command, Long chatId, State state, Optional<String> tag) {
        if (command.getCommand().equals("/cancel")) {
            chatsState.setState(chatId, WAITING_COMMAND);
            messageSender.sendAnswer(chatId, command.getMessage());
            draftStore.clear(chatId);

            return;
        }

        switch (state) {
            case TRACK_WAITING_LINK, TRACK_WAITING_TAG, UNTRACK_WAITING_LINK -> {
                chatsState.setState(chatId, WAITING_COMMAND);
                draftStore.clear(chatId);

                switch (command.getCommand()) {
                    case "/start" -> {
                        chatsState.setState(chatId, WAITING_COMMAND);
                        scrapperClient.registerChat(chatId);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }
                    case "/help" -> {
                        chatsState.setState(chatId, WAITING_COMMAND);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }
                    case "/track" -> {
                        chatsState.setState(chatId, TRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }
                    case "/untrack" -> {
                        chatsState.setState(chatId, UNTRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }
                    case "/list" -> {
                        List<String> links = getLinksByTag(chatId, tag);
                        chatsState.setState(chatId, WAITING_COMMAND);

                        if (links.isEmpty()) {
                            if (tag.isPresent()) {
                                messageSender.sendAnswer(chatId, "По этому тегу ссылок нет");
                            } else {
                                messageSender.sendAnswer(chatId, "Список отслеживаемых ссылок пуст");
                            }
                        } else {
                            messageSender.sendAnswer(chatId, command.getMessage());
                            String linksString = getLinksString(links);
                            messageSender.sendAnswer(chatId, linksString);
                        }
                    }
                    default ->
                        messageSender.sendAnswer(
                                chatId, "Команда не поддерживается. Используйте /help для списка команд");
                }
            }

            case WAITING_COMMAND -> {
                switch (command.getCommand()) {
                    case "/start" -> {
                        try {
                            scrapperClient.registerChat(chatId);
                            messageSender.sendAnswer(chatId, "Бот успешно запущен!");
                        } catch (ChatAlreadyExistsClientException e) {
                            messageSender.sendAnswer(chatId, "Бот уже запущен.");
                        }
                    }
                    case "/help" -> {
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }

                    case "/track" -> {
                        chatsState.setState(chatId, TRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }

                    case "/untrack" -> {
                        chatsState.setState(chatId, UNTRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }

                    case "/list" -> {
                        List<String> links = getLinksByTag(chatId, tag);
                        chatsState.setState(chatId, WAITING_COMMAND);

                        if (links.isEmpty()) {
                            if (tag.isPresent()) {
                                messageSender.sendAnswer(chatId, "По этому тегу ссылок нет");
                            } else {
                                messageSender.sendAnswer(chatId, "Список отслеживаемых ссылок пуст");
                            }
                        } else {
                            messageSender.sendAnswer(chatId, command.getMessage());
                            String linksString = getLinksString(links);
                            messageSender.sendAnswer(chatId, linksString);
                        }
                    }

                    default ->
                        messageSender.sendAnswer(
                                chatId, "Команда не поддерживается. Используйте /help для списка команд");
                }
            }
        }
    }

    private String getLinksString(List<String> links) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String link : links) {
            stringBuilder.append(link).append("\n");
        }

        return stringBuilder.toString();
    }

    private List<String> getLinksByTag(Long chatId, Optional<String> userTag) {
        try {
            ListLinksResponse listLinksResponse = scrapperClient.getLinks(chatId);
            List<LinkResponse> list = listLinksResponse.getLinks();

            List<LinkWithTags> linksWithTags = list.stream()
                    .map(linkResponse -> new LinkWithTags(linkResponse.getUrl(), linkResponse.getTags()))
                    .toList();

            if (userTag.isEmpty()) {
                return linksWithTags.stream().map(LinkWithTags::getLink).toList();
            }

            String userTagString = userTag.get().trim().toLowerCase();

            return linksWithTags.stream()
                    .filter(linkWithTags -> linkWithTags.getTags().contains(userTagString))
                    .map(LinkWithTags::getLink)
                    .toList();

        } catch (ClientException e) {
            if (e.getStatus() == HttpStatus.NOT_FOUND) {
                return List.of();
            }
            return List.of();

        } catch (ServerException e) {

            return List.of();
        }
    }

    private Command foundCommand(String text) {
        String myCommand = text.split(" ")[0];
        for (Command command : commandList) {
            if (myCommand.equals(command.getCommand())) {
                return command;
            }
        }
        return null;
    }
}
