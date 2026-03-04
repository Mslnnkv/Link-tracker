package backend.academy.linktracker.bot.command;

import lombok.Getter;

@Getter
public final class Unknown {

    private final String message;

    public Unknown() {
        message = "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    }
}
