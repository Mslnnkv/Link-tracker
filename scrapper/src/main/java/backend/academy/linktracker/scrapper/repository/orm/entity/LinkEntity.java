package backend.academy.linktracker.scrapper.repository.orm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "links")
public class LinkEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "link_type", nullable = false)
    private short linkType;

    @Column(name = "url", nullable = false, unique = true)
    private String url;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    @Column(name = "last_updated_at")
    private Instant lastUpdatedAt;

    @Column(name = "status", nullable = false)
    private short status;

    public LinkEntity(short linkType, String url, Instant checkedAt, Instant lastUpdatedAt, short status) {
        this.linkType = linkType;
        this.url = url;
        this.checkedAt = checkedAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.status = status;
    }
}
