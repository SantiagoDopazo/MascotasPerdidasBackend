CREATE UNIQUE INDEX idx_zones_place_jurisdiction ON zones (
    translate(lower(name), 'áéíóúüñ', 'aeiouun'),
    translate(lower(jurisdiction), 'áéíóúüñ', 'aeiouun')
);
