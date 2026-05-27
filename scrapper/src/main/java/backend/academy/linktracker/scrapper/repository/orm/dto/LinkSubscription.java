package backend.academy.linktracker.scrapper.repository.orm.dto;

import java.util.List;

public record LinkSubscription(long chatLinkId, long linkId, String url, List<String> tags) {}
