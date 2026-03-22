package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.exceptions.ClientException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ScrapperErrorResolver {

    public String resolveAddLinkClientException(ClientException e) {
        if (e.getStatus() == HttpStatus.CONFLICT) {
            return "Ссылка уже отслеживается";
        }

        if (e.getStatus() == HttpStatus.NOT_FOUND) {
            return "Чат не зарегистрирован. Используйте /start";
        }

        if (e.getDescription() != null) {
            return e.getDescription();
        }

        return "Ошибка при добавлении ссылки";
    }

    public String resolveRemoveLinkClientException(ClientException e) {
        if (e.getStatus() == HttpStatus.NOT_FOUND) {
            if ("LinkNotFoundException".equals(e.getExceptionName())) {
                return "Ссылка не найдена. Воспользуйтесь /list, чтобы посмотреть ваши ссылки";
            }

            if ("ChatNotExistException".equals(e.getExceptionName())) {
                return "Чат не зарегистрирован. Используйте /start";
            }
        }

        if (e.getDescription() != null) {
            return e.getDescription();
        }

        return "Ошибка при удалении ссылки";
    }

    public String resolveServerException() {
        return "Ошибка сервера. Попробуйте позже.";
    }
}
