public class Book {
    private int id;
    private String title;
    private String author;
    private String publisher;
    private int totalChapters;
    private int lastReadChapter;

    public Book(int id, String title, String author, String publisher,
                int totalChapters, int lastReadChapter) {
        this.id = id;
        this.title = clean(title);
        this.author = clean(author);
        this.publisher = clean(publisher);
        this.totalChapters = Math.max(0, totalChapters);
        setLastReadChapter(lastReadChapter);
    }

    // ---------- Getter ----------
    public int getId()              { return id; }
    public String getTitle()        { return title; }
    public String getAuthor()       { return author; }
    public String getPublisher()    { return publisher; }
    public int getTotalChapters()   { return totalChapters; }
    public int getLastReadChapter() { return lastReadChapter; }

    // ---------- Setter ----------
    public void setTitle(String title)         { this.title = clean(title); }
    public void setAuthor(String author)       { this.author = clean(author); }
    public void setPublisher(String publisher) { this.publisher = clean(publisher); }

    public void setTotalChapters(int totalChapters) {
        this.totalChapters = Math.max(0, totalChapters);
        // pastikan chapter terakhir dibaca tidak melebihi total
        if (lastReadChapter > this.totalChapters) {
            lastReadChapter = this.totalChapters;
        }
    }

    public void setLastReadChapter(int chapter) {
        if (chapter < 0) chapter = 0;
        if (chapter > totalChapters) chapter = totalChapters;
        this.lastReadChapter = chapter;
    }

    // ---------- Format file TXT ----------
    /** Format: id|title|author|publisher|totalChapters|lastReadChapter */
    public String toFileString() {
        return id + "|" + title + "|" + author + "|" + publisher + "|"
                + totalChapters + "|" + lastReadChapter;
    }

    /** Mengubah satu baris TXT menjadi objek Book. Mengembalikan null jika format salah. */
    public static Book fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = line.split("\\|", -1);
        if (p.length < 6) return null;
        try {
            return new Book(
                    Integer.parseInt(p[0].trim()),
                    p[1], p[2], p[3],
                    Integer.parseInt(p[4].trim()),
                    Integer.parseInt(p[5].trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Karakter '|' dan baris baru dibuang agar tidak merusak format file. */
    private static String clean(String s) {
        if (s == null) return "";
        return s.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }

    @Override
    public String toString() {
        return title + "  (" + lastReadChapter + "/" + totalChapters + ")";
    }
}