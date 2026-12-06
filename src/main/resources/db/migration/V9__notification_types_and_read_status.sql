ALTER TABLE notifications
    ADD COLUMN type VARCHAR(31),
    ADD COLUMN read_status VARCHAR(16) NOT NULL DEFAULT 'UNREAD',
    ALTER COLUMN comment_id DROP NOT NULL;

UPDATE notifications SET type = 'COMMENT';

ALTER TABLE notifications
    ALTER COLUMN type SET NOT NULL,
    ADD CONSTRAINT notifications_read_status CHECK (read_status IN ('UNREAD', 'READ')),
    ADD CONSTRAINT notifications_comment_source CHECK ((type = 'COMMENT') = (comment_id IS NOT NULL));

