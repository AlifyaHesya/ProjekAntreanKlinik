import java.util.InputMismatchException;
import java.util.Scanner;
import layanan.SistemKlinik;
import ui.MenuPasien;
import ui.MenuPetugas;

/**
 * Entry point program Sistem Antrian Klinik.
 *
 * Struktur data yang diimplementasikan secara manual (tanpa java.util.*):
 *   - QueueLinkedList  → Queue FIFO berbasis Linked List
 *   - PriorityQueueHeap → Priority Queue berbasis Min-Heap
 *   - DaftarDinamis    → ArrayList berbasis array dinamis
 */
public class Main {

    public static void main(String[] args) {
        Scanner      sc     = new Scanner(System.in);
        SistemKlinik sistem = new SistemKlinik();

        boolean jalan = true;
        while (jalan) {
            System.out.println();
            SistemKlinik.garis('═', 50);
            System.out.println("  SISTEM ANTRIAN KLINIK SEHAT SEJAHTERA");
            SistemKlinik.garis('═', 50);
            System.out.println("  Anda masuk sebagai:");
            System.out.println("  1. Pasien");
            System.out.println("  2. Petugas");
            System.out.println("  0. Keluar");
            SistemKlinik.garis('─', 50);

            int pilih = bacaInt(sc, "  Pilih: ");
            switch (pilih) {
                case 1 -> new MenuPasien(sistem, sc).jalankan();
                case 2 -> new MenuPetugas(sistem, sc).jalankan();
                case 0 -> {
                    System.out.println();
                    System.out.println("  Terima kasih. Program selesai.");
                    System.out.println();
                    jalan = false;
                }
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
        sc.close();
    }


    static int bacaInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = sc.nextInt();
                sc.nextLine();
                return v;
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [!] Masukkan angka yang valid.");
            }
        }
    }
}
