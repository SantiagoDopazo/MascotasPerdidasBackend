ALTER TABLE notifications
    ADD COLUMN sighting_id BIGINT UNIQUE REFERENCES sightings(id) ON DELETE CASCADE,
    ADD CONSTRAINT notifications_sighting_source CHECK ((type = 'SIGHTING') = (sighting_id IS NOT NULL));
