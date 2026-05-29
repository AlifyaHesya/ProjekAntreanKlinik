package ui;

import layanan.SistemKlinik;
import model.*;

import java.util.Scanner;

/**
 * Menu interaktif untuk pengguna bertipe PETUGAS.
 */
public class MenuPetugas {

    private final SistemKlinik sistem;
    private final Scanner      sc;

    public MenuPetugas(SistemKlinik sistem, Scanner sc) {
        this.sistem = sistem;
        this.sc     = sc;
    }

    public void jalankan() {
        boolean lanjut = true;
        while (lanjut) {
            System.out.println();
            SistemKlinik.garis('─', 56);
            System.out.println("  MENU PETUGAS");
            SistemKlinik.garis('─', 56);
            System.out.println("  1. Lihat seluruh antrian berlangsung");
            System.out.println("  2. Panggil / selesaikan pasien (IGD)");
            System.out.println("  3. Panggil pasien poli");
            System.out.println("  4. Lihat riwayat semua pasien");
            System.out.println("  0. Kembali ke menu utama");
            SistemKlinik.garis('─', 56);

            int pilih = bacaInt("  Pilih: ");
            switch (pilih) {
                case 1 -> sistem.tampilkanSemuaAntrian();
                case 2 -> menuSelesaikanIGD();
                case 3 -> menuPanggilPoli();
                case 4 -> sistem.tampilkanRiwayatSemua();
                case 0 -> lanjut = false;
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
    }

    // ── Selesaikan pasien IGD ────────────────────────────────────────────────

    private void menuSelesaikanIGD() {
        System.out.println();
        SistemKlinik.garis('─', 56);
        System.out.println("  SELESAIKAN PASIEN IGD");
        SistemKlinik.garis('─', 56);

        // Tampilkan isi ruang aktif dulu sebagai referensi
        System.out.printf("  Ruang Aktif IGD (%d/15):%n", sistem.getRuangAktifIGD().getSize());
        if (sistem.getRuangAktifIGD().isEmpty()) {
            System.out.println("    (kosong)");
            return;
        }
        int[] no = {1};
        sistem.getRuangAktifIGD().forEach(p ->
            System.out.printf("    %d. %-10s %s  [%s]%n",
                    no[0]++, p.getNomorAntrian(), p.getNama(), p.getKondisiIGD()));

        String nomor = bacaString("  Masukkan nomor antrian pasien yg selesai: ");
        System.out.println();
        System.out.println("  " + sistem.selesaikanIGD(nomor));
    }

    // ── Panggil pasien poli ──────────────────────────────────────────────────

    private void menuPanggilPoli() {
        System.out.println();
        SistemKlinik.garis('─', 56);
        System.out.println("  PANGGIL PASIEN POLI");
        SistemKlinik.garis('─', 56);

        System.out.println("  Pilih poli:");
        System.out.println("  1. Poli Umum");
        System.out.println("  2. Poli KIA / Anak");
        System.out.println("  3. Poli Gigi");
        int p = bacaInt("  Pilih poli    : ");

        JenisPoli poli = switch (p) {
            case 1 -> JenisPoli.UMUM;
            case 2 -> JenisPoli.ANAK;
            case 3 -> JenisPoli.GIGI;
            default -> null;
        };
        if (poli == null) { System.out.println("  [!] Pilihan tidak valid."); return; }

        System.out.println();
        System.out.println("  Pilih jenis pasien:");
        System.out.println("  1. BPJS");
        System.out.println("  2. Umum");
        int j = bacaInt("  Pilih jenis   : ");

        JenisPasien jenis = switch (j) {
            case 1 -> JenisPasien.BPJS;
            case 2 -> JenisPasien.UMUM;
            default -> null;
        };
        if (jenis == null) { System.out.println("  [!] Pilihan tidak valid."); return; }

        System.out.println();
        System.out.println("  " + sistem.panggilPoli(poli, jenis));
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = sc.nextInt();
                sc.nextLine();
                return v;
            } catch (java.util.InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [!] Masukkan angka yang valid.");
            }
        }
    }

    private String bacaString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
