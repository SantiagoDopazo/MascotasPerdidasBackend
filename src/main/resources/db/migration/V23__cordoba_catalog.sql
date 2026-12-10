-- Match editable catalogue entries by their normalized names, preserving administrator-assigned IDs.
DO $$
DECLARE
    cordoba_id territories.id%TYPE;
    punilla_id territories.id%TYPE;
BEGIN
    INSERT INTO territories (id, kind, name, parent_id)
    VALUES ('ar-cba', 'PROVINCE', 'Córdoba', 'ar')
    ON CONFLICT (kind, (coalesce(parent_id, '')), territory_name_key(name))
    DO UPDATE SET name = EXCLUDED.name
    RETURNING id INTO cordoba_id;

    INSERT INTO territories (id, kind, name, parent_id)
    SELECT 'ar-dep-' || id, 'DISTRICT', name, cordoba_id
    FROM geographic_areas WHERE province = 'Córdoba'
    ON CONFLICT (kind, (coalesce(parent_id, '')), territory_name_key(name)) DO NOTHING;

    SELECT id INTO STRICT punilla_id FROM territories
    WHERE parent_id = cordoba_id AND kind = 'DISTRICT' AND territory_name_key(name) = 'punilla';

    -- A locality can already belong to the district or to one of its municipalities.
    IF NOT EXISTS (
        SELECT FROM zone_geographic_areas g JOIN zones z ON z.id = g.zone_id
        WHERE g.area_id = '14091' AND territory_name_key(z.name) = 'cuesta blanca'
    ) THEN
        UPDATE zones SET territory_id = punilla_id
        WHERE territory_id = cordoba_id AND territory_name_key(name) = 'cuesta blanca';
        IF NOT FOUND THEN
            INSERT INTO zones (id, name, territory_id)
            VALUES ('ar-cba-cuesta-blanca', 'Cuesta Blanca', punilla_id);
        END IF;
    END IF;

    -- ENACOM Res. 798/2022, locality 14091080. This point centers the map.
    INSERT INTO zone_map_centers (zone_id, area_id, latitude, longitude)
    SELECT z.id, g.area_id, -31.47877819, -64.57734669
    FROM zone_geographic_areas g JOIN zones z ON z.id = g.zone_id
    WHERE g.area_id = '14091' AND territory_name_key(z.name) = 'cuesta blanca'
    ON CONFLICT (zone_id) DO NOTHING;
END $$;

