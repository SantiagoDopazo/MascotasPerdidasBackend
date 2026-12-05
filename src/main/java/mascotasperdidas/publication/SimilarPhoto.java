package mascotasperdidas.publication;
/// Resultado de la busqueda de fotos parecidas (por similitud del coseno).
/// distance va de 0 a 2: cuanto mas chica, mas parecida es la foto.
public interface SimilarPhoto {
    Long getPublicationId();
    String getUrl();
    Integer getPosition();
    Double getDistance();
}
