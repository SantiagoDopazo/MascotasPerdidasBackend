
ALTER TABLE publications
    ADD COLUMN edit_revision bigint NOT NULL DEFAULT 0,
    ADD COLUMN closure_outcome varchar(20),
    ADD CONSTRAINT valid_publication_outcome CHECK (
        closure_outcome IS NULL OR (status = 'CLOSED' AND closure_outcome IN ('REUNITED', 'SEARCH_ENDED'))
    );
