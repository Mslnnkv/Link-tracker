package backend.academy.linktracker.bot.sender;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageSender {

    private final TelegramBot bot;

    public void sendAnswer(long chatId, String messageText) {
        SendMessage request = new SendMessage(chatId, messageText);
        bot.execute(request);
    }
}
