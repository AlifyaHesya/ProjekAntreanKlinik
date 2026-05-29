package model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Model data satu pasien.
 * Nomor antrian di-generate otomatis berdasarkan poli dan urutan.
 */
public class Pasien {

    // ── counter statis per poli ─────────────────────────────────────────────
    private static int ctrIGD  = 0;
    private static int ctrUMUM = 0;
    private static int ctrANAK = 0;
    private static int ctrGIGI = 0;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // ── atribut ─────────────────────────────────────────────────────────────
    private final String        nomorAntrian;
    private final String        nama;
    private final JenisPasien   jenisPasien;
    private final JenisPoli     poli;
    private final KondisiIGD    kondisiIGD;   // null jika bukan IGD
    private final String        waktuDaftar;
    private       StatusPasien  status;
    private       String        waktuSelesai;

    // ── constructor pasien non-IGD ───────────────────────────────────────────
    public Pasien(String nama, JenisPasien jenisPasien, JenisPoli poli) {
        this.nama        = nama;
        this.jenisPasien = jenisPasien;
        this.poli        = poli;
        this.kondisiIGD  = null;
        this.waktuDaftar = LocalTime.now().format(FMT);
        this.status      = StatusPasien.MENUNGGU;
        this.nomorAntrian = buatNomor(poli);
    }

    // ── constructor pasien IGD ───────────────────────────────────────────────
    public Pasien(String nama, KondisiIGD kondisiIGD) {
        this.nama        = nama;
        this.jenisPasien = null;   // IGD tidak memandang BPJS/Umum
        this.poli        = JenisPoli.IGD;
        this.kondisiIGD  = kondisiIGD;
        this.waktuDaftar = LocalTime.now().format(FMT);
        this.status      = StatusPasien.MENUNGGU;
        this.nomorAntrian = buatNomor(JenisPoli.IGD);
    }

    private static String buatNomor(JenisPoli poli) {
        return switch (poli) {
            case IGD  -> String.format("IGD-%03d", ++ctrIGD);
            case UMUM -> String.format("U-%03d",   ++ctrUMUM);
            case ANAK -> String.format("A-%03d",   ++ctrANAK);
            case GIGI -> String.format("G-%03d",   ++ctrGIGI);
        };
    }

    // ── getters ──────────────────────────────────────────────────────────────
    public String       getNomorAntrian() { return nomorAntrian; }
    public String       getNama()         { return nama; }
    public JenisPasien  getJenisPasien()  { return jenisPasien; }
    public JenisPoli    getPoli()         { return poli; }
    public KondisiIGD   getKondisiIGD()   { return kondisiIGD; }
    public String       getWaktuDaftar()  { return waktuDaftar; }
    public StatusPasien getStatus()       { return status; }
    public String       getWaktuSelesai() { return waktuSelesai; }

    // ── setter ───────────────────────────────────────────────────────────────
    public void setStatus(StatusPasien s) {
        this.status = s;
        if (s == StatusPasien.SELESAI) {
            this.waktuSelesai = LocalTime.now().format(FMT);
        }
    }

    public static void resetCounter() {
        ctrIGD = 0; ctrUMUM = 0; ctrANAK = 0; ctrGIGI = 0;
    }

    // ── ringkasan baris tunggal ──────────────────────────────────────────────
    public String ringkasan() {
        String jenis = (jenisPasien != null) ? jenisPasien.toString() : "IGD";
        String ekstra = (kondisiIGD != null)
                ? " | " + kondisiIGD
                : "";
        return String.format("%-10s %-22s %-6s %-14s%s",
                nomorAntrian, nama, jenis, poli, ekstra);
    }
}
