package backend.academy.linktracker.scrapper.client.github;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubRepositoryResponse(
    @JsonProperty("full_name")
    String fullName,

    @JsonProperty("updated_at")
    String updatedAt,

    @JsonProperty("pushed_at")
    String pushedAt
)
{ }
