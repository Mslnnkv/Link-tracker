package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class TrackCommand extends Command {

    private static final String COMMAND_NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживать ссылку";
    private static final String MESSAGE = "Отправьте ссылку для отслеживания";

    public TrackCommand() {
        super(COMMAND_NAME, DESCRIPTION, MESSAGE);
    }
}
