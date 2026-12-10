-- Reference boundaries are independent of the editable place catalogue.
CREATE TABLE geographic_areas (
    id varchar(5) PRIMARY KEY,
    name text NOT NULL,
    province text NOT NULL,
    category text NOT NULL,
    latitude double precision NOT NULL,
    longitude double precision NOT NULL
);

CREATE TABLE geographic_boundaries (
    area_id varchar(5) NOT NULL REFERENCES geographic_areas,
    zone_id varchar(80) REFERENCES zones,
    outline polygon NOT NULL,
    holes polygon[] NOT NULL DEFAULT '{}'
);
CREATE INDEX geographic_boundaries_box ON geographic_boundaries USING gist (box(outline));

CREATE FUNCTION boundaries_at(lon double precision, lat double precision)
RETURNS TABLE(area_id varchar, zone_id varchar) LANGUAGE sql STABLE AS $$
    SELECT DISTINCT b.area_id, b.zone_id
    FROM geographic_boundaries b
    WHERE box(b.outline) @> box(point(lon, lat), point(lon, lat))
      AND b.outline @> point(lon, lat)
      AND NOT EXISTS (SELECT FROM unnest(b.holes) h WHERE h @> point(lon, lat))
$$;

-- Prefer the more detailed city survey where two sources overlap at the edge of CABA.
CREATE FUNCTION geographic_area_at(lon double precision, lat double precision)
RETURNS varchar LANGUAGE sql STABLE AS $$
    SELECT CASE WHEN bool_or(zone_id IS NOT NULL) THEN '02'
                WHEN count(DISTINCT area_id) = 1 THEN min(area_id) END
    FROM boundaries_at(lon, lat)
$$;

ALTER TABLE publications ALTER COLUMN zone_id DROP NOT NULL;
ALTER TABLE publications ADD COLUMN area_id varchar(5) REFERENCES geographic_areas;
CREATE INDEX publications_area_id ON publications(area_id);

CREATE FUNCTION set_publication_area() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.area_id := geographic_area_at(NEW.longitude, NEW.latitude);
    RETURN NEW;
END $$;
CREATE TRIGGER publication_area BEFORE INSERT OR UPDATE OF latitude, longitude ON publications
FOR EACH ROW EXECUTE FUNCTION set_publication_area();

-- District names repeat across provinces. Match both levels under the Argentina catalogue.
CREATE VIEW zone_geographic_areas AS
SELECT z.id AS zone_id, a.id AS area_id
FROM zones z
JOIN territories t ON t.id = z.territory_id
JOIN territories d ON d.id = CASE WHEN t.kind = 'MUNICIPALITY' THEN t.parent_id ELSE t.id END
JOIN territories p ON p.id = d.parent_id AND p.parent_id = 'ar'
JOIN geographic_areas a ON territory_name_key(a.name) = territory_name_key(d.name)
   AND territory_name_key(a.province) = territory_name_key(p.name)
WHERE d.kind = 'DISTRICT'
UNION ALL
SELECT z.id, '02' FROM zones z WHERE z.territory_id = 'ar-caba';
-- These reference points only position the map before a person marks the location.
CREATE TABLE zone_map_centers (
    zone_id varchar(80) PRIMARY KEY REFERENCES zones,
    area_id varchar(5) NOT NULL REFERENCES geographic_areas,
    latitude double precision NOT NULL,
    longitude double precision NOT NULL
);
