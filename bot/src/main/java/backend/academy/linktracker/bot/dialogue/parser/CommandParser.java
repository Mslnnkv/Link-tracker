package backend.academy.linktracker.bot.dialogue.parser;

import backend.academy.linktracker.bot.command.Command;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandParser {

    private final List<Command> commandList;

    public Optional<ParsedCommand> parse(String text) {
        String[] parts = text.trim().split("\\s+", 2);
        String commandText = parts[0];

        for (Command command : commandList) {
            if (commandText.equals(command.getCommand())) {
                Optional<String> argument = parts.length > 1 ? Optional.of(parts[1].trim()) : Optional.empty();

                return Optional.of(new ParsedCommand(command, argument));
            }
        }

        return Optional.empty();
    }
}
