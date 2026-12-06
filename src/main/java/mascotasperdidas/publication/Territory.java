package mascotasperdidas.publication;

import jakarta.persistence.*;

@Entity
@Table(name = "territories")
public class Territory {
    @Id private String id;
    @Enumerated(EnumType.STRING) private TerritoryKind kind;
    private String name;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "parent_id")
    private Territory parent;

    protected Territory() {}

    public Territory(String id, TerritoryKind kind, String name, Territory parent) {
        this.id = id;
        this.kind = kind;
        update(name, parent);
    }

    public void update(String name, Territory parent) {
        if (!kind.accepts(parent == null ? null : parent.getKind())) {
            throw new IllegalArgumentException("Nivel superior incompatible");
        }
        this.name = name;
        this.parent = parent;
    }

    public String getId() { return id; }
    public TerritoryKind getKind() { return kind; }
    public String getName() { return name; }
    public Territory getParent() { return parent; }

    public String jurisdictionLabel() {
        if (kind == TerritoryKind.PROVINCE || kind == TerritoryKind.COUNTRY) return name;
        Territory province = parent;
        while (province.getKind() != TerritoryKind.PROVINCE) province = province.getParent();
        return name + ", provincia de " + province.getName();
    }
}

