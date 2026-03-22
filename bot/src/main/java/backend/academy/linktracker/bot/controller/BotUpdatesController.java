package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.sender.MessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BotUpdatesController {

    private final MessageSender messageSender;

    @PostMapping("/updates")
    public ResponseEntity<Void> handleUpdate(@RequestBody LinkUpdate update) {
        for (Long chatId : update.tgChatIds()) {
            messageSender.sendAnswer(chatId, "По ссылке есть обновление: " + update.url());
        }
        return ResponseEntity.ok().build();
    }
}
