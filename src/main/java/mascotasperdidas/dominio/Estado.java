package mascotasperdidas.dominio;

import mascotasperdidas.publication.PublicationType;

public enum Estado {
    PERDIDO(PublicationType.LOST), ENCONTRADO(PublicationType.FOUND);

    private final PublicationType type;

    Estado(PublicationType type) {
        this.type = type;
    }

    public PublicationType toDomain() {
        return type;
    }

    public static Estado from(PublicationType type) {
        return switch (type) {
            case LOST -> PERDIDO;
            case FOUND -> ENCONTRADO;
        };
    }
}
