package backend.academy.linktracker.bot.service.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.bot.command.HelpCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import backend.academy.linktracker.bot.dialogue.parser.CommandParser;
import backend.academy.linktracker.bot.dialogue.parser.ParsedCommand;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CommandParserTest {

    private CommandParser commandParser;

    @BeforeEach
    void setUp() {
        commandParser = new CommandParser(List.of(new StartCommand(), new HelpCommand()));
    }

    @Test
    void parseCommandWithoutArgument() {
        Optional<ParsedCommand> result = commandParser.parse("/start");

        assertTrue(result.isPresent());
        assertEquals("/start", result.get().command().getCommand());
        assertEquals(Optional.empty(), result.get().argument());
    }

    @Test
    void parseCommandWithArgument() {
        Optional<ParsedCommand> result = commandParser.parse("/help java");

        assertTrue(result.isPresent());
        assertEquals("/help", result.get().command().getCommand());
        assertEquals(Optional.of("java"), result.get().argument());
    }

    @Test
    void parseUnknownCommand() {
        Optional<ParsedCommand> result = commandParser.parse("/unknown");

        assertTrue(result.isEmpty());
    }
}
