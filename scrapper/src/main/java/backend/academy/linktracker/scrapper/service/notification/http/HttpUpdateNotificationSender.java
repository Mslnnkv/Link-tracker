package backend.academy.linktracker.scrapper.service.notification.http;

import backend.academy.linktracker.scrapper.client.bot.BotClient;
import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import backend.academy.linktracker.scrapper.service.notification.UpdateNotificationSender;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notification", name = "transport", havingValue = "HTTP")
public class HttpUpdateNotificationSender implements UpdateNotificationSender {

    private final BotClient botClient;

    @Override
    public void sendUpdate(LinkUpdate update) {
        botClient.sendUpdate(update);
    }
}
