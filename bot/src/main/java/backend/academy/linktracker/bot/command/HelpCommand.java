package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class HelpCommand extends Command {

    public HelpCommand() {
        super("/help", "Показать список команд", "Список команд");
    }
    // TODO метод для "построения" message (списка команд)

}
