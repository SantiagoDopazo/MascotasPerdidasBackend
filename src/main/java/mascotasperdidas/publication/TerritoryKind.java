package mascotasperdidas.publication;

public enum TerritoryKind {
    COUNTRY, PROVINCE, DISTRICT, MUNICIPALITY, LOCALITY;

    public boolean accepts(TerritoryKind parent) {
        return switch (this) {
            case COUNTRY -> parent == null;
            case PROVINCE -> parent == COUNTRY;
            case DISTRICT -> parent == PROVINCE;
            case MUNICIPALITY -> parent == DISTRICT;
            case LOCALITY -> parent == MUNICIPALITY || parent == DISTRICT || parent == PROVINCE;
        };
    }
}

