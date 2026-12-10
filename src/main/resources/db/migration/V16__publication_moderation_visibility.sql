ALTER TABLE publications
    ADD COLUMN withdrawn_by_moderation BOOLEAN NOT NULL DEFAULT FALSE;
