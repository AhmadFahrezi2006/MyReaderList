package com.mycompany.projectuas;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class TampilanMyReaderList extends JFrame {
    static class Buku {
        String id, judul, kategori, bab;
        boolean selesai;

        Buku(String id, String judul, String kategori, String bab, boolean selesai) {
            this.id = id;
            this.judul = judul;
            this.kategori = kategori;
            this.bab = bab;
            this.selesai = selesai;
        }

        public String toString() {
            return id + " | " + judul + " | " + kategori + " | Bab " + bab
                    + " | " + (selesai ? "Selesai" : "Belum selesai");
        }
    }

    static class Simpul {
        Buku data;
        Simpul berikut;

        Simpul(Buku data) {
            this.data = data;
        }
    }

    static class DaftarBuku {
        Simpul kepala;

        void tambah(Buku buku) {
            Simpul baru = new Simpul(buku);
            if (kepala == null) {
                kepala = baru;
            } else {
                Simpul bantu = kepala;
                while (bantu.berikut != null) bantu = bantu.berikut;
                bantu.berikut = baru;
            }
        }

        Buku cari(String kata) {
            Simpul bantu = kepala;
            while (bantu != null) {
                if (bantu.data.id.equalsIgnoreCase(kata)
                        || bantu.data.judul.equalsIgnoreCase(kata)) return bantu.data;
                bantu = bantu.berikut;
            }
            return null;
        }

        boolean hapus(String id) {
            if (kepala == null) return false;
            if (kepala.data.id.equalsIgnoreCase(id)) {
                kepala = kepala.berikut;
                return true;
            }
            Simpul bantu = kepala;
            while (bantu.berikut != null) {
                if (bantu.berikut.data.id.equalsIgnoreCase(id)) {
                    bantu.berikut = bantu.berikut.berikut;
                    return true;
                }
                bantu = bantu.berikut;
            }
            return false;
        }

        void urutkan() {
            for (Simpul a = kepala; a != null; a = a.berikut) {
                for (Simpul b = a.berikut; b != null; b = b.berikut) {
                    if (a.data.judul.compareToIgnoreCase(b.data.judul) > 0) {
                        Buku sementara = a.data;
                        a.data = b.data;
                        b.data = sementara;
                    }
                }
            }
        }

        String tampilkan() {
            String hasil = "";
            Simpul bantu = kepala;
            while (bantu != null) {
                hasil += bantu.data + "\n";
                bantu = bantu.berikut;
            }
            return hasil.isEmpty() ? "Belum ada buku." : hasil;
        }
    }

    static class Riwayat {
        String[] data = new String[10];
        int atas = -1;

        void tambah(String judul) {
            if (atas == 9) {
                for (int i = 0; i < 9; i++) data[i] = data[i + 1];
                atas--;
            }
            data[++atas] = judul;
        }

        String tampilkan() {
            String hasil = "";
            for (int i = atas; i >= 0; i--) hasil += data[i] + "\n";
            return hasil.isEmpty() ? "Riwayat masih kosong." : hasil;
        }
    }

    DaftarBuku daftar = new DaftarBuku();
    Riwayat riwayat = new Riwayat();
    String[] kategori = new String[50];
    int jumlahKategori = 0;

    JTextField id = new JTextField();
    JTextField judul = new JTextField();
    JTextField jenis = new JTextField();
    JTextField bab = new JTextField();
    JTextArea area = new JTextArea();
