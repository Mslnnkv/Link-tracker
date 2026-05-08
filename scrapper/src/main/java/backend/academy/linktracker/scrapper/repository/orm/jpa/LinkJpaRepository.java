package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.repository.orm.entity.LinkEntity;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LinkJpaRepository extends JpaRepository<LinkEntity, Long> {

    Optional<LinkEntity> findByUrl(String url);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            DELETE FROM links l
            WHERE NOT EXISTS (
                SELECT 1 FROM chats_links cl WHERE cl.link_id = l.id
            )
            """, nativeQuery = true)
    void deleteOrphanLinks();

    @Query(value = """
        SELECT *
        FROM links
        WHERE checked_at <= :checkedBefore
        ORDER BY checked_at, id
        LIMIT :limit
        """, nativeQuery = true)
    List<LinkEntity> findBatchForUpdate(Instant checkedBefore, int limit);
}
