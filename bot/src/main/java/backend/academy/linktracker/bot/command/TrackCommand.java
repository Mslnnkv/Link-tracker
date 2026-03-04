package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public class TrackCommand extends Command {
    public TrackCommand() {
        super("/track", "Начать отслеживать ссылку", "Отправьте ссылку для отслеживания");
    }
}
