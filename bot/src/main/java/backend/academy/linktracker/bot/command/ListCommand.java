package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class ListCommand extends Command {
    public ListCommand() {
        super("/list", "Список отслеживаемых ссылок", "Активные подписки:");
    }

    // TODO тут обращатсья к скрапперу и получать подписки?
}
