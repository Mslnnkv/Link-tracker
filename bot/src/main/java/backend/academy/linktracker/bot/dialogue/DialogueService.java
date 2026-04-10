package backend.academy.linktracker.bot.dialogue;

import static backend.academy.linktracker.bot.dialogue.State.TRACK_WAITING_LINK;
import static backend.academy.linktracker.bot.dialogue.State.TRACK_WAITING_TAG;
import static backend.academy.linktracker.bot.dialogue.State.UNTRACK_WAITING_LINK;
import static backend.academy.linktracker.bot.dialogue.State.WAITING_COMMAND;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.Unknown;
import backend.academy.linktracker.bot.entity.DraftStore;
import backend.academy.linktracker.bot.entity.LinkDraft;
import backend.academy.linktracker.bot.exceptions.ChatAlreadyExistsClientException;
import backend.academy.linktracker.bot.exceptions.ClientException;
import backend.academy.linktracker.bot.exceptions.ServerException;
import backend.academy.linktracker.bot.sender.MessageSender;
import backend.academy.linktracker.bot.service.ScrapperErrorResolver;
import backend.academy.linktracker.bot.service.ScrapperLinkService;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DialogueService {

    private final ChatsState chatsState;
    private final MessageSender messageSender;
    private final ScrapperLinkService scrapperLinkService;
    private final DraftStore draftStore;
    private final ScrapperErrorResolver scrapperErrorResolver;

    private final Unknown unknown = new Unknown();

    public void processNotCommand(String message, Long chatId, State state) {
        switch (state) {
            case WAITING_COMMAND -> messageSender.sendAnswer(chatId, unknown.getMessage());

            case TRACK_WAITING_LINK -> {
                if (isLink(message)) {
                    if (scrapperLinkService.isTracked(chatId, message)) {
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
                    scrapperLinkService.addLink(
                            chatId, draftStore.getLinkDraft(chatId).getLink(), tags);
                    messageSender.sendAnswer(chatId, "Ссылка добавлена для отслеживания");
                } catch (ClientException e) {
                    messageSender.sendAnswer(chatId, scrapperErrorResolver.resolveAddLinkClientException(e));
                } catch (ServerException e) {
                    log.atError()
                            .setMessage("Ошибка при обращении к scrapper.")
                            .addKeyValue("event", "scrapper_server_error")
                            .addKeyValue("chat_id", chatId)
                            .addKeyValue("status", e.getStatus())
                            .addKeyValue("exception", e.getMessage())
                            .addKeyValue("error_message", e.getMessage())
                            .log();

                    messageSender.sendAnswer(chatId, scrapperErrorResolver.resolveServerException());
                }

                chatsState.setState(chatId, WAITING_COMMAND);
                draftStore.clear(chatId);
            }

            case UNTRACK_WAITING_LINK -> {
                if (isLink(message)) {
                    try {
                        scrapperLinkService.removeLink(chatId, message);
                        messageSender.sendAnswer(chatId, "Ссылка больше не отслеживается.");
                    } catch (ClientException e) {
                        messageSender.sendAnswer(chatId, scrapperErrorResolver.resolveRemoveLinkClientException(e));
                    } catch (ServerException e) {
                        log.atError().addKeyValue("exception", e.getMessage()).log();
                        messageSender.sendAnswer(chatId, scrapperErrorResolver.resolveServerException());
                    }
                } else {
                    messageSender.sendAnswer(
                            chatId,
                            "Ссылка не поддерживается. Введите корректную ссылку. Используйте /list для просмотра отслеживаемых ссылок.");
                }

                chatsState.setState(chatId, WAITING_COMMAND);
            }
        }
    }

    public void processBotCommand(Command command, Long chatId, State state, Optional<String> tag) {
        if (command.getCommand().equals("/cancel")) {
            chatsState.setState(chatId, WAITING_COMMAND);
            messageSender.sendAnswer(chatId, command.getMessage());
            draftStore.clear(chatId);
            return;
        }

        if (state == TRACK_WAITING_LINK || state == TRACK_WAITING_TAG || state == UNTRACK_WAITING_LINK) {
            chatsState.setState(chatId, WAITING_COMMAND);
            draftStore.clear(chatId);
        }

        switch (command.getCommand()) {
            case "/start" -> handleStart(chatId, state, command);
            case "/help" -> handleHelp(chatId, command);
            case "/track" -> handleTrack(chatId, command);
            case "/untrack" -> handleUntrack(chatId, command);
            case "/list" -> handleList(chatId, tag, command);
            default ->
                messageSender.sendAnswer(chatId, "Команда не поддерживается. Используйте /help для списка команд");
        }
    }

    public void processUnknownCommand(Long chatId) {
        messageSender.sendAnswer(chatId, unknown.getMessage());
    }

    private void handleStart(Long chatId, State state, Command command) {
        if (state == WAITING_COMMAND) {
            try {
                scrapperLinkService.registerChat(chatId);
                messageSender.sendAnswer(chatId, "Бот успешно запущен!");
            } catch (ChatAlreadyExistsClientException e) {
                messageSender.sendAnswer(chatId, "Бот уже запущен.");
            }
            return;
        }

        chatsState.setState(chatId, WAITING_COMMAND);
        scrapperLinkService.registerChat(chatId);
        messageSender.sendAnswer(chatId, command.getMessage());
    }

    private void handleHelp(Long chatId, Command command) {
        messageSender.sendAnswer(chatId, command.getMessage());
    }

    private void handleTrack(Long chatId, Command command) {
        chatsState.setState(chatId, TRACK_WAITING_LINK);
        messageSender.sendAnswer(chatId, command.getMessage());
    }

    private void handleUntrack(Long chatId, Command command) {
        chatsState.setState(chatId, UNTRACK_WAITING_LINK);
        messageSender.sendAnswer(chatId, command.getMessage());
    }

    private void handleList(Long chatId, Optional<String> tag, Command command) {
        List<String> links = scrapperLinkService.getLinksByTag(chatId, tag);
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

    private String getLinksString(List<String> links) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String link : links) {
            stringBuilder.append(link).append("\n");
        }

        return stringBuilder.toString();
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
}
