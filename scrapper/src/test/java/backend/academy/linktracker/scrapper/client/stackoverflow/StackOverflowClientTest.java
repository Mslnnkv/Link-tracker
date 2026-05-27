package backend.academy.linktracker.scrapper.client.stackoverflow;

import static backend.academy.linktracker.scrapper.config.ApplicationConfig.DatabaseAccessType.SQL;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import backend.academy.linktracker.scrapper.service.update.LinkChange;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

class StackOverflowClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void shouldBuildMessagesForNewAnswerAndComment() {
        Instant since = Instant.parse("2024-01-01T00:00:00Z");
        Instant answerCreated = Instant.parse("2024-01-02T10:00:00Z");
        Instant commentCreated = Instant.parse("2024-01-03T10:00:00Z");
        String longBody = "a".repeat(250);

        stubQuestion();
        wireMock.stubFor(get(urlPathEqualTo("/2.3/questions/123/answers"))
                .willReturn(okJson("""
                        {
                          "items": [
                            {
                              "owner": { "display_name": "alice" },
                              "creation_date": %d,
                              "body": "<p>%s</p>"
                            }
                          ]
                        }
                        """.formatted(answerCreated.getEpochSecond(), longBody))));

        wireMock.stubFor(get(urlPathEqualTo("/2.3/questions/123/comments"))
                .willReturn(okJson("""
                {
                  "items": [
                    {
                      "owner": { "display_name": "bob" },
                      "creation_date": %d,
                      "body": "<p>comment preview</p>"
                    }
                  ]
                }
                """.formatted(commentCreated.getEpochSecond()))));

        StackOverflowClient client = client();

        List<LinkChange> changes = client.getNewAnswersAndComments(123L, since);

        assertThat(changes).hasSize(2);

        assertThat(changes.get(0).source()).isEqualTo("StackOverflow answer");
        assertThat(changes.get(0).title()).isEqualTo("Question title");
        assertThat(changes.get(0).username()).isEqualTo("alice");
        assertThat(changes.get(0).createdAt()).isEqualTo(answerCreated);
        assertThat(changes.get(0).preview()).hasSize(200);

        assertThat(changes.get(1).source()).isEqualTo("StackOverflow comment");
        assertThat(changes.get(1).title()).isEqualTo("Question title");
        assertThat(changes.get(1).username()).isEqualTo("bob");
        assertThat(changes.get(1).createdAt()).isEqualTo(commentCreated);
        assertThat(changes.get(1).preview()).isEqualTo("comment preview");
    }

    @Test
    void shouldThrowWhenExternalApiUnavailable() {
        Instant since = Instant.parse("2024-01-01T00:00:00Z");

        stubQuestion();
        wireMock.stubFor(get(urlPathEqualTo("/2.3/questions/123/answers"))
                .willReturn(aResponse().withStatus(500).withBody("{}")));

        StackOverflowClient client = client();

        assertThatThrownBy(() -> client.getNewAnswersAndComments(123L, since))
                .isInstanceOf(RestClientResponseException.class);
    }

    private void stubQuestion() {
        wireMock.stubFor(get(urlPathEqualTo("/2.3/questions/123")).willReturn(okJson("""
                        {
                          "items": [
                            {
                              "question_id": 123,
                              "title": "Question title",
                              "last_activity_date": 1700000000
                            }
                          ]
                        }
                        """)));
    }

    private StackOverflowClient client() {

        return new StackOverflowClient(
                RestClient.builder().baseUrl(wireMock.baseUrl()).build(), applicationConfig());
    }

    private ApplicationConfig applicationConfig() {
        return new ApplicationConfig(
                SQL,
                new ApplicationConfig.Stackoverflow("test-key", "test-token"),
                new ApplicationConfig.Github("test-token"),
                new ApplicationConfig.Bot("http://localhost:8080"),
                new ApplicationConfig.Scheduler(60_000L, Duration.ofMinutes(10), 100, 4),
                new ApplicationConfig.Notification(ApplicationConfig.NotificationTransport.KAFKA),
                new ApplicationConfig.Kafka("link-updates"));
    }
}
