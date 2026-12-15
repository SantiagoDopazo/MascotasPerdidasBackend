-- NULL indica una foto pendiente. NOT_DETECTED es un resultado definitivo sin vector.
ALTER TABLE photos
    ADD COLUMN detected_species varchar(12) CHECK (detected_species IN ('DOG', 'CAT', 'NOT_DETECTED')),
    ADD COLUMN detection_confidence real CHECK (detection_confidence BETWEEN 0 AND 1),
    ADD COLUMN identification_retry_at timestamptz;

CREATE INDEX idx_photos_waiting_for_identification ON photos (id DESC)
    WHERE jpeg IS NOT NULL AND embedding IS NULL AND detected_species IS NULL;

