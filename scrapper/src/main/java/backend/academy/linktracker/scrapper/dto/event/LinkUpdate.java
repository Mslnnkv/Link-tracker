package backend.academy.linktracker.scrapper.dto.event;

import java.util.List;

public record LinkUpdate(long id, String url, String description, List<Long> tgChatIds) {}
