package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class UntrackCommand extends Command {

    public UntrackCommand() {
        super("/untrack", "Прекратить отслеживание ссылки", "Отправьте ссылку для прекращения отслеживания");
    }
}
