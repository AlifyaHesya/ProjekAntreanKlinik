package layanan;

import model.*;
import struktur.*;

import java.util.ArrayList;
import java.util.List;

/**
 * SistemKlinik adalah pusat seluruh logika bisnis dan penyimpanan data.
 * Mengelola semua wadah sesuai spesifikasi:
 *   - Ruang_Aktif_IGD          (DaftarDinamis maks 15)
 *   - Antrean_Prioritas_IGD    (PriorityQueueHeap)
 *   - Antrean_Poli_*_BPJS/Umum (QueueLinkedList × 6)
 *   - Riwayat_Selesai          (DaftarDinamis tidak terbatas)
 */
public class SistemKlinik {

    // ── Wadah data ───────────────────────────────────────────────────────────
    private final DaftarDinamis<Pasien>  ruangAktifIGD;
    private final PriorityQueueHeap      antreanPrioritasIGD;

    private final QueueLinkedList<Pasien> antreanPoliUmumBPJS;
    private final QueueLinkedList<Pasien> antreanPoliUmumUmum;
    private final QueueLinkedList<Pasien> antreanPoliAnakBPJS;
    private final QueueLinkedList<Pasien> antreanPoliAnakUmum;
    private final QueueLinkedList<Pasien> antreanPoliGigiBPJS;
    private final QueueLinkedList<Pasien> antreanPoliGigiUmum;

    private final DaftarDinamis<Pasien>  riwayatSelesai;

    // ── Constructor ──────────────────────────────────────────────────────────
    public SistemKlinik() {
        ruangAktifIGD        = new DaftarDinamis<>(15);
        antreanPrioritasIGD  = new PriorityQueueHeap();

        antreanPoliUmumBPJS  = new QueueLinkedList<>();
        antreanPoliUmumUmum  = new QueueLinkedList<>();
        antreanPoliAnakBPJS  = new QueueLinkedList<>();
        antreanPoliAnakUmum  = new QueueLinkedList<>();
        antreanPoliGigiBPJS  = new QueueLinkedList<>();
        antreanPoliGigiUmum  = new QueueLinkedList<>();

        riwayatSelesai       = new DaftarDinamis<>(0);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PENDAFTARAN PASIEN
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Daftarkan pasien IGD.
     * @return pesan informasi penempatan
     */
    public String daftarIGD(String nama, KondisiIGD kondisi) {
        Pasien p = new Pasien(nama, kondisi);

        if (!ruangAktifIGD.penuh()) {
            // Ruang belum penuh → langsung masuk ruang aktif
            p.setStatus(StatusPasien.AKTIF_IGD);
            ruangAktifIGD.tambah(p);
            return String.format(
                "✓ Pasien %-20s [%s] langsung masuk Ruang Aktif IGD. (%d/15 slot terisi)",
                nama, p.getNomorAntrian(), ruangAktifIGD.getSize());
        } else {
            // Ruang penuh → masuk antrean prioritas
            antreanPrioritasIGD.enqueue(p);
            return String.format(
                "! Ruang IGD penuh (15/15). Pasien %-20s [%s] masuk Antrean Prioritas IGD (%s).",
                nama, p.getNomorAntrian(), kondisi.warna);
        }
    }

    /**
     * Daftarkan pasien poli biasa (non-IGD).
     */
    public String daftarPoli(String nama, JenisPasien jenis, JenisPoli poli) {
        Pasien p = new Pasien(nama, jenis, poli);

        switch (poli) {
            case UMUM -> {
                if (jenis == JenisPasien.BPJS) antreanPoliUmumBPJS.enqueue(p);
                else                            antreanPoliUmumUmum.enqueue(p);
            }
            case ANAK -> {
                if (jenis == JenisPasien.BPJS) antreanPoliAnakBPJS.enqueue(p);
                else                            antreanPoliAnakUmum.enqueue(p);
            }
            case GIGI -> {
                if (jenis == JenisPasien.BPJS) antreanPoliGigiBPJS.enqueue(p);
                else                            antreanPoliGigiUmum.enqueue(p);
            }
            default -> throw new IllegalArgumentException("Gunakan daftarIGD untuk jalur IGD.");
        }

        int posisi = posisiDalamAntrian(p);
        return String.format(
            "✓ Pasien %-20s [%s] masuk antrean %s %s. Posisi: %d.",
            nama, p.getNomorAntrian(), poli, jenis, posisi);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PEMANGGILAN PASIEN (oleh petugas)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Selesaikan satu pasien dari Ruang_Aktif_IGD berdasarkan nomor antrian,
     * lalu tarik dari antrean prioritas jika ada.
     */
    public String selesaikanIGD(String nomorAntrian) {
        Pasien selesai = ruangAktifIGD.hapus(p -> p.getNomorAntrian().equalsIgnoreCase(nomorAntrian));
        if (selesai == null) {
            return "✗ Nomor antrian [" + nomorAntrian + "] tidak ditemukan di Ruang Aktif IGD.";
        }
        selesai.setStatus(StatusPasien.SELESAI);
        riwayatSelesai.tambah(selesai);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("✓ Pasien [%s] %s selesai ditangani IGD dan masuk Riwayat.\n",
                selesai.getNomorAntrian(), selesai.getNama()));

        // Tarik dari antrean prioritas jika ada
        if (!antreanPrioritasIGD.isEmpty()) {
            Pasien masuk = antreanPrioritasIGD.dequeue();
            masuk.setStatus(StatusPasien.AKTIF_IGD);
            ruangAktifIGD.tambah(masuk);
            sb.append(String.format("  → Pasien antrean [%s] %s dipindah ke Ruang Aktif IGD.",
                    masuk.getNomorAntrian(), masuk.getNama()));
        } else {
            sb.append(String.format("  Ruang Aktif IGD kini terisi %d/15 slot.", ruangAktifIGD.getSize()));
        }
        return sb.toString();
    }

    /**
     * Panggil/keluarkan pasien terdepan dari satu antrean poli tertentu.
     * @param poli      poli tujuan
     * @param jenis     BPJS atau UMUM
     * @return pesan hasil pemanggilan
     */
    public String panggilPoli(JenisPoli poli, JenisPasien jenis) {
        QueueLinkedList<Pasien> q = pilihQueue(poli, jenis);
        if (q == null || q.isEmpty()) {
            return "✗ Antrean " + poli + " " + jenis + " kosong.";
        }
        Pasien p = q.dequeue();
        p.setStatus(StatusPasien.SELESAI);
        riwayatSelesai.tambah(p);
        return String.format("✓ Memanggil pasien [%s] %-22s dari antrean %s %s → masuk Riwayat.",
                p.getNomorAntrian(), p.getNama(), poli, jenis);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  TAMPILKAN ANTRIAN BERLANGSUNG
    // ════════════════════════════════════════════════════════════════════════

    public void tampilkanSemuaAntrian() {
        System.out.println();
        garis('═', 68);
        System.out.println("  SELURUH ANTRIAN YANG SEDANG BERLANGSUNG");
        garis('═', 68);

        // IGD — Ruang Aktif
        System.out.printf("  Ruang Aktif IGD (%d/15 slot):%n", ruangAktifIGD.getSize());
        if (ruangAktifIGD.isEmpty()) System.out.println("    (kosong)");
        else {
            int[] no = {1};
            ruangAktifIGD.forEach(p -> System.out.printf("    %d. %-10s %-22s %s%n",
                    no[0]++, p.getNomorAntrian(), p.getNama(), p.getKondisiIGD()));
        }

        // IGD — Antrean Prioritas
        System.out.printf("%n  Antrean Prioritas IGD (%d pasien menunggu):%n",
                antreanPrioritasIGD.getSize());
        antreanPrioritasIGD.tampilkanIsi();

        // Poli
        tampilSubAntrian("Poli Umum  – BPJS",  antreanPoliUmumBPJS);
        tampilSubAntrian("Poli Umum  – Umum",  antreanPoliUmumUmum);
        tampilSubAntrian("Poli Anak  – BPJS",  antreanPoliAnakBPJS);
        tampilSubAntrian("Poli Anak  – Umum",  antreanPoliAnakUmum);
        tampilSubAntrian("Poli Gigi  – BPJS",  antreanPoliGigiBPJS);
        tampilSubAntrian("Poli Gigi  – Umum",  antreanPoliGigiUmum);

        garis('═', 68);
    }

    private void tampilSubAntrian(String judul, QueueLinkedList<Pasien> q) {
        System.out.printf("%n  %s (%d pasien):%n", judul, q.getSize());
        if (q.isEmpty()) { System.out.println("    (kosong)"); return; }
        int[] no = {1};
        q.forEach(p -> System.out.printf("    %d. %-10s %-22s%n",
                no[0]++, p.getNomorAntrian(), p.getNama()));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  RIWAYAT
    // ════════════════════════════════════════════════════════════════════════

    /** Riwayat semua pasien — untuk petugas */
    public void tampilkanRiwayatSemua() {
        System.out.println();
        garis('═', 80);
        System.out.printf("  RIWAYAT PASIEN SELESAI DILAYANI  (%d pasien)%n", riwayatSelesai.getSize());
        garis('═', 80);
        if (riwayatSelesai.isEmpty()) {
            System.out.println("  (belum ada pasien yang selesai dilayani)");
        } else {
            System.out.printf("  %-4s %-10s %-22s %-6s %-14s %-8s %-8s%n",
                    "No.", "No.Antrian", "Nama", "Jenis", "Poli", "Daftar", "Selesai");
            garis('-', 80);
            int[] i = {1};
            riwayatSelesai.forEach(p -> {
                String jenis = p.getJenisPasien() != null ? p.getJenisPasien().toString() : "IGD";
                System.out.printf("  %-4d %-10s %-22s %-6s %-14s %-8s %-8s%n",
                        i[0]++,
                        p.getNomorAntrian(),
                        p.getNama(),
                        jenis,
                        p.getPoli(),
                        p.getWaktuDaftar(),
                        p.getWaktuSelesai() != null ? p.getWaktuSelesai() : "-");
            });
        }
        garis('═', 80);
    }

    /** Riwayat pasien tertentu berdasarkan nama (untuk pasien sendiri) */
    public void tampilkanRiwayatPasien(String namaPasien) {
        System.out.println();
        garis('═', 68);
        System.out.println("  RIWAYAT ANTRIAN ANDA");
        garis('═', 68);

        List<Pasien> hasil = new ArrayList<>();
        riwayatSelesai.forEach(p -> {
            if (p.getNama().equalsIgnoreCase(namaPasien)) hasil.add(p);
        });

        if (hasil.isEmpty()) {
            System.out.println("  Tidak ditemukan riwayat atas nama \"" + namaPasien + "\".");
        } else {
            hasil.forEach(p -> {
                String jenis = p.getJenisPasien() != null ? p.getJenisPasien().toString() : "IGD";
                System.out.printf("  %-10s %-22s %-6s %-14s Daftar: %s  Selesai: %s%n",
                        p.getNomorAntrian(), p.getNama(), jenis, p.getPoli(),
                        p.getWaktuDaftar(),
                        p.getWaktuSelesai() != null ? p.getWaktuSelesai() : "-");
            });
        }
        garis('═', 68);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPER
    // ════════════════════════════════════════════════════════════════════════

    private QueueLinkedList<Pasien> pilihQueue(JenisPoli poli, JenisPasien jenis) {
        return switch (poli) {
            case UMUM -> jenis == JenisPasien.BPJS ? antreanPoliUmumBPJS : antreanPoliUmumUmum;
            case ANAK -> jenis == JenisPasien.BPJS ? antreanPoliAnakBPJS : antreanPoliAnakUmum;
            case GIGI -> jenis == JenisPasien.BPJS ? antreanPoliGigiBPJS : antreanPoliGigiUmum;
            default   -> null;
        };
    }

    private int posisiDalamAntrian(Pasien pasien) {
        QueueLinkedList<Pasien> q = pilihQueue(pasien.getPoli(), pasien.getJenisPasien());
        if (q == null) return -1;
        int[] pos = {0};
        q.forEach(p -> { if (p.getNomorAntrian().equals(pasien.getNomorAntrian())) pos[0]++; });
        return q.getSize(); // posisi = ekor (baru masuk)
    }

    public DaftarDinamis<Pasien>  getRuangAktifIGD()       { return ruangAktifIGD; }
    public PriorityQueueHeap      getAntreanPrioritasIGD()  { return antreanPrioritasIGD; }
    public QueueLinkedList<Pasien> getAntreanPoliUmumBPJS() { return antreanPoliUmumBPJS; }
    public QueueLinkedList<Pasien> getAntreanPoliUmumUmum() { return antreanPoliUmumUmum; }
    public QueueLinkedList<Pasien> getAntreanPoliAnakBPJS() { return antreanPoliAnakBPJS; }
    public QueueLinkedList<Pasien> getAntreanPoliAnakUmum() { return antreanPoliAnakUmum; }
    public QueueLinkedList<Pasien> getAntreanPoliGigiBPJS() { return antreanPoliGigiBPJS; }
    public QueueLinkedList<Pasien> getAntreanPoliGigiUmum() { return antreanPoliGigiUmum; }
    public DaftarDinamis<Pasien>  getRiwayatSelesai()       { return riwayatSelesai; }

    public static void garis(char c, int n) {
        System.out.println("  " + String.valueOf(c).repeat(n));
    }
}
