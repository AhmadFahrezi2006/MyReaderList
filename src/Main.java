import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Main extends JFrame {

    private final LibrarySystem lib = new LibrarySystem();

    private final DefaultListModel<String> catModel = new DefaultListModel<>();
    private final JList<String> catList = new JList<>(catModel);

    private final DefaultListModel<Book> bookModel = new DefaultListModel<>();
    private final JList<Book> bookList = new JList<>(bookModel);

    private final DefaultListModel<Book> historyModel = new DefaultListModel<>();
    private final JList<Book> historyList = new JList<>(historyModel);

    private final JLabel headerLabel = new JLabel(" ");
    private final JTextField searchField = new JTextField();
    private final JLabel detailLabel = new JLabel(" ");
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private boolean updating = false;

    public Main() {
        super("MyReaderList");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 560);
        setMinimumSize(new Dimension(800, 450));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(buildCategoryPanel(), BorderLayout.WEST);
        add(buildBookPanel(), BorderLayout.CENTER);
        add(buildHistoryPanel(), BorderLayout.EAST);

        refreshAll();
    }

    // ---------- Membangun panel ----------
    private JPanel buildCategoryPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setPreferredSize(new Dimension(170, 0));
        p.setBorder(BorderFactory.createTitledBorder("Kategori"));

        catList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) {
                refreshBooks();
                updateDetail();
            }
        });
        p.add(new JScrollPane(catList), BorderLayout.CENTER);

        JButton add = new JButton("+ Kategori");
        JButton del = new JButton("- Kategori");
        add.addActionListener(e -> onAddCategory());
        del.addActionListener(e -> onDeleteCategory());

        JPanel btns = new JPanel(new GridLayout(2, 1, 4, 4));
        btns.add(add);
        btns.add(del);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildBookPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));

        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 16f));

        // Kolom pencarian
        JButton clearBtn = new JButton("X");
        clearBtn.setToolTipText("Hapus pencarian");
        clearBtn.addActionListener(e -> searchField.setText(""));

        JPanel searchBar = new JPanel(new BorderLayout(4, 0));
        searchBar.add(new JLabel("Cari judul: "), BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(clearBtn, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { onSearchChanged(); }
            public void removeUpdate(DocumentEvent e)  { onSearchChanged(); }
            public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(headerLabel, BorderLayout.NORTH);
        top.add(searchBar, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        bookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookList.setCellRenderer(new BookRenderer());
        bookList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateDetail();
        });
        bookList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onUpdateProgress(bookList.getSelectedValue());
            }
        });
        p.add(new JScrollPane(bookList), BorderLayout.CENTER);

        // Tombol aksi
        JButton add = new JButton("Tambah");
        JButton edit = new JButton("Edit");
        JButton chapter = new JButton("Update Chapter");
        JButton del = new JButton("Hapus");
        add.addActionListener(e -> showBookDialog(null));
        edit.addActionListener(e -> {
            Book b = bookList.getSelectedValue();
            if (b == null) { info("Pilih buku terlebih dahulu."); return; }
            showBookDialog(b);
        });
        chapter.addActionListener(e -> onUpdateProgress(bookList.getSelectedValue()));
        del.addActionListener(e -> onDeleteBook());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.add(add);
        btns.add(edit);
        btns.add(chapter);
        btns.add(del);

        // Detail + progress bar
        progressBar.setStringPainted(true);
        JPanel detail = new JPanel(new BorderLayout(4, 4));
        detail.setBorder(BorderFactory.createTitledBorder("Detail"));
        detail.add(detailLabel, BorderLayout.CENTER);
        detail.add(progressBar, BorderLayout.SOUTH);

        JPanel south = new JPanel(new BorderLayout(4, 6));
        south.add(btns, BorderLayout.NORTH);
        south.add(detail, BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setPreferredSize(new Dimension(220, 0));
        p.setBorder(BorderFactory.createTitledBorder("Riwayat (10 terakhir)"));

        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setCellRenderer(new BookRenderer());
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onUpdateProgress(historyList.getSelectedValue());
            }
        });
        p.add(new JScrollPane(historyList), BorderLayout.CENTER);

        JLabel hint = new JLabel("Klik 2x untuk update chapter");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        p.add(hint, BorderLayout.SOUTH);
        return p;
    }

    // ---------- Refresh tampilan ----------
    private void refreshAll() {
        refreshCategories();
        refreshBooks();
        refreshHistory();
        updateDetail();
    }

    private void refreshCategories() {
        updating = true;
        String selected = catList.getSelectedValue();
        catModel.clear();
        for (String name : lib.getCategoryNames()) catModel.addElement(name);

        if (selected != null && catModel.contains(selected)) {
            catList.setSelectedValue(selected, true);
        } else {
            catList.setSelectedIndex(0);
        }
        updating = false;
    }

    private void refreshBooks() {
        int selectedId = (bookList.getSelectedValue() != null)
                ? bookList.getSelectedValue().getId() : -1;

        String keyword = searchField.getText().trim().toLowerCase();

        bookModel.clear();
        Book[] books = lib.getBooksInCategory(currentCategory());
        int shown = 0;
        for (Book b : books) {
            if (keyword.isEmpty() || b.getTitle().toLowerCase().contains(keyword)) {
                bookModel.addElement(b);
                shown++;
            }
        }

        if (keyword.isEmpty()) {
            headerLabel.setText(currentCategory() + "  (" + books.length + " judul)");
        } else {
            headerLabel.setText(currentCategory() + "  (" + shown + " dari "
                    + books.length + " judul)");
        }

        for (int i = 0; i < bookModel.size(); i++) {
            if (bookModel.get(i).getId() == selectedId) {
                bookList.setSelectedIndex(i);
                break;
            }
        }
    }

    private void refreshHistory() {
        historyModel.clear();
        for (Book b : lib.getHistoryBooks()) historyModel.addElement(b);
    }

    private void updateDetail() {
        Book b = bookList.getSelectedValue();
        if (b == null) {
            detailLabel.setText("Pilih buku untuk melihat detail.");
            progressBar.setMaximum(100);
            progressBar.setValue(0);
            progressBar.setString("0 / 0");
            return;
        }
        String[] cats = lib.getCategoriesOfBook(b.getId());
        detailLabel.setText("<html><b>" + esc(b.getTitle()) + "</b><br>"
                + "Author: " + esc(b.getAuthor()) + " &nbsp;|&nbsp; Publisher: " + esc(b.getPublisher()) + "<br>"
                + "Kategori: " + esc(String.join(", ", cats)) + "</html>");

        progressBar.setMaximum(Math.max(1, b.getTotalChapters()));
        progressBar.setValue(b.getLastReadChapter());
        progressBar.setString("Chapter " + b.getLastReadChapter() + " / " + b.getTotalChapters());
    }

    // ---------- Aksi ----------
    private String currentCategory() {
        String c = catList.getSelectedValue();
        return (c == null) ? LibrarySystem.DEFAULT_CATEGORY : c;
    }

    private void onSearchChanged() {
        refreshBooks();
        updateDetail();
    }

    private void onAddCategory() {
        String name = JOptionPane.showInputDialog(this, "Nama kategori baru:",
                "Tambah Kategori", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        if (!lib.createCategory(name)) {
            info("Gagal: nama kosong atau kategori sudah ada.");
            return;
        }
        refreshCategories();
        String clean = name.replace("|", " ").replace(",", " ").trim();
        catList.setSelectedValue(clean, true);
    }

    private void onDeleteCategory() {
        String name = currentCategory();
        if (name.equalsIgnoreCase(LibrarySystem.DEFAULT_CATEGORY)) {
            info("Kategori 'All' tidak bisa dihapus.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus kategori '" + name + "'?\nBuku di dalamnya tidak ikut terhapus.",
                "Hapus Kategori", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        lib.deleteCategory(name);
        catList.setSelectedIndex(0);
        refreshAll();
    }

    private void onDeleteBook() {
        Book b = bookList.getSelectedValue();
        if (b == null) { info("Pilih buku terlebih dahulu."); return; }

        String cat = currentCategory();
        boolean isAll = cat.equalsIgnoreCase(LibrarySystem.DEFAULT_CATEGORY);
        String msg = isAll
                ? "Hapus PERMANEN '" + b.getTitle() + "'?\nBuku akan hilang dari semua kategori dan riwayat."
                : "Keluarkan '" + b.getTitle() + "' dari kategori '" + cat + "'?\n(Buku tetap ada di All)";

        int ok = JOptionPane.showConfirmDialog(this, msg, "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        lib.removeBookFromCategory(b.getId(), cat);
        refreshAll();
    }

    private void onUpdateProgress(Book b) {
        if (b == null) { info("Pilih buku terlebih dahulu."); return; }

        int total = b.getTotalChapters();
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(b.getLastReadChapter(), 0, total, 1));

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel(b.getTitle()));
        panel.add(new JLabel("Chapter terakhir dibaca (0 - " + total + "):"));
        panel.add(spinner);

        int ok = JOptionPane.showConfirmDialog(this, panel, "Update Chapter",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        lib.updateProgress(b.getId(), (Integer) spinner.getValue());
        refreshBooks();
        refreshHistory();
        updateDetail();
    }

    /** Form tambah (existing == null) atau edit (existing != null). */
    private void showBookDialog(Book existing) {
        boolean isEdit = (existing != null);

        JTextField titleF = new JTextField(isEdit ? existing.getTitle() : "", 20);
        JTextField authorF = new JTextField(isEdit ? existing.getAuthor() : "", 20);
        JTextField publisherF = new JTextField(isEdit ? existing.getPublisher() : "", 20);
        JSpinner totalS = new JSpinner(new SpinnerNumberModel(
                isEdit ? existing.getTotalChapters() : 0, 0, 100000, 1));

        // Chapter dibaca tidak boleh melebihi total chapter
        JSpinner readS = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        totalS.addChangeListener(e -> {
            int t = (Integer) totalS.getValue();
            SpinnerNumberModel m = (SpinnerNumberModel) readS.getModel();
            m.setMaximum(t);
            if ((Integer) m.getNumber() > t) m.setValue(t);
        });

        // Checkbox kategori
        String[] names = lib.getCategoryNames();
        String[] owned = isEdit ? lib.getCategoriesOfBook(existing.getId()) : new String[0];
        JCheckBox[] boxes = new JCheckBox[names.length];
        JPanel catPanel = new JPanel(new GridLayout(0, 1));
        for (int i = 0; i < names.length; i++) {
            boxes[i] = new JCheckBox(names[i]);
            if (i == 0) {                               // All: wajib, terkunci
                boxes[i].setSelected(true);
                boxes[i].setEnabled(false);
            } else if (isEdit) {
                for (String o : owned) {
                    if (o.equalsIgnoreCase(names[i])) boxes[i].setSelected(true);
                }
            } else if (names[i].equalsIgnoreCase(currentCategory())) {
                boxes[i].setSelected(true);             // default: kategori yang sedang dibuka
            }
            catPanel.add(boxes[i]);
        }
        JScrollPane catScroll = new JScrollPane(catPanel);
        catScroll.setPreferredSize(new Dimension(200, 110));

        // Susun form
        JPanel fields = new JPanel(new GridLayout(0, 2, 6, 6));
        fields.add(new JLabel("Judul:"));          fields.add(titleF);
        fields.add(new JLabel("Author:"));         fields.add(authorF);
        fields.add(new JLabel("Publisher:"));      fields.add(publisherF);
        fields.add(new JLabel("Total chapter:"));  fields.add(totalS);
        if (!isEdit) {
            fields.add(new JLabel("Chapter dibaca:"));
            fields.add(readS);
        }

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(fields, BorderLayout.NORTH);
        JPanel catWrap = new JPanel(new BorderLayout());
        catWrap.setBorder(BorderFactory.createTitledBorder("Kategori (boleh lebih dari satu)"));
        catWrap.add(catScroll, BorderLayout.CENTER);
        panel.add(catWrap, BorderLayout.CENTER);

        // Ulangi sampai judul terisi atau dibatalkan
        while (true) {
            int ok = JOptionPane.showConfirmDialog(this, panel,
                    isEdit ? "Edit Buku" : "Tambah Buku",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;
            if (titleF.getText().trim().isEmpty()) {
                info("Judul tidak boleh kosong.");
                continue;
            }
            break;
        }

        // Peringatan judul duplikat (hanya saat menambah)
        if (!isEdit) {
            for (Book b : lib.getBooksInCategory(LibrarySystem.DEFAULT_CATEGORY)) {
                if (b.getTitle().equalsIgnoreCase(titleF.getText().trim())) {
                    int c = JOptionPane.showConfirmDialog(this,
                            "Judul '" + b.getTitle() + "' sudah ada. Tetap tambahkan?",
                            "Judul Duplikat", JOptionPane.YES_NO_OPTION);
                    if (c != JOptionPane.YES_OPTION) return;
                    break;
                }
            }
        }

        // Kumpulkan kategori terpilih (selain All, karena All otomatis)
        int n = 0;
        String[] selected = new String[names.length];
        for (int i = 1; i < names.length; i++) {
            if (boxes[i].isSelected()) selected[n++] = names[i];
        }
        selected = Arrays.copyOf(selected, n);

        int total = (Integer) totalS.getValue();
        if (isEdit) {
            lib.updateBook(existing.getId(), titleF.getText(), authorF.getText(),
                    publisherF.getText(), total);
            lib.setBookCategories(existing.getId(), selected);
        } else {
            lib.addBook(titleF.getText(), authorF.getText(), publisherF.getText(),
                    total, (Integer) readS.getValue(), selected);
        }
        refreshAll();
    }

    // ---------- Helper ----------
    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "MyReaderList", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Tampilan satu baris buku: judul tebal + info kecil di bawahnya. */
    private static class BookRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Book) {
                Book b = (Book) value;
                setText("<html><b>" + esc(b.getTitle()) + "</b><br>"
                        + "<small>" + esc(b.getAuthor()) + " &middot; Ch. "
                        + b.getLastReadChapter() + "/" + b.getTotalChapters() + "</small></html>");
            }
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return this;
        }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new Main().setVisible(true);
        });
    }
}