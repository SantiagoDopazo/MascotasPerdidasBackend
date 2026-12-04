-- Datos de desarrollo para el feed. Ejecutar después de que Flyway aplique V1:
-- psql -h localhost -U mascotas_app -d mascotas_perdidas -v ON_ERROR_STOP=1 -f database/seeds.sql
-- Estos autores son ficticios y no tienen contraseña de acceso. Las URLs de fotos son ilustrativas.
BEGIN;
SELECT pg_advisory_xact_lock(hashtext('mascotas_perdidas.feed_seeds'));

INSERT INTO usuario (username, email, password) VALUES
    ('demo_lucia', 'lucia@feed.example.invalid', '!'),
    ('demo_mateo', 'mateo@feed.example.invalid', '!')
ON CONFLICT (email) DO NOTHING;

WITH cases (email, title, description, species, situation, stage, size, colors, zone,
            latitude, longitude, occurred_at, created_at) AS (
    VALUES
        ('lucia@feed.example.invalid', 'Luna en Almagro', 'Labradora con collar azul.',
         'DOG', 'LOST', 'ACTIVE', 'LARGE', 'Dorado', 'Almagro', -34.604, -58.422,
         '2026-11-10 23:55-03', '2026-11-11 10:00-03'),
        ('mateo@feed.example.invalid', 'Gato en Caballito', 'Se acercó a la puerta de casa.',
         'CAT', 'FOUND', 'ACTIVE', 'SMALL', 'Atigrado', 'Caballito', -34.618, -58.443,
         '2026-11-11 00:05-03', '2026-11-11 10:00-03'),
        ('lucia@feed.example.invalid', 'Mora en Almagro', 'Gata negra con una pata blanca.',
         'CAT', 'LOST', 'ACTIVE', 'SMALL', 'Negro y blanco', 'Almagro Norte', -34.600, -58.421,
         '2026-11-09 14:00-03', '2026-11-09 17:00-03'),
        ('mateo@feed.example.invalid', 'Perro en Boedo', 'Mestizo sin collar cerca de la plaza.',
         'DOG', 'FOUND', 'ACTIVE', 'MEDIUM', 'Marrón', 'Boedo', -34.630, -58.416,
         '2026-11-08 16:30-03', '2026-11-08 17:00-03'),
        ('lucia@feed.example.invalid', 'Toby volvió a casa', 'Su familia ya lo encontró.',
         'DOG', 'LOST', 'CLOSED', 'MEDIUM', 'Blanco', 'Almagro', -34.606, -58.425,
         '2026-11-10 10:00-03', '2026-11-10 12:00-03'),
        ('mateo@feed.example.invalid', 'Aviso cancelado', 'El autor retiró el aviso.',
         'CAT', 'FOUND', 'CANCELLED', 'SMALL', 'Gris', 'Caballito', -34.620, -58.440,
         '2026-11-11 08:30-03', '2026-11-11 09:00-03')
)
INSERT INTO publicacion (usuario_id, titulo, descripcion, tipo_animal, situacion, etapa, size, colors,
                         zona, latitude, longitude, fecha, fecha_creacion, deactivated_at)
SELECT u.id, c.title, c.description, c.species, c.situation, c.stage, c.size, c.colors, c.zone,
       c.latitude, c.longitude, c.occurred_at::timestamptz, c.created_at::timestamptz,
       CASE WHEN c.stage <> 'ACTIVE' THEN c.created_at::timestamptz + interval '1 day' END
FROM cases c JOIN usuario u ON u.email = c.email
WHERE NOT EXISTS (SELECT 1 FROM publicacion p WHERE p.usuario_id = u.id AND p.titulo = c.title);

WITH photos (email, title, position, url) AS (
    VALUES
        ('lucia@feed.example.invalid', 'Luna en Almagro', 0, 'https://example.org/mascotas/luna-frente.jpg'),
        ('lucia@feed.example.invalid', 'Luna en Almagro', 1, 'https://example.org/mascotas/luna-collar.jpg'),
        ('mateo@feed.example.invalid', 'Gato en Caballito', 0, 'https://example.org/mascotas/gato.jpg')
)
INSERT INTO foto (publicacion_id, position, url)
SELECT p.id, f.position, f.url
FROM photos f
JOIN usuario u ON u.email = f.email
JOIN publicacion p ON p.usuario_id = u.id AND p.titulo = f.title
WHERE NOT EXISTS (SELECT 1 FROM foto existing WHERE existing.publicacion_id = p.id AND existing.position = f.position);

COMMIT;
