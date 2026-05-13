package backend.academy.linktracker.scrapper.service.notification;

import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;

public interface UpdateNotificationSender {

    void sendUpdate(LinkUpdate update);
}
