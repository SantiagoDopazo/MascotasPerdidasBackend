ALTER TABLE notifications
    ADD COLUMN message_id BIGINT UNIQUE REFERENCES messages(id) ON DELETE CASCADE,
    ADD CONSTRAINT notifications_message_source CHECK ((type = 'MESSAGE') = (message_id IS NOT NULL));

