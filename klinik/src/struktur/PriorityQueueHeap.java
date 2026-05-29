package struktur;

import model.Pasien;

/**
 * Priority Queue berbasis Min-Heap untuk Antrean_Prioritas_IGD.
 * Pasien dengan nilai priority lebih kecil (Merah < Kuning < Hijau)
 * berada di posisi teratas (dilayani lebih dulu).
 * Jika priority sama, yang mendaftar lebih dahulu (urutan masuk) diprioritaskan.
 */
public class PriorityQueueHeap {

    private static final int KAPASITAS_AWAL = 15;

    // Setiap entry menyimpan pasien + urutan kedatangan (untuk tie-breaking)
    private static class Entry implements Comparable<Entry> {
        Pasien pasien;
        int    urutan;   // semakin kecil = datang lebih dulu

        Entry(Pasien pasien, int urutan) {
            this.pasien  = pasien;
            this.urutan  = urutan;
        }

        @Override
        public int compareTo(Entry lain) {
            int priKita  = this.pasien.getKondisiIGD().priority;
            int priLain  = lain.pasien.getKondisiIGD().priority;
            if (priKita != priLain) return Integer.compare(priKita, priLain);
            return Integer.compare(this.urutan, lain.urutan); // FIFO dalam kelompok
        }
    }

    private Entry[] heap;
    private int     size;
    private int     counter;   // urutan kedatangan global

    @SuppressWarnings("unchecked")
    public PriorityQueueHeap() {
        heap    = new Entry[KAPASITAS_AWAL];
        size    = 0;
        counter = 0;
    }

    // ── Operasi utama ────────────────────────────────────────────────────────

    public void enqueue(Pasien pasien) {
        if (size >= heap.length) perbesar();
        heap[size] = new Entry(pasien, counter++);
        naik(size);
        size++;
    }

    public Pasien dequeue() {
        if (isEmpty()) return null;
        Pasien hasil = heap[0].pasien;
        heap[0]      = heap[--size];
        heap[size]   = null;
        if (!isEmpty()) turun(0);
        return hasil;
    }

    public Pasien peek() {
        return isEmpty() ? null : heap[0].pasien;
    }

    public boolean isEmpty() { return size == 0; }
    public int     getSize() { return size; }

    // ── Tampilkan isi antrian (tidak mengubah heap) ──────────────────────────
    public void tampilkanIsi() {
        if (isEmpty()) {
            System.out.println("    (kosong)");
            return;
        }
        // Salin dan urutkan untuk tampilan saja
        Entry[] salinan = new Entry[size];
        System.arraycopy(heap, 0, salinan, 0, size);
        java.util.Arrays.sort(salinan);
        int no = 1;
        for (Entry e : salinan) {
            Pasien p = e.pasien;
            System.out.printf("    %d. %-10s %-22s %s%n",
                    no++,
                    p.getNomorAntrian(),
                    p.getNama(),
                    p.getKondisiIGD());
        }
    }

    // ── Heap helper ──────────────────────────────────────────────────────────

    private void naik(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap[i].compareTo(heap[parent]) < 0) {
                tukar(i, parent);
                i = parent;
            } else break;
        }
    }

    private void turun(int i) {
        while (true) {
            int kiri   = 2 * i + 1;
            int kanan  = 2 * i + 2;
            int terkecil = i;
            if (kiri  < size && heap[kiri].compareTo(heap[terkecil])  < 0) terkecil = kiri;
            if (kanan < size && heap[kanan].compareTo(heap[terkecil]) < 0) terkecil = kanan;
            if (terkecil == i) break;
            tukar(i, terkecil);
            i = terkecil;
        }
    }

    private void tukar(int a, int b) {
        Entry tmp = heap[a];
        heap[a]   = heap[b];
        heap[b]   = tmp;
    }

    @SuppressWarnings("unchecked")
    private void perbesar() {
        Entry[] baru = new Entry[heap.length * 2];
        System.arraycopy(heap, 0, baru, 0, heap.length);
        heap = baru;
    }
}
