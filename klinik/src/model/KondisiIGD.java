package model;

/**
 * Kondisi pasien IGD beserta level prioritas.
 * Nilai priority lebih kecil = lebih mendesak (Merah=1, Kuning=2, Hijau=3).
 */
public enum KondisiIGD {

    // ── MERAH (Kritis, priority = 1) ──────────────────────────────────────
    HENTI_JANTUNG         (1, "Merah", "Henti jantung"),
    HENTI_NAPAS           (1, "Merah", "Henti napas"),
    SERANGAN_JANTUNG_AKUT (1, "Merah", "Serangan jantung akut"),
    SUMBATAN_JALAN_NAPAS  (1, "Merah", "Sumbatan total jalan napas / tersedak"),
    SYOK_ANAFILAKTIK      (1, "Merah", "Syok anafilaktik akibat alergi berat"),
    KEJANG_MENYELURUH     (1, "Merah", "Kejang menyeluruh yang sedang berlangsung"),
    KOMA                  (1, "Merah", "Koma / penurunan kesadaran berat"),
    PERDARAHAN_ARTERI     (1, "Merah", "Perdarahan arteri besar akibat kecelakaan"),
    LUKA_BAKAR_LUAS       (1, "Merah", "Luka bakar luas di atas 30% area tubuh"),

    // ── KUNING (Gawat, priority = 2) ──────────────────────────────────────
    STROKE_AKUT           (2, "Kuning", "Stroke akut dengan kelumpuhan mendadak"),
    PATAH_TULANG_TERBUKA  (2, "Kuning", "Patah tulang terbuka hingga menembus kulit"),
    KRISIS_HIPERTENSI     (2, "Kuning", "Krisis hipertensi dengan tensi sangat tinggi"),
    NYERI_PERUT_USUS_BUNTU(2, "Kuning", "Nyeri perut hebat mendadak (usus buntu pecah)"),
    DEHIDRASI_BERAT_ANAK  (2, "Kuning", "Dehidrasi berat pada anak (diare & muntah)"),
    MUNTAH_DARAH          (2, "Kuning", "Muntah darah / BAB darah hitam"),
    OVERDOSIS             (2, "Kuning", "Overdosis obat / keracunan zat kimia"),

    // ── HIJAU (Tidak gawat, priority = 3) ─────────────────────────────────
    LUKA_ROBEK            (3, "Hijau",  "Luka robek kecil / dangkal yang butuh dijahit"),
    LUKA_LECET_LUAS       (3, "Hijau",  "Luka lecet luas akibat jatuh dari motor"),
    KESELEO_BERAT         (3, "Hijau",  "Keseleo berat / cedera otot kaki"),
    PATAH_TULANG_TERTUTUP (3, "Hijau",  "Patah tulang tertutup pada jari tangan/kaki");

    public final int    priority;
    public final String warna;
    public final String deskripsi;

    KondisiIGD(int priority, String warna, String deskripsi) {
        this.priority  = priority;
        this.warna     = warna;
        this.deskripsi = deskripsi;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", warna, deskripsi);
    }
}
