package backend.academy.linktracker.bot.dialogue.parser;

import backend.academy.linktracker.bot.command.Command;
import java.util.Optional;

public record ParsedCommand(Command command, Optional<String> argument) {}
