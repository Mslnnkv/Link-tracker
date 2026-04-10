package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class StartCommand extends Command {

    private static final String COMMAND_NAME = "/start";
    private static final String DESCRIPTION = "Запустить бота";
    private static final String MESSAGE = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    public StartCommand() {
        super(COMMAND_NAME, DESCRIPTION, MESSAGE);
    }
}
