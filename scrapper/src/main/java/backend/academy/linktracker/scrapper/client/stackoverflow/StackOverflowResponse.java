package backend.academy.linktracker.scrapper.client.stackoverflow;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record StackOverflowResponse(List<QuestionItem> items) {

    public record QuestionItem(
            String title,

            @JsonProperty("question_id") long questionId,

            @JsonProperty("last_activity_date") long lastActivityDate) {}
}
