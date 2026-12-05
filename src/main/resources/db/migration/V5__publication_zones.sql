CREATE TABLE zones (
    id VARCHAR(80) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    jurisdiction VARCHAR(120) NOT NULL,
    UNIQUE (name, jurisdiction)
);

INSERT INTO zones (id, name, jurisdiction) VALUES
    ('caba-agronomia', 'Agronomía', 'CABA'),
    ('caba-almagro', 'Almagro', 'CABA'),
    ('caba-balvanera', 'Balvanera', 'CABA'),
    ('caba-barracas', 'Barracas', 'CABA'),
    ('caba-belgrano', 'Belgrano', 'CABA'),
    ('caba-boedo', 'Boedo', 'CABA'),
    ('caba-caballito', 'Caballito', 'CABA'),
    ('caba-chacarita', 'Chacarita', 'CABA'),
    ('caba-coghlan', 'Coghlan', 'CABA'),
    ('caba-colegiales', 'Colegiales', 'CABA'),
    ('caba-constitucion', 'Constitución', 'CABA'),
    ('caba-flores', 'Flores', 'CABA'),
    ('caba-floresta', 'Floresta', 'CABA'),
    ('caba-la-boca', 'La Boca', 'CABA'),
    ('caba-la-paternal', 'La Paternal', 'CABA'),
    ('caba-liniers', 'Liniers', 'CABA'),
    ('caba-mataderos', 'Mataderos', 'CABA'),
    ('caba-monte-castro', 'Monte Castro', 'CABA'),
    ('caba-monserrat', 'Monserrat', 'CABA'),
    ('caba-nueva-pompeya', 'Nueva Pompeya', 'CABA'),
    ('caba-nunez', 'Núñez', 'CABA'),
    ('caba-palermo', 'Palermo', 'CABA'),
    ('caba-parque-avellaneda', 'Parque Avellaneda', 'CABA'),
    ('caba-parque-chacabuco', 'Parque Chacabuco', 'CABA'),
    ('caba-parque-chas', 'Parque Chas', 'CABA'),
    ('caba-parque-patricios', 'Parque Patricios', 'CABA'),
    ('caba-puerto-madero', 'Puerto Madero', 'CABA'),
    ('caba-recoleta', 'Recoleta', 'CABA'),
    ('caba-retiro', 'Retiro', 'CABA'),
    ('caba-saavedra', 'Saavedra', 'CABA'),
    ('caba-san-cristobal', 'San Cristóbal', 'CABA'),
    ('caba-san-nicolas', 'San Nicolás', 'CABA'),
    ('caba-san-telmo', 'San Telmo', 'CABA'),
    ('caba-velez-sarsfield', 'Vélez Sarsfield', 'CABA'),
    ('caba-versalles', 'Versalles', 'CABA'),
    ('caba-villa-crespo', 'Villa Crespo', 'CABA'),
    ('caba-villa-del-parque', 'Villa del Parque', 'CABA'),
    ('caba-villa-devoto', 'Villa Devoto', 'CABA'),
    ('caba-villa-general-mitre', 'Villa General Mitre', 'CABA'),
    ('caba-villa-lugano', 'Villa Lugano', 'CABA'),
    ('caba-villa-luro', 'Villa Luro', 'CABA'),
    ('caba-villa-ortuzar', 'Villa Ortúzar', 'CABA'),
    ('caba-villa-pueyrredon', 'Villa Pueyrredón', 'CABA'),
    ('caba-villa-real', 'Villa Real', 'CABA'),
    ('caba-villa-riachuelo', 'Villa Riachuelo', 'CABA'),
    ('caba-villa-santa-rita', 'Villa Santa Rita', 'CABA'),
    ('caba-villa-soldati', 'Villa Soldati', 'CABA'),
    ('caba-villa-urquiza', 'Villa Urquiza', 'CABA'),
    ('gba-avellaneda', 'Avellaneda', 'Avellaneda, provincia de Buenos Aires'),
    ('gba-lanus', 'Lanús', 'Lanús, provincia de Buenos Aires'),
    ('gba-moron', 'Morón', 'Morón, provincia de Buenos Aires'),
    ('gba-olivos', 'Olivos', 'Vicente López, provincia de Buenos Aires'),
    ('gba-quilmes', 'Quilmes', 'Quilmes, provincia de Buenos Aires'),
    ('gba-ramos-mejia', 'Ramos Mejía', 'La Matanza, provincia de Buenos Aires'),
    ('gba-san-isidro', 'San Isidro', 'San Isidro, provincia de Buenos Aires'),
    ('gba-san-martin', 'San Martín', 'General San Martín, provincia de Buenos Aires');

ALTER TABLE publications ADD COLUMN zone_id VARCHAR(80) REFERENCES zones(id);

UPDATE publications p SET zone_id = z.id
FROM zones z
WHERE translate(lower(trim(split_part(p.zone, ',', 1))), 'áéíóúñ', 'aeioun')
    = translate(lower(z.name), 'áéíóúñ', 'aeioun');
UPDATE publications SET zone_id = 'caba-almagro' WHERE lower(trim(zone)) = 'almagro norte';

ALTER TABLE publications ALTER COLUMN zone_id SET NOT NULL;
ALTER TABLE publications DROP COLUMN zone;
CREATE INDEX idx_publications_zone_id ON publications(zone_id);
