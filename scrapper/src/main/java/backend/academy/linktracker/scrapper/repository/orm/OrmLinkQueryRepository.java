package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.repository.orm.dto.LinkSubscription;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "ORM")
public class OrmLinkQueryRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<LinkSubscription> findByChatId(long chatId) {
        List<Object[]> rows = entityManager
                .createQuery("""
                        SELECT cl.id, l.id, l.url, tag.id.tag
                        FROM ChatLinkEntity cl
                        JOIN cl.link l
                        LEFT JOIN cl.tags tag
                        WHERE cl.chat.chatId = :chatId
                        ORDER BY cl.id, tag.id.tag
                        """, Object[].class)
                .setParameter("chatId", chatId)
                .getResultList();

        return toSubscriptions(rows);
    }

    public Optional<LinkSubscription> findByChatIdAndUrl(long chatId, String url) {
        List<Object[]> rows = entityManager
                .createQuery("""
                        SELECT cl.id, l.id, l.url, tag.id.tag
                        FROM ChatLinkEntity cl
                        JOIN cl.link l
                        LEFT JOIN cl.tags tag
                        WHERE cl.chat.chatId = :chatId AND l.url = :url
                        ORDER BY cl.id, tag.id.tag
                        """, Object[].class)
                .setParameter("chatId", chatId)
                .setParameter("url", url)
                .getResultList();

        return toSubscriptions(rows).stream().findFirst();
    }

    private List<LinkSubscription> toSubscriptions(List<Object[]> rows) {
        Map<Long, LinkSubscriptionBuilder> subscriptions = new LinkedHashMap<>();

        for (Object[] row : rows) {
            long chatLinkId = ((Number) row[0]).longValue();
            LinkSubscriptionBuilder builder = subscriptions.computeIfAbsent(
                    chatLinkId,
                    ignored -> new LinkSubscriptionBuilder(
                            chatLinkId, ((Number) row[1]).longValue(), (String) row[2], new ArrayList<>()));

            if (row[3] != null) {
                builder.tags().add((String) row[3]);
            }
        }

        return subscriptions.values().stream()
                .map(builder -> new LinkSubscription(
                        builder.chatLinkId(), builder.linkId(), builder.url(), List.copyOf(builder.tags())))
                .toList();
    }

    private record LinkSubscriptionBuilder(long chatLinkId, long linkId, String url, List<String> tags) {}
}
