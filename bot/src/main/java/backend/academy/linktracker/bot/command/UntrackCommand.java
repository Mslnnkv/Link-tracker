package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class UntrackCommand extends Command {

    private static final String COMMAND_NAME = "/untrack";
    private static final String DESCRIPTION = "Прекратить отслеживание ссылки";
    private static final String MESSAGE = "Отправьте ссылку для прекращения отслеживания";

    public UntrackCommand() {
        super(COMMAND_NAME, DESCRIPTION, MESSAGE);
    }
}
