package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class CancelCommand extends Command {

    public CancelCommand() {
        super("/cancel", "Прервать процесс", "Процесс прерван");
    }
}
