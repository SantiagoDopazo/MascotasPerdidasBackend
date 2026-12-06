CREATE TABLE territories (
    id VARCHAR(80) PRIMARY KEY,
    kind VARCHAR(20) NOT NULL CHECK (kind IN ('COUNTRY','PROVINCE','DISTRICT','MUNICIPALITY')),
    name VARCHAR(100) NOT NULL,
    parent_id VARCHAR(80) REFERENCES territories(id),
    CHECK ((kind = 'COUNTRY') = (parent_id IS NULL))
);

CREATE FUNCTION territory_name_key(text) RETURNS text
LANGUAGE sql IMMUTABLE STRICT AS $$
    SELECT translate(lower(trim($1)), 'áéíóúüñ', 'aeiouun')
$$;

CREATE UNIQUE INDEX territories_unique_sibling ON territories
    (kind, coalesce(parent_id,''), territory_name_key(name));

INSERT INTO territories (id, kind, name, parent_id) VALUES
    ('ar','COUNTRY','Argentina',NULL),
    ('ar-caba','PROVINCE','CABA','ar'),
    ('ar-ba','PROVINCE','Buenos Aires','ar');

-- These are the eight partidos represented by the original Buenos Aires localities.
WITH districts(code, name) AS (VALUES
    ('avellaneda','Avellaneda'), ('lanus','Lanús'), ('moron','Morón'),
    ('vicente-lopez','Vicente López'), ('quilmes','Quilmes'), ('la-matanza','La Matanza'),
    ('san-isidro','San Isidro'), ('san-martin','General San Martín')
)
INSERT INTO territories SELECT 'ar-ba-' || code, 'DISTRICT', name, 'ar-ba' FROM districts;
INSERT INTO territories SELECT id || '-mun', 'MUNICIPALITY', name, id FROM territories WHERE kind='DISTRICT';

ALTER TABLE zones ADD COLUMN territory_id VARCHAR(80) REFERENCES territories(id);
UPDATE zones SET territory_id='ar-caba' WHERE jurisdiction='CABA';
UPDATE zones z SET territory_id=t.id FROM territories t
WHERE t.kind='MUNICIPALITY' AND z.jurisdiction=t.name || ', provincia de Buenos Aires';

-- Preserve unmatched historical labels until an administrator chooses their parent.
ALTER TABLE zones ALTER COLUMN jurisdiction DROP NOT NULL;
ALTER TABLE zones DROP CONSTRAINT zones_name_jurisdiction_key;
DROP INDEX idx_zones_place_jurisdiction;
UPDATE zones SET jurisdiction=NULL WHERE territory_id IS NOT NULL;
ALTER TABLE zones ADD CONSTRAINT zones_parent_or_label CHECK ((territory_id IS NULL) <> (jurisdiction IS NULL));
CREATE UNIQUE INDEX zones_unique_parent_name ON zones (territory_id, territory_name_key(name))
    WHERE territory_id IS NOT NULL;
CREATE UNIQUE INDEX zones_unique_legacy_name ON zones (territory_name_key(jurisdiction), territory_name_key(name))
    WHERE territory_id IS NULL;

