package backend.academy.linktracker.bot.command;

import lombok.Getter;

@Getter
public final class Unknown {

    private static final String MESSAGE =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    private final String message;

    public Unknown() {
        this.message = MESSAGE;
    }
}
