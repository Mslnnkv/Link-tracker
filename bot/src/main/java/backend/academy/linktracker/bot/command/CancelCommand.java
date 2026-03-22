package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class CancelCommand extends Command {

    private static final String COMMAND_NAME = "/cancel";
    private static final String DESCRIPTION = "Прервать процесс";
    private static final String MESSAGE = "Процесс прерван";

    public CancelCommand() {
        super(COMMAND_NAME, DESCRIPTION, MESSAGE);
    }
}
