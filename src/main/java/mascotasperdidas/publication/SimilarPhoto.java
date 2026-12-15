package mascotasperdidas.publication;

/// La distancia de coseno de pgvector va de 0 a 2. La IA normaliza el parecido entre 0 y 1.
public record SimilarPhoto(long publicationId, String coverUrl, String photoUrl, double distance) {
    public double similarity() {
        return Math.max(0, Math.min(1, 1 - distance / 2));
    }
}

