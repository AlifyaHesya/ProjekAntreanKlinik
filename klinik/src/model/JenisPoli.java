package model;

public enum JenisPoli {
    IGD("IGD / Darurat"),
    UMUM("Poli Umum"),
    ANAK("Poli KIA / Anak"),
    GIGI("Poli Gigi");

    private final String label;

    JenisPoli(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
