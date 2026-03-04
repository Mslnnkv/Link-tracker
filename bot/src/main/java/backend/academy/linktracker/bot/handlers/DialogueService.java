package backend.academy.linktracker.bot.handlers;

import static backend.academy.linktracker.bot.handlers.State.TRACK_WAITING_LINK;
import static backend.academy.linktracker.bot.handlers.State.TRACK_WAITING_TAG;
import static backend.academy.linktracker.bot.handlers.State.UNTRACK_WAITING_LINK;
import static backend.academy.linktracker.bot.handlers.State.WAITING_COMMAND;

import backend.academy.linktracker.bot.MessageSender;
import backend.academy.linktracker.bot.command.Command;
import com.pengrad.telegrambot.model.Update;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DialogueService {
    private final ChatsState chatsState;
    private final List<Command> commandList;
    private final MessageSender messageSender;

    public void processUpdate(Update update) {

        Long chatId = update.message().chat().id();
        String message = update.message().text();
        State state = chatsState.getState(chatId);

        if (message.startsWith("/")) {
            Command command = foundCommand(message);
            if (command != null) {
                processBotCommand(command, chatId, state);
            } else {
                messageSender.sendAnswer(
                        chatId, "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");
            }
        }
        else
            processNotCommand(message, chatId, state);
    }

    private void processNotCommand(String message, Long chatId, State state) {

        switch(state)
        {
            case WAITING_COMMAND -> {
                messageSender.sendAnswer(
                    chatId, "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");
            }
            case TRACK_WAITING_LINK -> {
                if (isLink(message))
                {
                    //TODO отправить в скраппер - если он отвечает что уже есть - вывести соо. Иначе напистаь что добавлено
                    chatsState.setState(chatId, TRACK_WAITING_TAG);
                    messageSender.sendAnswer(
                        chatId, "Ссылка получена. Введите теги.");
                    //TODO мб по умолчанию вешат тег all
                    //TODO составить черновик
                }
                else {
                    messageSender.sendAnswer(
                        chatId, "Ссылка не поддерживается. Введите корректрную ссылку.");
                }
            }
            case TRACK_WAITING_TAG -> {
                List<String> tags = getTags(message);
                //  а надо теги валидировать??
                //TODO отправить теги в черновик
            }
            case UNTRACK_WAITING_LINK -> {
                if (isLink(message)){
                    //проверить есть ли она в скраппере
                    //если есть - соо что удалена
                    //если нет - и так нет, посмотрите list
                }
                else{
                    messageSender.sendAnswer(
                        chatId, "Ссылка не поддерживается. Введите корректрную ссылку. Используйте /list для просмотра отслеживаемых ссылок.");

                }

            }
        }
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
        //ЗАГЛУШКА
        return true;
    }

    // TODO в комманд отдельный класс с собиранием всех команд. Чтобы можно было в одном месте переименовывать поле
    // команд у команд
    private void processBotCommand(Command command, Long chatId, State state) {

        if (command.getCommand().equals("/cancel")) {
            chatsState.setState(chatId, WAITING_COMMAND);
            messageSender.sendAnswer(chatId, command.getMessage());
            //TODO дописать сбрасывание черновика
            return;
        }

        switch (state) {
            case TRACK_WAITING_LINK, TRACK_WAITING_TAG, UNTRACK_WAITING_LINK -> {
                chatsState.setState(chatId, WAITING_COMMAND);
                //TODO дописать сбрасывание черновика
                switch (command.getCommand()) {
                    case ("/start"), ("/help") ->
                        {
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
                    case "/list"->
                    {
                        chatsState.setState(chatId, WAITING_COMMAND);
                        messageSender.sendAnswer(chatId, command.getMessage());
                        messageSender.sendAnswer(chatId, "СПИСОК ССЫЛОК ПОЛУЧАТЬ");
                    }

                }
            }
            case WAITING_COMMAND -> {
                switch (command.getCommand()) {
                    case ("/start"), ("/help") ->
                        messageSender.sendAnswer(chatId, command.getMessage());
                    case "/track" -> {
                        chatsState.setState(chatId, TRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }
                    case "/untrack" -> {
                        chatsState.setState(chatId, UNTRACK_WAITING_LINK);
                        messageSender.sendAnswer(chatId, command.getMessage());
                    }
                    case "/list"->
                    {
                        chatsState.setState(chatId, WAITING_COMMAND);
                        messageSender.sendAnswer(chatId, command.getMessage());
                        messageSender.sendAnswer(chatId, "СПИСОК ССЫЛОК ПОЛУЧАТЬ");
                    }
                    default -> {
                        messageSender.sendAnswer(
                            chatId, "Команда не поддерживается. Используйте /help для списка команд");
                    }
                }
            }
        }
    }

    private Command foundCommand(String text) {
        String myCommand = text.split(" ")[0]; //для list
        for (Command command : commandList) {
            if (myCommand.equals(command.getCommand())) return command;
        }
        return null;
    }
}
