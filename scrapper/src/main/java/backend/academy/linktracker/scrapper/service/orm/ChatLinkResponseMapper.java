package backend.academy.linktracker.scrapper.service.orm;

import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.repository.orm.dto.LinkSubscription;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ChatLinkResponseMapper {

    public List<LinkResponse> toResponses(List<LinkSubscription> subscriptions) {
        return subscriptions.stream().map(this::toResponse).toList();
    }

    public LinkResponse toResponse(LinkSubscription subscription) {
        return new LinkResponse(subscription.linkId(), subscription.url(), subscription.tags());
    }
}
