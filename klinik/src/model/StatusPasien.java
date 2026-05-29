package model;

public enum StatusPasien {
    MENUNGGU("Menunggu"),
    AKTIF_IGD("Aktif di IGD"),
    SELESAI("Selesai");

    private final String label;

    StatusPasien(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
