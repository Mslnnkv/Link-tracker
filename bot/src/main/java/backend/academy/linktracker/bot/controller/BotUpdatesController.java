package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.MessageSender;
import backend.academy.linktracker.bot.dto.LinkUpdate;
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
        for (Long chatId : update.getTgChatIds()) {
            messageSender.sendAnswer(chatId, "По ссылке есть обновление: " + update.getUrl());
        }
        return ResponseEntity.ok().build();
    }
}
