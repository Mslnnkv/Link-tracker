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
import backend.academy.linktracker.bot.scrapperClient.AddLinkResult;
import backend.academy.linktracker.bot.scrapperClient.HttpScrapperClient;
import backend.academy.linktracker.bot.scrapperClient.LinkWithTags;
import backend.academy.linktracker.bot.scrapperClient.RemoveLinkResult;
import backend.academy.linktracker.bot.scrapperClient.ScrapperClient;
import com.pengrad.telegrambot.model.Update;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import javax.annotation.Nullable;

@Component
@RequiredArgsConstructor
public class DialogueService {
    private final ChatsState chatsState;
    private final List<Command> commandList;
    private final MessageSender messageSender;
    private final ScrapperClient scrapperClient;
    private final DraftStore draftStore;
    Unknown unknown = new Unknown();

    public void processUpdate(Update update) {

        Long chatId = update.message().chat().id();
        String message = update.message().text();
        State state = chatsState.getState(chatId);

        if (message.startsWith("/")) {
            Command command = foundCommand(message);
            if (command != null) {
                Optional<String> tag = foundTag(message);
                processBotCommand(command, chatId, state, tag);
                //processBotCommand(command, chatId, state, message);
            } else {
                messageSender.sendAnswer(chatId, unknown.getMessage());
            }
        } else processNotCommand(message, chatId, state);
    }

    private Optional<String> foundTag(String text) {
        String[] commandAndTag = text.split(" ");
        if (commandAndTag.length == 1)
            return Optional.empty();
        else
            return Optional.of(commandAndTag[1]);
    }

    private void processNotCommand(String message, Long chatId, State state) {

        switch (state) {
            case WAITING_COMMAND -> {
                messageSender.sendAnswer(chatId, unknown.getMessage());
            }
            case TRACK_WAITING_LINK -> {
                if (isLink(message)) {
                    if (isTracked(chatId, message))
                    {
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
                    messageSender.sendAnswer(chatId, "Ссылка не поддерживается. Введите корректрную ссылку.");
                }
            }
            case TRACK_WAITING_TAG -> {
                List<String> tags = getTags(message);
                LinkDraft linkDraft = draftStore.getLinkDraft(chatId);
                linkDraft.setTags(tags);
                draftStore.putDraft(chatId, linkDraft);
                AddLinkResult addLinkResult = scrapperClient.addLink(chatId, draftStore.getLinkDraft(chatId).getLink(), tags);
                switch (addLinkResult)
                {
                    case ADDED -> {
                        messageSender.sendAnswer(chatId, "Ссылка добавлена для отслеживания");
                    }
                    default -> messageSender.sendAnswer(chatId, "Ошибка при добавлении ссылки");
                }
                chatsState.setState(chatId, WAITING_COMMAND);
                draftStore.clear(chatId);
            }
            case UNTRACK_WAITING_LINK -> {
                if (isLink(message)) {
                    RemoveLinkResult removeLinkResult =  scrapperClient.removeLink(chatId, message);
                    switch (removeLinkResult)
                    {
                        case REMOVED ->
                        {
                            messageSender.sendAnswer(chatId, "Ссылка больше не отслеживается.");
                        }
                        case LINK_NOT_FOUND ->
                        {
                            messageSender.sendAnswer(chatId, "Ссылка не найдена. Воспользуйтесь /list, чтобы посмотреть ваши ссылки");
                        }
                    }
                } else {
                    messageSender.sendAnswer(
                            chatId,
                            "Ссылка не поддерживается. Введите корректрную ссылку. Используйте /list для просмотра отслеживаемых ссылок.");
                }
            }
        }
    }

    private boolean isTracked(Long chatId, String message) {
        List<LinkWithTags> links = scrapperClient.getLinks(chatId);

        for (LinkWithTags linkWithTags : links)
        {
            if(linkWithTags.getLink().equals(message))
                return true;
        }
        return false;
    }

    private List<String> getTags(String message) {
        String[] tagsArray = message.split(",");
        return Arrays.stream(tagsArray)
                .map(String::toLowerCase)
                .map(String::trim)
                .filter(tag -> (!tag.isEmpty()))
                .toList();
    }

    private boolean isLink(String message) {
        message = message.trim();
        return message.startsWith("http://") || (message.startsWith("https://"));
    }

    // TODO в комманд отдельный класс с собиранием всех команд. Чтобы можно было в одном месте переименовывать поле
    // команд у команд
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
                    case ("/start"), ("/help") -> {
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
                        if (links.isEmpty())
                        {
                            if (tag.isPresent())
                                messageSender.sendAnswer(chatId, "По этому тегу ссылок нет");
                            else
                                messageSender.sendAnswer(chatId, "Список отслеживаемых ссылок пуст");
                        }
                        else {
                            messageSender.sendAnswer(chatId, command.getMessage());
                            String linksString = getLinksString(links);
                            messageSender.sendAnswer(chatId, linksString);
                        }
                    }
                }
            }
            case WAITING_COMMAND -> {
                switch (command.getCommand()) {
                    case ("/start"), ("/help") -> messageSender.sendAnswer(chatId, command.getMessage());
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
                        if (links.isEmpty())
                        {
                            if (tag.isPresent())
                                messageSender.sendAnswer(chatId, "По этому тегу ссылок нет");
                            else
                                messageSender.sendAnswer(chatId, "Список отслеживаемых ссылок пуст");
                        }
                        else {
                            messageSender.sendAnswer(chatId, command.getMessage());
                            String linksString = getLinksString(links);
                            messageSender.sendAnswer(chatId, linksString);
                        }
                    }
                    default -> {
                        messageSender.sendAnswer(
                                chatId, "Команда не поддерживается. Используйте /help для списка команд");
                    }
                }
            }
        }
    }

    private String getLinksString(List<String> links) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String link: links)
        {
            stringBuilder.append(link);
            stringBuilder.append("\n");
        }
        return stringBuilder.toString();
    }

    private List<String> getLinksByTag(Long chatId, Optional<String> userTag) {
        List<LinkWithTags> linksWithTags = scrapperClient.getLinks(chatId);

        if (userTag.isEmpty())
        {
            return linksWithTags.stream()
                .map(LinkWithTags::getLink)
                .toList();
        }
        else
        {
            String userTagString = userTag.get();
            return linksWithTags.stream()
                .filter(linkWithTags -> (linkWithTags.getTags().contains(userTagString.trim().toLowerCase())))
                .map(LinkWithTags::getLink)
                .toList();
        }

    }

    private Command foundCommand(String text) {
        String myCommand = text.split(" ")[0]; // для list
        for (Command command : commandList) {
            if (myCommand.equals(command.getCommand())) return command;
        }
        return null;
    }
}
