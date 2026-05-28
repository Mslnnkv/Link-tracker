package backend.academy.linktracker.bot.notification.http;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.notification.LinkUpdateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BotUpdatesController {

    private final LinkUpdateHandler linkUpdateHandler;

    @PostMapping("/updates")
    public ResponseEntity<Void> handleUpdate(@RequestBody LinkUpdate update) {
        linkUpdateHandler.handle(update);
        return ResponseEntity.ok().build();
    }
}
