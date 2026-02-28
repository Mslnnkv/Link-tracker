package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class StartCommand extends Command {

    public StartCommand() {
        super("/start", "Запустить бота", "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.");
    }
}
