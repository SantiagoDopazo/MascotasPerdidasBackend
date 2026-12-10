package mascotasperdidas.report;

public enum ReportCategory {
    SCAM("Posible estafa"),
    PERSONAL_DATA("Exposición de datos personales"),
    MISLEADING("Información falsa o engañosa"),
    DUPLICATE("Publicación duplicada"),
    INAPPROPRIATE("Contenido inapropiado"),
    OTHER("Otro");

    private final String label;

    ReportCategory(String label) { this.label = label; }

    public String label() { return label; }
}
