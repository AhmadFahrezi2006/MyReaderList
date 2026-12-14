import java.util.Arrays;

public class LibrarySystem {

    public static final String DEFAULT_CATEGORY = "All";

    /** Satu kategori: hanya menyimpan ID buku dalam array yang bisa membesar. */
    public static class Category {
        private String name;
        private int[] ids = new int[10];
        private int count = 0;

        public Category(String name) { this.name = name; }

        public String getName() { return name; }
        public int size()       { return count; }

        public boolean contains(int id) {
            for (int i = 0; i < count; i++) {
                if (ids[i] == id) return true;
            }
            return false;
        }

        public void add(int id) {
            if (contains(id)) return;
            if (count == ids.length) {
                ids = Arrays.copyOf(ids, count * 2);
            }
            ids[count++] = id;
        }

        public boolean remove(int id) {
            int idx = -1;
            for (int i = 0; i < count; i++) {
                if (ids[i] == id) { idx = i; break; }
            }
            if (idx == -1) return false;
            for (int i = idx; i < count - 1; i++) {
                ids[i] = ids[i + 1];
            }
            count--;
            return true;
        }

        public int[] toIdArray() { return Arrays.copyOf(ids, count); }
    }

    private BookLinkedList books;
    private Category[] categories = new Category[8];
    private int categoryCount = 0;
    private HistoryManager history;
    private FileManager fileManager;

    public LibrarySystem() {
        fileManager = new FileManager();
        fileManager.ensureFilesExist();

        books = fileManager.loadBooks();
        history = fileManager.loadHistory();

        loadCategories();
        syncData();
        saveAll();
    }

    // ---------- Inisialisasi ----------
    private void loadCategories() {
        appendCategory(new Category(DEFAULT_CATEGORY));   // All selalu pertama

        FileManager.CategoryData[] data = fileManager.loadCategories();
        for (FileManager.CategoryData d : data) {
            if (d.name.equalsIgnoreCase(DEFAULT_CATEGORY)) continue;
            if (findCategory(d.name) != null) continue;

            Category c = new Category(d.name);
            for (int id : d.bookIds) {
                if (books.findById(id) != null) c.add(id);
            }
            appendCategory(c);
        }
    }

    private void syncData() {
        Category all = categories[0];
        for (Book b : books.toArray()) {
            all.add(b.getId());
        }
        for (int id : history.toArrayOldestFirst()) {
            if (books.findById(id) == null) history.remove(id);
        }
    }

    private void appendCategory(Category c) {
        if (categoryCount == categories.length) {
            categories = Arrays.copyOf(categories, categoryCount * 2);
        }
        categories[categoryCount++] = c;
    }

    private Category findCategory(String name) {
        if (name == null) return null;
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].getName().equalsIgnoreCase(name.trim())) return categories[i];
        }
        return null;
    }

    // ---------- Kategori ----------
    public boolean createCategory(String name) {
        if (name == null) return false;
        name = name.replace("|", " ").replace(",", " ").trim();
        if (name.isEmpty()) return false;
        if (findCategory(name) != null) return false;

        appendCategory(new Category(name));
        saveAll();
        return true;
    }

    public boolean deleteCategory(String name) {
        if (name == null || name.equalsIgnoreCase(DEFAULT_CATEGORY)) return false;

        int idx = -1;
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].getName().equalsIgnoreCase(name.trim())) { idx = i; break; }
        }
        if (idx == -1) return false;

        for (int i = idx; i < categoryCount - 1; i++) {
            categories[i] = categories[i + 1];
        }
        categories[--categoryCount] = null;
        saveAll();
        return true;
    }

    public String[] getCategoryNames() {
        String[] names = new String[categoryCount];
        for (int i = 0; i < categoryCount; i++) names[i] = categories[i].getName();
        return names;
    }

    public String[] getCategoriesOfBook(int bookId) {
        String[] temp = new String[categoryCount];
        int n = 0;
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].contains(bookId)) temp[n++] = categories[i].getName();
        }
        return Arrays.copyOf(temp, n);
    }

    // ---------- Buku ----------
    public Book addBook(String title, String author, String publisher,
                        int totalChapters, int lastReadChapter, String[] categoryNames) {
        if (title == null || title.trim().isEmpty()) return null;

        Book book = new Book(books.generateNextId(), title, author, publisher,
                totalChapters, lastReadChapter);
        books.addLast(book);
        categories[0].add(book.getId());

        if (categoryNames != null) {
            for (String name : categoryNames) {
                Category c = findCategory(name);
                if (c != null) c.add(book.getId());
            }
        }
        saveAll();
        return book;
    }

    public boolean updateBook(int id, String title, String author,
                              String publisher, int totalChapters) {
        Book b = books.findById(id);
        if (b == null || title == null || title.trim().isEmpty()) return false;

        b.setTitle(title);
        b.setAuthor(author);
        b.setPublisher(publisher);
        b.setTotalChapters(totalChapters);
        saveAll();
        return true;
    }

    public void setBookCategories(int id, String[] categoryNames) {
        if (books.findById(id) == null) return;

        for (int i = 1; i < categoryCount; i++) {   // lewati All
            boolean selected = false;
            if (categoryNames != null) {
                for (String n : categoryNames) {
                    if (categories[i].getName().equalsIgnoreCase(n)) { selected = true; break; }
                }
            }
            if (selected) categories[i].add(id);
            else          categories[i].remove(id);
        }
        saveAll();
    }

    public boolean addBookToCategory(int id, String categoryName) {
        Category c = findCategory(categoryName);
        if (c == null || books.findById(id) == null) return false;
        c.add(id);
        saveAll();
        return true;
    }

    /** Kategori biasa: lepas saja. Kategori All: hapus permanen. */
    public boolean removeBookFromCategory(int id, String categoryName) {
        Category c = findCategory(categoryName);
        if (c == null) return false;

        if (c == categories[0]) {
            return deleteBookCompletely(id);
        }
        boolean removed = c.remove(id);
        if (removed) saveAll();
        return removed;
    }

    public boolean deleteBookCompletely(int id) {
        if (!books.removeById(id)) return false;
        for (int i = 0; i < categoryCount; i++) {
            categories[i].remove(id);
        }
        history.remove(id);
        saveAll();
        return true;
    }

    public Book getBook(int id) { return books.findById(id); }

    public Book[] getBooksInCategory(String categoryName) {
        Category c = findCategory(categoryName);
        if (c == null) return new Book[0];

        int[] ids = c.toIdArray();
        Book[] temp = new Book[ids.length];
        int n = 0;
        for (int id : ids) {
            Book b = books.findById(id);
            if (b != null) temp[n++] = b;
        }
        return Arrays.copyOf(temp, n);
    }

    // ---------- Progres & riwayat ----------
    public boolean updateProgress(int id, int chapter) {
        Book b = books.findById(id);
        if (b == null) return false;

        b.setLastReadChapter(chapter);
        history.push(id);
        saveAll();
        return true;
    }

    public Book[] getHistoryBooks() {
        int[] ids = history.toArrayNewestFirst();
        Book[] temp = new Book[ids.length];
        int n = 0;
        for (int id : ids) {
            Book b = books.findById(id);
            if (b != null) temp[n++] = b;
        }
        return Arrays.copyOf(temp, n);
    }

    // ---------- Penyimpanan ----------
    private void saveAll() {
        fileManager.saveBooks(books);

        FileManager.CategoryData[] data = new FileManager.CategoryData[categoryCount];
        for (int i = 0; i < categoryCount; i++) {
            data[i] = new FileManager.CategoryData(
                    categories[i].getName(), categories[i].toIdArray());
        }
        fileManager.saveCategories(data);
        fileManager.saveHistory(history);
    }
}