package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.repository.orm.entity.ChatLinkEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatLinkJpaRepository extends JpaRepository<ChatLinkEntity, Long> {

    List<ChatLinkEntity> findAllByChatChatId(long chatId);

    Optional<ChatLinkEntity> findByChatChatIdAndLinkUrl(long chatId, String url);

    boolean existsByChatChatIdAndLinkUrl(long chatId, String url);

    List<ChatLinkEntity> findAllByLinkIdIn(List<Long> linkIds);
}
