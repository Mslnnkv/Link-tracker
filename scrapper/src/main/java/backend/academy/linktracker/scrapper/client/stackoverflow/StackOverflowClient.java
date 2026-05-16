package backend.academy.linktracker.scrapper.client.stackoverflow;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import backend.academy.linktracker.scrapper.service.update.LinkChange;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class StackOverflowClient {

    private final RestClient stackOverflowRestClient;
    private final ApplicationConfig applicationConfig;

    public Instant getLastUpdate(long questionId) {
        String key = applicationConfig.stackoverflow().key();

        StackOverflowResponse response;
        try {
            response = stackOverflowRestClient
                    .get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path("/2.3/questions/{id}").queryParam("site", "stackoverflow");
                        builder.queryParam("key", key);
                        return builder.build(questionId);
                    })
                    .retrieve()
                    .body(StackOverflowResponse.class);
        } catch (RestClientResponseException e) {
            log.atError().addKeyValue("exception", e.getResponseBodyAsString()).log();
            throw e;
        }

        if (response == null || response.items() == null || response.items().isEmpty()) {
            log.atError()
                    .addKeyValue("exception", "StackOverflow response is empty")
                    .log();
            throw new IllegalStateException("response is empty");
        }

        long lastActivityDate = response.items().getFirst().lastActivityDate();
        return Instant.ofEpochSecond(lastActivityDate);
    }

    public String getQuestionTitle(long questionId) {
        StackOverflowResponse response = stackOverflowRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/2.3/questions/{id}")
                        .queryParam("site", "stackoverflow")
                        .queryParam("key", applicationConfig.stackoverflow().key())
                        .build(questionId))
                .retrieve()
                .body(StackOverflowResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            throw new IllegalStateException("StackOverflow question response is empty");
        }

        return response.items().getFirst().title();
    }

    public List<LinkChange> getNewAnswersAndComments(long questionId, Instant since) {
        String title = getQuestionTitle(questionId);
        List<LinkChange> answers = getAnswers(questionId, since, title);
        List<LinkChange> comments = getComments(questionId, since, title);

        return Stream.concat(answers.stream(), comments.stream())
                .sorted(Comparator.comparing(LinkChange::createdAt))
                .toList();
    }

    private List<LinkChange> getAnswers(long questionId, Instant since, String title) {
        StackOverflowAnswersResponse response = stackOverflowRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/2.3/questions/{id}/answers")
                        .queryParam("site", "stackoverflow")
                        .queryParam("sort", "creation")
                        .queryParam("order", "asc")
                        .queryParam("fromdate", since.getEpochSecond())
                        .queryParam("filter", "withbody")
                        .queryParam("key", applicationConfig.stackoverflow().key())
                        .build(questionId))
                .retrieve()
                .body(StackOverflowAnswersResponse.class);

        if (response == null || response.items() == null) {

            return List.of();
        }

        return response.items().stream()
                .filter(answer -> Instant.ofEpochSecond(answer.creationDate()).isAfter(since))
                .map(answer -> new LinkChange(
                        "StackOverflow answer",
                        title,
                        answer.owner() == null ? "unknown" : answer.owner().displayName(),
                        Instant.ofEpochSecond(answer.creationDate()),
                        preview(answer.body())))
                .toList();
    }

    private List<LinkChange> getComments(long questionId, Instant since, String title) {
        StackOverflowCommentsResponse response = stackOverflowRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/2.3/questions/{id}/comments")
                        .queryParam("site", "stackoverflow")
                        .queryParam("sort", "creation")
                        .queryParam("order", "asc")
                        .queryParam("fromdate", since.getEpochSecond())
                        .queryParam("filter", "withbody")
                        .queryParam("key", applicationConfig.stackoverflow().key())
                        .build(questionId))
                .retrieve()
                .body(StackOverflowCommentsResponse.class);

        if (response == null || response.items() == null) {
            return List.of();
        }

        return response.items().stream()
                .filter(comment -> Instant.ofEpochSecond(comment.creationDate()).isAfter(since))
                .map(comment -> new LinkChange(
                        "StackOverflow comment",
                        title,
                        comment.owner() == null ? "unknown" : comment.owner().displayName(),
                        Instant.ofEpochSecond(comment.creationDate()),
                        preview(comment.body())))
                .toList();
    }

    private String preview(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }

        String textNew = removeHtmlTags(StringEscapeUtils.unescapeHtml4(text));
        String plainText = textNew.replaceAll("\\s+", " ").trim();

        return plainText.length() <= 200 ? plainText : plainText.substring(0, 200);
    }

    private String removeHtmlTags(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean insideTag = false;

        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == '<') {
                insideTag = true;
            } else if (current == '>') {
                insideTag = false;
            } else if (!insideTag) {
                result.append(current);
            }
        }

        return result.toString();
    }

    public record StackOverflowAnswersResponse(List<AnswerItem> items) {
        public record AnswerItem(
                Owner owner,
                String body,
                @JsonProperty("creation_date") long creationDate) {}
    }

    public record StackOverflowCommentsResponse(List<CommentItem> items) {
        public record CommentItem(
                Owner owner,
                String body,
                @JsonProperty("creation_date") long creationDate) {}
    }

    public record Owner(@JsonProperty("display_name") String displayName) {}
}
