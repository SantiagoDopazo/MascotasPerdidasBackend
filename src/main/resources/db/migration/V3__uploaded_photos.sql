ALTER TABLE photos ADD COLUMN jpeg BYTEA;

CREATE UNIQUE INDEX idx_uploaded_photo_url ON photos(url) WHERE jpeg IS NOT NULL;

