package backend.academy.linktracker.scrapper.repository.orm.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "chat_link_tags")
public class ChatLinkTagEntity {

    @EmbeddedId
    private ChatLinkTagId id;

    @MapsId("chatLinkId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chat_link_id", nullable = false)
    private ChatLinkEntity chatLink;

    public ChatLinkTagEntity(ChatLinkEntity chatLink, String tag) {
        this.chatLink = chatLink;
        this.id = new ChatLinkTagId(chatLink.getId(), tag);
    }

    public String getTag() {
        return id.getTag();
    }
}
