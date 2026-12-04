package mascotasperdidas.dominio;

import mascotasperdidas.publication.Species;

public enum TipoAnimal {
    PERRO(Species.DOG), GATO(Species.CAT);

    private final Species species;

    TipoAnimal(Species species) {
        this.species = species;
    }

    public Species toDomain() {
        return species;
    }

    public static TipoAnimal from(Species species) {
        return switch (species) {
            case DOG -> PERRO;
            case CAT -> GATO;
        };
    }
}
