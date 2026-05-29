package struktur;

import java.util.function.Consumer;

/**
 * Antrean FIFO generik berbasis Linked List.
 * Dipakai untuk: Antrean_Poli_Umum_BPJS, Antrean_Poli_Umum_Umum, dst.
 */
public class QueueLinkedList<T> {

    private Node<T> head;   // depan antrian (yang paling lama menunggu)
    private Node<T> tail;   // belakang antrian (yang baru masuk)
    private int     size;

    public QueueLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    /** Masuk antrian — tambah ke belakang */
    public void enqueue(T data) {
        Node<T> baru = new Node<>(data);
        if (tail == null) {
            head = baru;
            tail = baru;
        } else {
            tail.next = baru;
            tail      = baru;
        }
        size++;
    }

    /** Keluar antrian — ambil dari depan */
    public T dequeue() {
        if (isEmpty()) return null;
        T data = head.data;
        head   = head.next;
        if (head == null) tail = null;
        size--;
        return data;
    }

    /** Lihat terdepan tanpa mengeluarkan */
    public T peek() {
        return isEmpty() ? null : head.data;
    }

    /** Iterasi seluruh elemen tanpa mengubah antrian */
    public void forEach(Consumer<T> aksi) {
        Node<T> curr = head;
        while (curr != null) {
            aksi.accept(curr.data);
            curr = curr.next;
        }
    }

    public boolean isEmpty() { return size == 0; }
    public int     getSize() { return size; }
}
