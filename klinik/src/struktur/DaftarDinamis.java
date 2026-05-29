package struktur;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * List dinamis generik berbasis array.
 * Dipakai untuk Ruang_Aktif_IGD (maks 15 slot) dan Riwayat_Selesai.
 */
public class DaftarDinamis<T> {

    private Object[] data;
    private int      size;
    private final int kapasitasMaks; // 0 = tidak terbatas

    public DaftarDinamis(int kapasitasMaks) {
        int init          = (kapasitasMaks > 0) ? kapasitasMaks : 16;
        this.data         = new Object[init];
        this.size         = 0;
        this.kapasitasMaks = kapasitasMaks;
    }

    /** Tambah elemen; kembalikan false jika sudah penuh */
    public boolean tambah(T item) {
        if (kapasitasMaks > 0 && size >= kapasitasMaks) return false;
        if (size >= data.length) perbesar();
        data[size++] = item;
        return true;
    }

    /** Hapus elemen pertama yang memenuhi predikat; kembalikan elemen itu atau null */
    @SuppressWarnings("unchecked")
    public T hapus(Predicate<T> kondisi) {
        for (int i = 0; i < size; i++) {
            T item = (T) data[i];
            if (kondisi.test(item)) {
                // geser kiri
                System.arraycopy(data, i + 1, data, i, size - i - 1);
                data[--size] = null;
                return item;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public T get(int i) { return (T) data[i]; }

    /** Iterasi tanpa mengubah list */
    @SuppressWarnings("unchecked")
    public void forEach(Consumer<T> aksi) {
        for (int i = 0; i < size; i++) aksi.accept((T) data[i]);
    }

    public boolean penuh()   { return kapasitasMaks > 0 && size >= kapasitasMaks; }
    public boolean isEmpty() { return size == 0; }
    public int     getSize() { return size; }
    public int     getKapasitasMaks() { return kapasitasMaks; }

    private void perbesar() {
        Object[] baru = new Object[data.length * 2];
        System.arraycopy(data, 0, baru, 0, data.length);
        data = baru;
    }
}
