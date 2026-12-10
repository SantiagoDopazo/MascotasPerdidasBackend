ALTER TABLE publications ADD COLUMN contact_public boolean NOT NULL DEFAULT false;

UPDATE publications SET contact_public = true WHERE contact IS NOT NULL;
