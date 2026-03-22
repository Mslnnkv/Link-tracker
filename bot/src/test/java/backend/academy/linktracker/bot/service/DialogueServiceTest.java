package backend.academy.linktracker.bot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.command.CancelCommand;
import backend.academy.linktracker.bot.command.ListCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import backend.academy.linktracker.bot.command.TrackCommand;
import backend.academy.linktracker.bot.command.UntrackCommand;
import backend.academy.linktracker.bot.dialogue.ChatsState;
import backend.academy.linktracker.bot.dialogue.DialogueService;
import backend.academy.linktracker.bot.dialogue.State;
import backend.academy.linktracker.bot.entity.DraftStore;
import backend.academy.linktracker.bot.entity.LinkDraft;
import backend.academy.linktracker.bot.exceptions.ChatAlreadyExistsClientException;
import backend.academy.linktracker.bot.exceptions.ClientException;
import backend.academy.linktracker.bot.sender.MessageSender;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DialogueServiceTest {

    private ChatsState chatsState;
    private DraftStore draftStore;
    private MessageSender messageSender;
    private ScrapperLinkService scrapperLinkService;
    private ScrapperErrorResolver scrapperErrorResolver;
    private DialogueService dialogueService;

    @BeforeEach
    void setUp() {
        chatsState = new ChatsState();
        draftStore = new DraftStore();
        messageSender = mock(MessageSender.class);
        scrapperLinkService = mock(ScrapperLinkService.class);
        scrapperErrorResolver = mock(ScrapperErrorResolver.class);

        dialogueService =
                new DialogueService(chatsState, messageSender, scrapperLinkService, draftStore, scrapperErrorResolver);
    }

    @Test
    void registerChat() {
        dialogueService.processBotCommand(new StartCommand(), 1L, State.WAITING_COMMAND, Optional.empty());

        verify(scrapperLinkService).registerChat(1L);
        verify(messageSender).sendAnswer(1L, "Бот успешно запущен!");
    }

    @Test
    void sendMessageWhenChatAlreadyExists() {
        doThrow(new ChatAlreadyExistsClientException())
                .when(scrapperLinkService)
                .registerChat(1L);

        dialogueService.processBotCommand(new StartCommand(), 1L, State.WAITING_COMMAND, Optional.empty());

        verify(messageSender).sendAnswer(1L, "Бот уже запущен.");
    }

    @Test
    void getLinkAfterTrackCommand() {
        dialogueService.processBotCommand(new TrackCommand(), 1L, State.WAITING_COMMAND, Optional.empty());

        assertEquals(State.TRACK_WAITING_LINK, chatsState.getState(1L));
        verify(messageSender).sendAnswer(1L, "Отправьте ссылку для отслеживания");
    }

    @Test
    void rejectInvalidLink() {
        chatsState.setState(1L, State.TRACK_WAITING_LINK);

        dialogueService.processNotCommand("tbank://github.com/user/repo", 1L, State.TRACK_WAITING_LINK);

        verify(messageSender).sendAnswer(1L, "Ссылка не поддерживается. Введите корректную ссылку.");
        assertEquals(State.TRACK_WAITING_LINK, chatsState.getState(1L));
    }

    @Test
    void askForTagsAfterValidLink() {
        when(scrapperLinkService.isTracked(1L, "https://github.com/user/repo")).thenReturn(false);

        chatsState.setState(1L, State.TRACK_WAITING_LINK);

        dialogueService.processNotCommand("https://github.com/user/repo", 1L, State.TRACK_WAITING_LINK);

        assertEquals(State.TRACK_WAITING_TAG, chatsState.getState(1L));
        assertEquals("https://github.com/user/repo", draftStore.getLinkDraft(1L).getLink());
        verify(messageSender).sendAnswer(1L, "Ссылка получена. Введите теги.");
    }

    @Test
    void alreadyTrackedLink() {
        when(scrapperLinkService.isTracked(1L, "https://github.com/user/repo")).thenReturn(true);

        chatsState.setState(1L, State.TRACK_WAITING_LINK);

        dialogueService.processNotCommand("https://github.com/user/repo", 1L, State.TRACK_WAITING_LINK);

        verify(messageSender).sendAnswer(1L, "Ссылка уже отслеживается. Введите новую ссылку.");
        assertEquals(State.TRACK_WAITING_LINK, chatsState.getState(1L));
    }

    @Test
    void addLinkAfterTags() {
        chatsState.setState(1L, State.TRACK_WAITING_TAG);

        LinkDraft draft = new LinkDraft();
        draft.setLink("https://github.com/user/repo");
        draftStore.putDraft(1L, draft);

        dialogueService.processNotCommand("work, java", 1L, State.TRACK_WAITING_TAG);

        verify(scrapperLinkService).addLink(1L, "https://github.com/user/repo", List.of("work", "java"));
        verify(messageSender).sendAnswer(1L, "Ссылка добавлена для отслеживания");
        assertEquals(State.WAITING_COMMAND, chatsState.getState(1L));
        assertNull(draftStore.getLinkDraft(1L));
    }

    @Test
    void addLinkClientException() {
        chatsState.setState(1L, State.TRACK_WAITING_TAG);

        LinkDraft draft = new LinkDraft();
        draft.setLink("https://github.com/user/repo");
        draftStore.putDraft(1L, draft);

        ClientException clientException = mock(ClientException.class);

        doThrow(clientException).when(scrapperLinkService).addLink(1L, "https://github.com/user/repo", List.of("work"));

        when(scrapperErrorResolver.resolveAddLinkClientException(clientException))
                .thenReturn("Ссылка уже отслеживается");

        dialogueService.processNotCommand("work", 1L, State.TRACK_WAITING_TAG);

        verify(messageSender).sendAnswer(1L, "Ссылка уже отслеживается");
        assertEquals(State.WAITING_COMMAND, chatsState.getState(1L));
        assertNull(draftStore.getLinkDraft(1L));
    }

    @Test
    void untrackCommand() {
        dialogueService.processBotCommand(new UntrackCommand(), 1L, State.WAITING_COMMAND, Optional.empty());

        assertEquals(State.UNTRACK_WAITING_LINK, chatsState.getState(1L));
        verify(messageSender).sendAnswer(1L, "Отправьте ссылку для прекращения отслеживания");
    }

    @Test
    void removeTrackedLink() {
        chatsState.setState(1L, State.UNTRACK_WAITING_LINK);

        dialogueService.processNotCommand("https://github.com/user/repo", 1L, State.UNTRACK_WAITING_LINK);

        verify(scrapperLinkService).removeLink(1L, "https://github.com/user/repo");
        verify(messageSender).sendAnswer(1L, "Ссылка больше не отслеживается.");
        assertEquals(State.WAITING_COMMAND, chatsState.getState(1L));
    }

    @Test
    void returnEmptyListMessage() {
        when(scrapperLinkService.getLinksByTag(1L, Optional.empty())).thenReturn(List.of());

        dialogueService.processBotCommand(new ListCommand(), 1L, State.WAITING_COMMAND, Optional.empty());

        verify(messageSender).sendAnswer(1L, "Список отслеживаемых ссылок пуст");
    }

    @Test
    void returnTrackedLinks() {
        when(scrapperLinkService.getLinksByTag(1L, Optional.empty()))
                .thenReturn(List.of("https://github.com/user/repo1", "https://stackoverflow.com/questions/123"));

        dialogueService.processBotCommand(new ListCommand(), 1L, State.WAITING_COMMAND, Optional.empty());

        verify(messageSender).sendAnswer(1L, "Активные подписки:");
        verify(messageSender)
                .sendAnswer(1L, "https://github.com/user/repo1\nhttps://stackoverflow.com/questions/123\n");
    }

    @Test
    void returnLinksByTag() {
        when(scrapperLinkService.getLinksByTag(1L, Optional.of("work")))
                .thenReturn(List.of("https://github.com/user/repo1"));

        dialogueService.processBotCommand(new ListCommand(), 1L, State.WAITING_COMMAND, Optional.of("work"));

        verify(messageSender).sendAnswer(1L, "Активные подписки:");
        verify(messageSender).sendAnswer(1L, "https://github.com/user/repo1\n");
    }

    @Test
    void cancelDialogue() {
        chatsState.setState(1L, State.TRACK_WAITING_TAG);
        LinkDraft draft = new LinkDraft();
        draft.setLink("https://github.com/user/repo");
        draftStore.putDraft(1L, draft);

        dialogueService.processBotCommand(new CancelCommand(), 1L, State.TRACK_WAITING_TAG, Optional.empty());

        assertEquals(State.WAITING_COMMAND, chatsState.getState(1L));
        assertNull(draftStore.getLinkDraft(1L));
        verify(messageSender).sendAnswer(1L, "Процесс прерван");
    }

    @Test
    void unknownCommand() {
        dialogueService.processUnknownCommand(1L);

        verify(messageSender).sendAnswer(1L, new backend.academy.linktracker.bot.command.Unknown().getMessage());
    }
}
