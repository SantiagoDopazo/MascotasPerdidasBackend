-- =============================================
-- V2: embeddings de fotos con pgvector
-- - Un embedding por foto (vector de 512, lo genera la IA)
-- - Se compara por similitud del coseno (operador <=>)
-- - Si la IA devuelve NOT_DETECTED, la foto queda sin embedding (NULL)
--   y no participa de la busqueda de similares
-- - Sin indice por ahora (busqueda exacta). Si crecen mucho los datos,
--   se puede agregar un indice HNSW en una migracion nueva.
-- =============================================
CREATE EXTENSION IF NOT EXISTS vector;
ALTER TABLE photos
    ADD COLUMN embedding vector(512);
