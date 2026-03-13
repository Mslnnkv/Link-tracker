package backend.academy.linktracker.bot.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ClientException extends RuntimeException {

    private final String description;
    private final HttpStatus status;
    private final String exceptionName;

    public ClientException(String message, String description, HttpStatus status, String exceptionName) {
        super(message);
        this.description = description;
        this.status = status;
        this.exceptionName = exceptionName;
    }
}
