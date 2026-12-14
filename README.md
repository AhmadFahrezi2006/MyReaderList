# MyReaderList

Aplikasi pengelolaan koleksi komik dan novel berbasis Java dengan tampilan GUI sederhana. Program ini menerapkan tiga struktur data yang dibuat manual (tanpa `java.util.LinkedList` atau `java.util.Stack`): **Linked List**, **Array**, dan **Stack**. Data disimpan permanen dalam file TXT dan dimuat kembali setiap program dijalankan.

## Fitur

- Menambah dan menghapus judul komik/novel (judul, author, publisher, jumlah chapter).
- Kategori bawaan `All` yang berisi seluruh judul, otomatis terpilih dan tidak bisa dilepas saat menambah buku.
- Membuat dan menghapus kategori sesuai keinginan. Satu judul bisa masuk ke banyak kategori.
- Pencatatan progres: total chapter dan chapter terakhir dibaca (dilengkapi progress bar).
- Riwayat 10 bacaan terakhir.
- Pencarian judul secara realtime, tidak membedakan huruf besar dan kecil.
- Penyimpanan otomatis ke file TXT setiap ada perubahan.

## Struktur Folder

```
MyReaderList/
├── src/
│   ├── Main.java            # GUI (Swing) dan titik masuk program
│   ├── Book.java            # Model data satu buku
│   ├── LibrarySystem.java   # Logika utama: kategori, buku, progres
│   ├── BookLinkedList.java  # Linked List koleksi buku
│   ├── HistoryManager.java  # Stack riwayat bacaan
│   └── FileManager.java     # Baca/tulis file TXT
├── data/
│   ├── books.txt
│   ├── categories.txt
│   └── history.txt
└── README.md
```

## Struktur Data yang Dipakai

| Struktur data | Class                    | Dipakai untuk                                          |
|---------------|--------------------------|--------------------------------------------------------|
| Linked List   | `BookLinkedList`         | Menyimpan seluruh data buku (satu kali per buku)       |
| Array         | `LibrarySystem.Category` | Daftar kategori dan daftar ID buku dalam tiap kategori |
| Stack         | `HistoryManager`         | Riwayat 10 bacaan terakhir (LIFO)                      |

### Konsep ID Unik

Setiap buku memiliki ID unik dan hanya disimpan sekali di Linked List. Kategori hanya menyimpan ID buku, bukan salinan datanya.

Contoh: buku *Solo Leveling* dimasukkan ke `All`, `Manhwa`, `Favorite`, dan `Completed`. Datanya tetap satu, hanya ID-nya yang tercatat di empat kategori. Saat info atau progres buku diubah, semua kategori otomatis ikut berubah.

### Aturan Penghapusan

- Hapus dari kategori biasa: buku hanya dilepas dari kategori itu dan tetap ada di `All`.
- Hapus dari `All`: buku dihapus permanen dari koleksi, semua kategori, dan riwayat.
- Kategori `All` tidak bisa dihapus.

## Cara Menjalankan

Persyaratan: JDK 8 atau lebih baru.

Jalankan dari folder yang berisi `src/` dan `data/` (folder `MyReaderList`), bukan dari dalam `src`.

```
cd MyReaderList
javac -d out src\Main.java src\Book.java src\BookLinkedList.java src\HistoryManager.java src\FileManager.java src\LibrarySystem.java
java -cp out Main
```

Di Mac/Linux atau CMD, cukup:

```
javac -d out src/*.java
java -cp out Main
```

> Catatan PowerShell: wildcard `src/*.java` bisa gagal. Gunakan `src\*.java` atau sebutkan file satu per satu seperti di atas.

Program membaca folder `data/` relatif terhadap lokasi dijalankan. Jika dijalankan dari folder lain, program membuat folder `data/` baru yang kosong.

## Cara Pemakaian

1. **Kategori**: klik `+ Kategori` untuk membuat kategori baru. Klik nama kategori di panel kiri untuk melihat isinya.
2. **Tambah buku**: klik `Tambah`, isi data, lalu pilih satu atau lebih kategori. `All` otomatis tercentang dan terkunci.
3. **Edit buku**: pilih buku, klik `Edit`. Perubahan berlaku di semua kategori.
4. **Update chapter**: pilih buku lalu klik `Update Chapter`, atau klik dua kali pada buku atau item riwayat. Buku otomatis masuk ke riwayat.
5. **Cari**: ketik di kolom `Cari judul`. Klik `X` untuk menghapus pencarian.
6. **Hapus**: pilih buku lalu klik `Hapus`. Perilakunya mengikuti aturan penghapusan di atas.

## Format File Data

**`books.txt`**: satu buku per baris
```
id|judul|author|publisher|totalChapter|chapterDibaca
1|Solo Leveling|Chugong|D&C Media|200|60
```

**`categories.txt`**: nama kategori dan daftar ID buku
```
All|1,2
Manhwa|1
Kosong|
```

**`history.txt`**: satu ID per baris, terlama di atas dan terbaru di bawah
```
2
1
```

Karakter `|` pada judul, author, atau publisher otomatis diganti `/`. Pada nama kategori, `|` dan `,` diganti spasi, supaya format file tidak rusak.

## Alur Program

```
Main (GUI)
   ↓
LibrarySystem ──→ BookLinkedList  (data buku)
   │          ──→ Category[]       (ID per kategori)
   │          ──→ HistoryManager   (riwayat)
   ↓ setiap perubahan
FileManager ──→ books.txt, categories.txt, history.txt
```

## Keterbatasan

- Pencarian buku berdasarkan ID di Linked List bersifat linear (O(n)), sehingga untuk puluhan ribu data akan melambat.
- Pencarian hanya mencakup judul, belum author atau publisher.
- Riwayat dibatasi 10 buku. Entri yang paling lama dibuang saat penuh.