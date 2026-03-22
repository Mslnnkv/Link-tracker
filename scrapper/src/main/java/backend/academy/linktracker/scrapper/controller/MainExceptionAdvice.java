package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.response.ApiErrorResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotExistException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.LinkNotFoundException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MainExceptionAdvice {

    @ExceptionHandler(ChatAlreadyExistException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleChatAlreadyExist(ChatAlreadyExistException e) {
        return new ApiErrorResponse(
                "Чат уже существует", "409", e.getClass().getSimpleName(), e.getMessage(), List.of());
    }

    @ExceptionHandler(ChatNotExistException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleChatNotExist(ChatNotExistException e) {
        return new ApiErrorResponse(
                "Чат не существует", "404", e.getClass().getSimpleName(), e.getMessage(), List.of());
    }

    @ExceptionHandler(LinkAlreadyTrackedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleLinkAlreadyTracked(LinkAlreadyTrackedException e) {
        return new ApiErrorResponse(
                "Ссылка уже отслеживается", "409", e.getClass().getSimpleName(), e.getMessage(), List.of());
    }

    @ExceptionHandler(LinkNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleLinkNotFound(LinkNotFoundException e) {
        return new ApiErrorResponse(
                "Ссылка не найдена", "404", e.getClass().getSimpleName(), e.getMessage(), List.of());
    }
}
