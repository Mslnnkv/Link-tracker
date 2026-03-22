package backend.academy.linktracker.bot.update;

import backend.academy.linktracker.bot.dialogue.ChatsState;
import backend.academy.linktracker.bot.dialogue.DialogueService;
import backend.academy.linktracker.bot.dialogue.State;
import backend.academy.linktracker.bot.dialogue.parser.CommandParser;
import backend.academy.linktracker.bot.dialogue.parser.ParsedCommand;
import com.pengrad.telegrambot.model.Update;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramMessageHandler {

    private final ChatsState chatsState;
    private final DialogueService dialogueService;
    private final CommandParser commandParser;

    public void processUpdate(Update update) {
        Long chatId = update.message().chat().id();
        String message = update.message().text();
        State state = chatsState.getState(chatId);

        if (message.startsWith("/")) {
            Optional<ParsedCommand> parsedCommand = commandParser.parse(message);

            if (parsedCommand.isPresent()) {
                ParsedCommand command = parsedCommand.orElseThrow();

                dialogueService.processBotCommand(command.command(), chatId, state, command.argument());
            } else {
                dialogueService.processUnknownCommand(chatId);
            }
        } else {
            dialogueService.processNotCommand(message, chatId, state);
        }
    }
}
