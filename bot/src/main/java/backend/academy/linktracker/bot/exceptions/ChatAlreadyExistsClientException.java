package backend.academy.linktracker.bot.exceptions;

import org.springframework.http.HttpStatus;

public class ChatAlreadyExistsClientException extends ClientException {

    private static final String DESCRIPTION = "409 Conflict: chat already exists";
    private static final String MESSAGE = "Чат уже существует";
    private static final String CODE = "ChatAlreadyExistException";

    public ChatAlreadyExistsClientException() {
        super(DESCRIPTION, MESSAGE, HttpStatus.CONFLICT, CODE);
    }
}
