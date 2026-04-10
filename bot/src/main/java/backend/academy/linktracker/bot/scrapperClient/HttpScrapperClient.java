package backend.academy.linktracker.bot.scrapperClient;

import backend.academy.linktracker.bot.dto.request.AddLinkRequest;
import backend.academy.linktracker.bot.dto.request.RemoveLinkRequest;
import backend.academy.linktracker.bot.dto.response.ApiErrorResponse;
import backend.academy.linktracker.bot.dto.response.LinkResponse;
import backend.academy.linktracker.bot.dto.response.ListLinksResponse;
import backend.academy.linktracker.bot.exceptions.ChatAlreadyExistsClientException;
import backend.academy.linktracker.bot.exceptions.ClientException;
import backend.academy.linktracker.bot.exceptions.ServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class HttpScrapperClient implements ScrapperClient {

    private final RestClient restClient;

    private static final String CHAT_ENDPOINT = "/tg-chat";
    private static final String LINK_ENDPOINT = "/links";
    private static final String TG_CHAT_HEADER = "Tg-Chat-Id";

    @Override
    public void registerChat(long chatId) {
        try {
            restClient.post().uri("/tg-chat/{id}", chatId).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new ChatAlreadyExistsClientException();
            }
            throw mapException(e);
        }
    }

    @Override
    public void deleteChat(long chatId) {
        try {
            restClient.delete().uri(CHAT_ENDPOINT + "/" + chatId).retrieve().toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw mapException(e);
        }
    }

    @Override
    public ListLinksResponse getLinks(Long chatId) {
        RestClient.RequestHeadersSpec<?> request = restClient.get().uri(LINK_ENDPOINT);
        request = request.header(TG_CHAT_HEADER, chatId.toString());

        try {
            ListLinksResponse response = request.retrieve().body(ListLinksResponse.class);

            if (response == null) {
                throw new IllegalStateException("Response body is null");
            }

            return response;
        } catch (RestClientResponseException e) {
            throw mapException(e);
        }
    }

    @Override
    public LinkResponse addLink(Long chatId, LinkWithTags linkWithTags) {
        AddLinkRequest addLinkRequest = new AddLinkRequest(linkWithTags.getLink(), linkWithTags.getTags());

        try {
            LinkResponse response = restClient
                    .post()
                    .uri(LINK_ENDPOINT)
                    .header(TG_CHAT_HEADER, chatId.toString())
                    .body(addLinkRequest)
                    .retrieve()
                    .body(LinkResponse.class);

            if (response == null) {
                throw new IllegalStateException("Response body is null");
            }

            return response;
        } catch (RestClientResponseException e) {
            throw mapException(e);
        }
    }

    @Override
    public LinkResponse removeLink(Long chatId, String link) {
        RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest(link);

        RestClient.RequestBodySpec request =
                restClient.method(HttpMethod.DELETE).uri(LINK_ENDPOINT);
        request = request.header(TG_CHAT_HEADER, chatId.toString());

        try {
            LinkResponse response = request.body(removeLinkRequest).retrieve().body(LinkResponse.class);

            if (response == null) {
                throw new IllegalStateException("Response body is null");
            }

            return response;
        } catch (RestClientResponseException e) {
            throw mapException(e);
        }
    }

    private RuntimeException mapException(RestClientResponseException e) {
        ApiErrorResponse error = readErrorResponse(e);

        String exceptionMessage =
                error != null && error.exceptionMessage() != null ? error.exceptionMessage() : e.getMessage();

        String description = error != null && error.description() != null
                ? error.description()
                : "HTTP error while calling scrapper";

        String name = null;
        if (error != null && error.exceptionName() != null) name = error.exceptionName();
        HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());

        if (status.is4xxClientError()) {
            log.atWarn()
                    .setMessage("Scrapper вернул клиентскую ошибку.")
                    .addKeyValue("event", "scrapper_client_error")
                    .addKeyValue("status", status.value())
                    .addKeyValue("exception", exceptionMessage)
                    .addKeyValue("exception_name", name)
                    .addKeyValue("description", description)
                    .log();

            return new ClientException(exceptionMessage, description, status, name);
        }

        if (status.is5xxServerError()) {
            log.atError()
                    .setMessage("Scrapper вернул серверную ошибку.")
                    .addKeyValue("event", "scrapper_server_error")
                    .addKeyValue("status", status.value())
                    .addKeyValue("exception", exceptionMessage)
                    .addKeyValue("exception_name", name)
                    .addKeyValue("description", description)
                    .log();
            return new ServerException(exceptionMessage, description, status);
        }

        return new RuntimeException(description, e);
    }

    private ApiErrorResponse readErrorResponse(RestClientResponseException e) {
        try {
            return e.getResponseBodyAs(ApiErrorResponse.class);
        } catch (Exception ex) {
            log.atError().addKeyValue("exception", ex.getMessage()).log();
            return null;
        }
    }
}
