package backend.academy.linktracker.bot.notification;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.sender.MessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkUpdateHandler {

    private final MessageSender messageSender;

    public void handle(LinkUpdate update) {
        for (Long chatId : update.tgChatIds()) {
            messageSender.sendAnswer(chatId, update.description());
        }
    }
}
