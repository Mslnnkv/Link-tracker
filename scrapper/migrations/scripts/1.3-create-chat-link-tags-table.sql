--liquibase formatted sql

--changeset annam:1.3-create-chat-link-tags-table
CREATE TABLE IF NOT EXISTS chat_link_tags
(
    chat_link_id BIGINT NOT NULL REFERENCES chats_links(id) ON DELETE CASCADE,
    tag TEXT NOT NULL,
    PRIMARY KEY (chat_link_id, tag)
);

CREATE INDEX IF NOT EXISTS idx_chat_link_tags_tag ON chat_link_tags (tag);
