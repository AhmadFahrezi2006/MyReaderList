import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class MyReaderList extends JFrame {

    // ===================== MODEL =====================
    static class Book {
        String id, title, category;
        int chapter;
        Book(String id, String title, String category, int chapter) {
            this.id = id; this.title = title; this.category = category; this.chapter = chapter;
        }
    }

    // ---------- Linked List (daftar komik/novel) ----------
    static class Node {
        Book data; Node next;
        Node(Book d) { data = d; }
    }

    static class BookList {
        Node head;

        // Insertion
        void insert(Book b) {
            Node n = new Node(b);
            if (head == null) { head = n; return; }
            Node c = head;
            while (c.next != null) c = c.next;
            c.next = n;
        }

        // Deletion
        boolean delete(String id) {
            if (head == null) return false;
            if (head.data.id.equals(id)) { head = head.next; return true; }
            Node c = head;
            while (c.next != null) {
                if (c.next.data.id.equals(id)) { c.next = c.next.next; return true; }
                c = c.next;
            }
            return false;
        }

        // Searching (ID persis atau judul mengandung kata kunci)
        Book search(String key) {
            for (Node c = head; c != null; c = c.next) {
                if (c.data.id.equalsIgnoreCase(key) ||
                    c.data.title.toLowerCase().contains(key.toLowerCase())) return c.data;
            }
            return null;
        }

        // Sorting berdasarkan judul (bubble sort, tukar isi node)
        void sortByTitle() {
            if (head == null) return;
            boolean swapped;
            do {
                swapped = false;
                for (Node c = head; c.next != null; c = c.next) {
                    if (c.data.title.compareToIgnoreCase(c.next.data.title) > 0) {
                        Book tmp = c.data; c.data = c.next.data; c.next.data = tmp;
                        swapped = true;
                    }
                }
            } while (swapped);
        }
    }
