import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FileManager {

    private static final String DATA_DIR = "data";
    private static final Path BOOKS_FILE      = Paths.get(DATA_DIR, "books.txt");
    private static final Path CATEGORIES_FILE = Paths.get(DATA_DIR, "categories.txt");
    private static final Path HISTORY_FILE    = Paths.get(DATA_DIR, "history.txt");

    /** Data satu kategori: nama + array ID buku. Nested class agar file tetap 6. */
    public static class CategoryData {
        public String name;
        public int[] bookIds;

        public CategoryData(String name, int[] bookIds) {
            this.name = name;
            this.bookIds = bookIds;
        }
    }

    /** Membuat folder dan file kosong jika belum ada. */
    public void ensureFilesExist() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            if (!Files.exists(BOOKS_FILE))      Files.createFile(BOOKS_FILE);
            if (!Files.exists(CATEGORIES_FILE)) Files.createFile(CATEGORIES_FILE);
            if (!Files.exists(HISTORY_FILE))    Files.createFile(HISTORY_FILE);
        } catch (IOException e) {
            System.err.println("Gagal menyiapkan file data: " + e.getMessage());
        }
    }

    // =====================================================
    //  BOOKS
    // =====================================================

    /** Memuat semua buku dari books.txt ke dalam BookLinkedList. */
    public BookLinkedList loadBooks() {
        BookLinkedList list = new BookLinkedList();
        for (String line : readLines(BOOKS_FILE)) {
            Book b = Book.fromFileString(line);
            if (b != null) list.addLast(b);
        }
        return list;
    }

    /** Menyimpan seluruh isi BookLinkedList ke books.txt. */
    public void saveBooks(BookLinkedList list) {
        Book[] books = list.toArray();
        String[] lines = new String[books.length];
        for (int i = 0; i < books.length; i++) {
            lines[i] = books[i].toFileString();
        }
        writeLines(BOOKS_FILE, lines);
    }

    // =====================================================
    //  CATEGORIES
    // =====================================================

    /** Memuat semua kategori dari categories.txt. */
    public CategoryData[] loadCategories() {
        String[] lines = readLines(CATEGORIES_FILE);
        CategoryData[] temp = new CategoryData[lines.length];
        int count = 0;

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            String[] parts = line.split("\\|", -1);
            String name = parts[0].trim();
            if (name.isEmpty()) continue;

            int[] ids = (parts.length > 1) ? parseIds(parts[1]) : new int[0];
            temp[count++] = new CategoryData(name, ids);
        }

        CategoryData[] result = new CategoryData[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /** Menyimpan semua kategori ke categories.txt. */
    public void saveCategories(CategoryData[] categories) {
        String[] lines = new String[categories.length];
        for (int i = 0; i < categories.length; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append(cleanName(categories[i].name)).append("|");
            int[] ids = categories[i].bookIds;
            for (int j = 0; j < ids.length; j++) {
                if (j > 0) sb.append(",");
                sb.append(ids[j]);
            }
            lines[i] = sb.toString();
        }
        writeLines(CATEGORIES_FILE, lines);
    }

    // =====================================================
    //  HISTORY
    // =====================================================

    /** Memuat riwayat ke HistoryManager (urutan file: terlama dulu). */
    public HistoryManager loadHistory() {
        HistoryManager history = new HistoryManager();
        for (String line : readLines(HISTORY_FILE)) {
            try {
                history.push(Integer.parseInt(line.trim()));
            } catch (NumberFormatException e) {
                // baris rusak dilewati
            }
        }
        return history;
    }

    /** Menyimpan riwayat ke history.txt (terlama dulu, terbaru paling bawah). */
    public void saveHistory(HistoryManager history) {
        int[] ids = history.toArrayOldestFirst();
        String[] lines = new String[ids.length];
        for (int i = 0; i < ids.length; i++) {
            lines[i] = String.valueOf(ids[i]);
        }
        writeLines(HISTORY_FILE, lines);
    }

    // =====================================================
    //  HELPER
    // =====================================================

    /** Mengubah "1,2,3" menjadi int[] {1,2,3}. Nilai yang rusak dilewati. */
    private int[] parseIds(String text) {
        if (text == null || text.trim().isEmpty()) return new int[0];

        String[] parts = text.split(",");
        int[] temp = new int[parts.length];
        int count = 0;
        for (String p : parts) {
            try {
                temp[count++] = Integer.parseInt(p.trim());
            } catch (NumberFormatException e) {
                // dilewati
            }
        }
        int[] result = new int[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /** Membuang karakter '|' , ',' dan baris baru dari nama kategori. */
    private String cleanName(String s) {
        if (s == null) return "";
        return s.replace("|", " ").replace(",", " ")
                .replace("\n", " ").replace("\r", " ").trim();
    }

    private String[] readLines(Path path) {
        try {
            if (!Files.exists(path)) return new String[0];
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            return lines.toArray(new String[0]);
        } catch (IOException e) {
            System.err.println("Gagal membaca " + path + ": " + e.getMessage());
            return new String[0];
        }
    }

    private void writeLines(Path path, String[] lines) {
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, java.util.Arrays.asList(lines), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Gagal menulis " + path + ": " + e.getMessage());
        }
    }
}