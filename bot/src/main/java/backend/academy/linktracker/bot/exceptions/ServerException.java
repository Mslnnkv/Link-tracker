package backend.academy.linktracker.bot.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ServerException extends RuntimeException {

    private final String description;
    private final HttpStatus status;

    public ServerException(String message, String description, HttpStatus status) {
        super(message);
        this.description = description;
        this.status = status;
    }
}
