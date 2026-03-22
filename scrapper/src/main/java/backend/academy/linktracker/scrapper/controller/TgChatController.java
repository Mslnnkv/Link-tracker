package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tg-chat")
public class TgChatController {

    private final LinkService linkService;

    @PostMapping("/{id}")
    public void addChat(@PathVariable long id) {
        linkService.addChat(id);
    }

    @DeleteMapping("/{id}")
    public void deleteChat(@PathVariable long id) {
        linkService.removeChat(id);
    }
}
