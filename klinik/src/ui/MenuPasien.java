package ui;

import layanan.SistemKlinik;
import model.*;

import java.util.Scanner;

/**
 * Menu interaktif untuk pengguna bertipe PASIEN.
 */
public class MenuPasien {

    private final SistemKlinik sistem;
    private final Scanner      sc;

    public MenuPasien(SistemKlinik sistem, Scanner sc) {
        this.sistem = sistem;
        this.sc     = sc;
    }

    public void jalankan() {
        boolean lanjut = true;
        while (lanjut) {
            System.out.println();
            SistemKlinik.garis('─', 50);
            System.out.println("  MENU PASIEN");
            SistemKlinik.garis('─', 50);
            System.out.println("  1. Daftarkan diri ke antrian");
            System.out.println("  2. Lihat riwayat antrian saya");
            System.out.println("  3. Lihat antrian yang sedang berlangsung");
            System.out.println("  0. Kembali ke menu utama");
            SistemKlinik.garis('─', 50);

            int pilih = bacaInt("  Pilih: ");
            switch (pilih) {
                case 1 -> menuDaftar();
                case 2 -> menuRiwayatPasien();
                case 3 -> sistem.tampilkanSemuaAntrian();
                case 0 -> lanjut = false;
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
    }

    // ── Pendaftaran ──────────────────────────────────────────────────────────

    private void menuDaftar() {
        System.out.println();
        SistemKlinik.garis('─', 50);
        System.out.println("  PENDAFTARAN PASIEN");
        SistemKlinik.garis('─', 50);

        String nama = bacaString("  Nama lengkap       : ");

        System.out.println();
        System.out.println("  Pilih poli / jalur:");
        System.out.println("  1. IGD / Darurat");
        System.out.println("  2. Poli Umum");
        System.out.println("  3. Poli KIA / Anak");
        System.out.println("  4. Poli Gigi");
        int pilihPoli = bacaInt("  Pilih              : ");

        JenisPoli poli = switch (pilihPoli) {
            case 1 -> JenisPoli.IGD;
            case 2 -> JenisPoli.UMUM;
            case 3 -> JenisPoli.ANAK;
            case 4 -> JenisPoli.GIGI;
            default -> null;
        };

        if (poli == null) {
            System.out.println("  [!] Pilihan tidak valid, pendaftaran dibatalkan.");
            return;
        }

        if (poli == JenisPoli.IGD) {
            daftarIGD(nama);
        } else {
            daftarPoli(nama, poli);
        }
    }

    private void daftarIGD(String nama) {
        System.out.println();
        System.out.println("  Pilih kondisi pasien:");
        KondisiIGD[] kondisiList = KondisiIGD.values();
        for (int i = 0; i < kondisiList.length; i++) {
            System.out.printf("  %2d. %s%n", i + 1, kondisiList[i]);
        }
        int pilih = bacaInt("  Pilih kondisi      : ");
        if (pilih < 1 || pilih > kondisiList.length) {
            System.out.println("  [!] Pilihan tidak valid.");
            return;
        }
        KondisiIGD kondisi = kondisiList[pilih - 1];
        System.out.println();
        System.out.println("  " + sistem.daftarIGD(nama, kondisi));
    }

    private void daftarPoli(String nama, JenisPoli poli) {
        System.out.println();
        System.out.println("  Jenis pasien:");
        System.out.println("  1. BPJS");
        System.out.println("  2. Umum");
        int pilih = bacaInt("  Pilih              : ");
        JenisPasien jenis = switch (pilih) {
            case 1 -> JenisPasien.BPJS;
            case 2 -> JenisPasien.UMUM;
            default -> null;
        };
        if (jenis == null) {
            System.out.println("  [!] Pilihan tidak valid.");
            return;
        }
        System.out.println();
        System.out.println("  " + sistem.daftarPoli(nama, jenis, poli));
    }

    // ── Riwayat pasien sendiri ───────────────────────────────────────────────

    private void menuRiwayatPasien() {
        String nama = bacaString("  Masukkan nama Anda : ");
        sistem.tampilkanRiwayatPasien(nama);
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
