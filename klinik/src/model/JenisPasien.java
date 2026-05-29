package model;

public enum JenisPasien {
    BPJS("BPJS"),
    UMUM("Umum");

    private final String label;

    JenisPasien(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
