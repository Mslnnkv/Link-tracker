package backend.academy.linktracker.bot.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.MessageSender;
import backend.academy.linktracker.bot.command.CancelCommand;
import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.HelpCommand;
import backend.academy.linktracker.bot.command.ListCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import backend.academy.linktracker.bot.command.TrackCommand;
import backend.academy.linktracker.bot.command.UntrackCommand;
import backend.academy.linktracker.bot.draft.DraftStore;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.exceptions.ChatAlreadyExistsClientException;
import backend.academy.linktracker.bot.scrapperClient.ScrapperClient;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DialogueServiceTest {

    private ChatsState chatsState;
    private DraftStore draftStore;
    private MessageSender messageSender;
    private ScrapperClient scrapperClient;
    private DialogueService dialogueService;

    @BeforeEach
    void setUp() {
        chatsState = new ChatsState();
        draftStore = new DraftStore();
        messageSender = mock(MessageSender.class);
        scrapperClient = mock(ScrapperClient.class);

        List<Command> commands = List.of(
                new StartCommand(),
                new HelpCommand(),
                new TrackCommand(),
                new UntrackCommand(),
                new ListCommand(),
                new CancelCommand());

        dialogueService = new DialogueService(chatsState, commands, messageSender, scrapperClient, draftStore);
    }

    @Test
    void registerChat() {
        Update update = mockUpdate(1L, "/start");

        dialogueService.processUpdate(update);

        verify(scrapperClient).registerChat(1L);
        verify(messageSender).sendAnswer(1L, "Бот успешно запущен!");
    }

    @Test
    void sendMessageWhenChatAlreadyExists() {
        doThrow(new ChatAlreadyExistsClientException()).when(scrapperClient).registerChat(1L);
        Update update = mockUpdate(1L, "/start");

        dialogueService.processUpdate(update);

        verify(messageSender).sendAnswer(1L, "Бот уже запущен.");
    }

    @Test
    void getLinkAfterTrackCommand() {
        Update update = mockUpdate(1L, "/track");

        dialogueService.processUpdate(update);

        assertEquals(State.TRACK_WAITING_LINK, chatsState.getState(1L));
        verify(messageSender).sendAnswer(1L, "Отправьте ссылку для отслеживания");
    }

    @Test
    void rejectInvalidLink() {
        chatsState.setState(1L, State.TRACK_WAITING_LINK);
        Update update = mockUpdate(1L, "tbank://github.com/user/repo");

        dialogueService.processUpdate(update);

        verify(messageSender).sendAnswer(1L, "Ссылка не поддерживается. Введите корректную ссылку.");
        assertEquals(State.TRACK_WAITING_LINK, chatsState.getState(1L));
    }

    @Test
    void askForTagsAfterValidLink() {
        ListLinksResponse response = new ListLinksResponse();
        response.setLinks(List.of());
        response.setSize(0);

        when(scrapperClient.getLinks(1L)).thenReturn(response);

        chatsState.setState(1L, State.TRACK_WAITING_LINK);
        Update update = mockUpdate(1L, "https://github.com/user/repo");

        dialogueService.processUpdate(update);

        assertEquals(State.TRACK_WAITING_TAG, chatsState.getState(1L));
        assertEquals("https://github.com/user/repo", draftStore.getLinkDraft(1L).getLink());
        verify(messageSender).sendAnswer(1L, "Ссылка получена. Введите теги.");
    }

    @Test
    void alreadyTrackedLink() {
        LinkResponse linkResponse = new LinkResponse();
        linkResponse.setUrl("https://github.com/user/repo");
        linkResponse.setTags(List.of("work"));

        ListLinksResponse response = new ListLinksResponse();
        response.setLinks(List.of(linkResponse));
        response.setSize(1);

        when(scrapperClient.getLinks(1L)).thenReturn(response);

        chatsState.setState(1L, State.TRACK_WAITING_LINK);
        Update update = mockUpdate(1L, "https://github.com/user/repo");

        dialogueService.processUpdate(update);

        verify(messageSender).sendAnswer(1L, "Ссылка уже отслеживается. Введите новую ссылку.");
        assertEquals(State.TRACK_WAITING_LINK, chatsState.getState(1L));
    }

    @Test
    void untrackCommand() {
        Update update = mockUpdate(1L, "/untrack");

        dialogueService.processUpdate(update);

        assertEquals(State.UNTRACK_WAITING_LINK, chatsState.getState(1L));
        verify(messageSender).sendAnswer(1L, "Отправьте ссылку для прекращения отслеживания");
    }

    @Test
    void removeTrackedLink() {
        chatsState.setState(1L, State.UNTRACK_WAITING_LINK);
        Update update = mockUpdate(1L, "https://github.com/user/repo");

        dialogueService.processUpdate(update);

        verify(scrapperClient).removeLink(1L, "https://github.com/user/repo");
        verify(messageSender).sendAnswer(1L, "Ссылка больше не отслеживается.");
    }

    @Test
    void returnEmptyListMessage() {
        ListLinksResponse response = new ListLinksResponse();
        response.setLinks(List.of());
        response.setSize(0);

        when(scrapperClient.getLinks(1L)).thenReturn(response);

        Update update = mockUpdate(1L, "/list");

        dialogueService.processUpdate(update);

        verify(messageSender).sendAnswer(1L, "Список отслеживаемых ссылок пуст");
    }

    @Test
    void returnTrackedLinks() {
        LinkResponse first = new LinkResponse();
        first.setUrl("https://github.com/user/repo1");
        first.setTags(List.of("work"));

        LinkResponse second = new LinkResponse();
        second.setUrl("https://stackoverflow.com/questions/123");
        second.setTags(List.of("study"));

        ListLinksResponse response = new ListLinksResponse();
        response.setLinks(List.of(first, second));
        response.setSize(2);

        when(scrapperClient.getLinks(1L)).thenReturn(response);

        Update update = mockUpdate(1L, "/list");

        dialogueService.processUpdate(update);

        verify(messageSender).sendAnswer(1L, "Активные подписки:");
        verify(messageSender)
                .sendAnswer(1L, "https://github.com/user/repo1\nhttps://stackoverflow.com/questions/123\n");
    }

    @Test
    void returnLinksByTag() {
        LinkResponse first = new LinkResponse();
        first.setUrl("https://github.com/user/repo1");
        first.setTags(List.of("work", "java"));

        LinkResponse second = new LinkResponse();
        second.setUrl("https://stackoverflow.com/questions/123");
        second.setTags(List.of("study"));

        ListLinksResponse response = new ListLinksResponse();
        response.setLinks(List.of(first, second));
        response.setSize(2);

        when(scrapperClient.getLinks(1L)).thenReturn(response);

        Update update = mockUpdate(1L, "/list work");

        dialogueService.processUpdate(update);

        verify(messageSender).sendAnswer(1L, "Активные подписки:");
        verify(messageSender).sendAnswer(1L, "https://github.com/user/repo1\n");
    }

    @Test
    void cancelDialogue() {
        chatsState.setState(1L, State.TRACK_WAITING_TAG);
        var draft = new backend.academy.linktracker.bot.draft.LinkDraft();
        draft.setLink("https://github.com/user/repo");
        draftStore.putDraft(1L, draft);

        Update update = mockUpdate(1L, "/cancel");

        dialogueService.processUpdate(update);

        assertEquals(State.WAITING_COMMAND, chatsState.getState(1L));
        assertNull(draftStore.getLinkDraft(1L));
        verify(messageSender).sendAnswer(1L, "Процесс прерван");
    }

    private static Update mockUpdate(Long chatId, String text) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);

        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn(text);
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(chatId);

        return update;
    }
}
