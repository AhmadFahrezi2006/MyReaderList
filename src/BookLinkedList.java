public class BookLinkedList {

    // Node sebagai nested class agar jumlah file .java tetap 6
    private static class Node {
        Book data;
        Node next;
        Node(Book data) { this.data = data; }
    }

    private Node head;
    private Node tail;
    private int size;

    /** Menambah buku di akhir list. */
    public void addLast(Book book) {
        Node node = new Node(book);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Mencari buku berdasarkan ID. Mengembalikan null jika tidak ada. */
    public Book findById(int id) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.getId() == id) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    /** Menghapus buku berdasarkan ID. Mengembalikan true jika berhasil. */
    public boolean removeById(int id) {
        Node prev = null;
        Node cur = head;
        while (cur != null) {
            if (cur.data.getId() == id) {
                if (prev == null) head = cur.next;   // hapus head
                else prev.next = cur.next;
                if (cur == tail) tail = prev;        // hapus tail
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    /** Menghasilkan ID baru yang unik (ID terbesar + 1). */
    public int generateNextId() {
        int max = 0;
        Node cur = head;
        while (cur != null) {
            if (cur.data.getId() > max) max = cur.data.getId();
            cur = cur.next;
        }
        return max + 1;
    }

    /** Mengubah isi list menjadi array (berguna untuk ditampilkan di GUI). */
    public Book[] toArray() {
        Book[] arr = new Book[size];
        Node cur = head;
        int i = 0;
        while (cur != null) {
            arr[i++] = cur.data;
            cur = cur.next;
        }
        return arr;
    }

    public int size()        { return size; }
    public boolean isEmpty() { return size == 0; }

    public void clear() {
        head = tail = null;
        size = 0;
    }
}
