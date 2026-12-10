ALTER TABLE sightings
    ALTER COLUMN zone_id DROP NOT NULL,
    ADD COLUMN latitude double precision,
    ADD COLUMN longitude double precision,
    ADD COLUMN area_id varchar(5) REFERENCES geographic_areas,
    ADD CONSTRAINT sighting_location_valid CHECK (
        (latitude IS NULL AND longitude IS NULL AND zone_id IS NOT NULL)
        OR (latitude IS NOT NULL AND longitude IS NOT NULL
            AND latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180)
    );
