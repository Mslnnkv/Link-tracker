package backend.academy.linktracker.bot.exceptions;

import org.springframework.http.HttpStatus;

public class ChatAlreadyExistsClientException extends ClientException {

    public ChatAlreadyExistsClientException() {
        super(
                "409 Conflict: chat already exists",
                "Чат уже существует",
                HttpStatus.CONFLICT,
                "ChatAlreadyExistException");
    }
}
