package spok;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Isi GUI sederhana: tab "Ringkasan" (statistik keberhasilan) dan tab "Cek" (deteksi struktur + proses langkah demi langkah). */
public final class MainPanel extends JPanel {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final Color HIJAU = new Color(0xD3F0D8), MERAH = new Color(0xF8D7DA), NETRAL = new Color(0xE9ECEF);
    private static final String[] CONTOH = {
        "adik tidur",
        "budi makan nasi",
        " ayah menjadi guru",
        "ibu membelikan adik baju",
        "kakak belajar di kamar",
        "kemarin ibu memasak nasi",
        "ayah membaca koran di teras",
        "adik sangat pintar",
        "dia tidak makan nasi",
        "mereka sedang bermain di taman",
        "kucing hitam menangkap ikan",
        "nenek membeli dua buku baru",
        "buku itu sangat mahal",
        "made akan menjadi dokter",
        "besok kami pergi ke pasar",
        "ibu memberi adik kue",
        "kakak belum pulang",
        "tadi guru menulis surat di kamar",
        "saya adalah siswa",
        "budi memotong kue untuk adik",
        "makan budi nasi",
        "budi nasi makan",
        "tidur adik",
        "ayah koran membaca di teras",
        "pintar adik sangat",
        "budi nasi",
        "di kamar",
        "budi memakan",
        "ayah menjadi",
        "ibu membelikan adik",
        "memasak nasi di dapur",
        "budi makan spageti",
        "kakak membaca majalah di teras",
        "ayah menyetir mobil",
        "adik tidur nasi",
        "budi makan makan nasi",
        "budi makan tidak nasi",
        "dia dengan makan nasi",
        "adik tidur di di kamar",
        "budi makan nasi dan ani minum susu",
};

    private final Statistik stat = new Statistik();
    private Parser.HasilParse hasil;
    private int idx;
    private boolean abaikanPilih;
    private final javax.swing.Timer timer;

    // --- tab Ringkasan
    private JLabel lblMulai, lblPersen, lblTotal, lblValid, lblTolak, lblPola;
    private JProgressBar bar;
    private DefaultTableModel modelRiwayat;

    // --- tab Cek
    private JTextField txtKalimat;
    private JComboBox<String> cmbContoh;
    private JTextArea banner;
    private JPanel stripToken;
    private final List<JLabel> lblToken = new ArrayList<>();
    private DefaultTableModel modelKata, modelLangkah;
    private JTable tblKata, tblLangkah;
    private JTextArea txtInfo;
    private JButton btnPutar;
    private DefaultListModel<String> modelStack;
    private TreePanel treePanel;

    public MainPanel() {
        super(new BorderLayout());
        timer = new javax.swing.Timer(700, e -> langkahOtomatis());

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Ringkasan", buatRingkasan());
        tab.addTab("Cek", buatCek());
        tab.setSelectedIndex(1);
        add(tab, BorderLayout.CENTER);

        segarkanRingkasan();
        setPreferredSize(new Dimension(1200, 700));
    }

    private JPanel buatRingkasan() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel atas = new JPanel();
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = rata(new JLabel("Ringkasan Sejak Aplikasi Dijalankan"));
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));
        lblMulai = rata(new JLabel());
        lblPersen = rata(new JLabel("0%"));
        lblPersen.setFont(lblPersen.getFont().deriveFont(Font.BOLD, 58f));
        lblPersen.setPreferredSize(new Dimension(400, 80));
        JLabel ket = rata(new JLabel("Persentase keberhasilan = kalimat diterima grammar / total pengecekan"));
        ket.setForeground(Color.DARK_GRAY);
        bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);
        bar.setMaximumSize(new Dimension(520, 24));
        bar.setPreferredSize(new Dimension(520, 24));

        lblTotal = new JLabel("0", SwingConstants.CENTER);
        lblValid = new JLabel("0", SwingConstants.CENTER);
        lblTolak = new JLabel("0", SwingConstants.CENTER);
        JPanel kartu = new JPanel(new GridLayout(1, 3, 12, 0));
        kartu.add(kartu("Total pengecekan", lblTotal));
        kartu.add(kartu("Valid (diterima)", lblValid));
        kartu.add(kartu("Tidak valid (ditolak)", lblTolak));
        kartu.setMaximumSize(new Dimension(620, 80));
        kartu.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPola = rata(new JLabel("Pola terdeteksi: -"));

        atas.add(judul);
        atas.add(Box.createVerticalStrut(4));
        atas.add(lblMulai);
        atas.add(Box.createVerticalStrut(10));
        atas.add(lblPersen);
        atas.add(ket);
        atas.add(Box.createVerticalStrut(8));
        atas.add(bar);
        atas.add(Box.createVerticalStrut(12));
        atas.add(kartu);
        atas.add(Box.createVerticalStrut(10));
        atas.add(lblPola);
        atas.add(Box.createVerticalStrut(10));
        p.add(atas, BorderLayout.NORTH);

        modelRiwayat = new DefaultTableModel(new String[]{"No", "Waktu", "Kalimat", "Hasil", "Pola"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = new JTable(modelRiwayat);
        tbl.setRowHeight(22);
        tbl.getColumnModel().getColumn(0).setMaxWidth(50);
        tbl.getColumnModel().getColumn(1).setMaxWidth(90);
        tbl.getColumnModel().getColumn(3).setMaxWidth(110);
        tbl.getColumnModel().getColumn(4).setMaxWidth(110);
        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) comp.setBackground("Valid".equals(t.getValueAt(r, 3)) ? new Color(0xEAF7EC) : new Color(0xFCEBEC));
                return comp;
            }
        });
        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createTitledBorder("Riwayat pengecekan (terbaru di atas)"));
        p.add(sp, BorderLayout.CENTER);

        JButton reset = new JButton("Reset statistik");
        reset.addActionListener(e -> { stat.reset(); segarkanRingkasan(); });
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(reset);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    /** Label di tengah dengan lebar maksimum penuh, supaya teks yang berubah-ubah tidak terpotong oleh BoxLayout. */
    private static JLabel rata(JLabel c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.setHorizontalAlignment(SwingConstants.CENTER);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        return c;
    }

    private JPanel kartu(String judul, JLabel nilai) {
        JPanel k = new JPanel(new BorderLayout());
        k.setBorder(BorderFactory.createTitledBorder(judul));
        nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 24f));
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    private void segarkanRingkasan() {
        lblMulai.setText("Mesin dijalankan: " + stat.mulai.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
        lblPersen.setText(String.format(ID, "%.1f%%", stat.persen()));
        lblPersen.setForeground(stat.total == 0 ? Color.GRAY : stat.persen() >= 50 ? new Color(0x2B8A3E) : new Color(0xC92A2A));
        bar.setValue((int) Math.round(stat.persen()));
        bar.setString(stat.diterima + " dari " + stat.total + " kalimat diterima");
        lblTotal.setText(String.valueOf(stat.total));
        lblValid.setText(String.valueOf(stat.diterima));
        lblTolak.setText(String.valueOf(stat.ditolak()));
        if (stat.pola.isEmpty()) lblPola.setText("Pola terdeteksi: -");
        else {
            StringJoiner sj = new StringJoiner("   |   ");
            for (Map.Entry<String, Integer> e : stat.pola.entrySet()) sj.add(e.getKey() + " \u00D7" + e.getValue());
            lblPola.setText("Pola terdeteksi: " + sj);
        }
        modelRiwayat.setRowCount(0);
        for (int i = stat.riwayat.size() - 1; i >= 0; i--) {
            Statistik.Baris b = stat.riwayat.get(i);
            modelRiwayat.addRow(new Object[]{i + 1, b.waktu, b.kalimat, b.hasil, b.pola});
        }
    }

    // =====================================================================================
    //  TAB CEK
    // =====================================================================================
    private JPanel buatCek() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 10, 8, 10));

        // ---- baris input
        JPanel baris = new JPanel(new BorderLayout(6, 0));
        baris.add(new JLabel("Kalimat:"), BorderLayout.WEST);
        txtKalimat = new JTextField();
        txtKalimat.setFont(txtKalimat.getFont().deriveFont(15f));
        txtKalimat.addActionListener(e -> cek());
        baris.add(txtKalimat, BorderLayout.CENTER);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnCek = new JButton("Cek");
        btnCek.addActionListener(e -> cek());
        cmbContoh = new JComboBox<>(CONTOH);
        cmbContoh.setSelectedIndex(-1);
        cmbContoh.setPrototypeDisplayValue("Adik membaca buku baru di perpustakaan");
        cmbContoh.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v == null ? "Pilih contoh..." : v, i, s, f);
            }
        });
        cmbContoh.addActionListener(e -> {
            if (cmbContoh.getSelectedIndex() >= 0) { txtKalimat.setText((String) cmbContoh.getSelectedItem()); cek(); }
        });
        kanan.add(btnCek);
        kanan.add(new JLabel("Contoh:"));
        kanan.add(cmbContoh);
        baris.add(kanan, BorderLayout.EAST);

        // ---- banner hasil
        banner = new JTextArea(3, 20);
        banner.setEditable(false);
        banner.setLineWrap(true);
        banner.setWrapStyleWord(true);
        banner.setFont(banner.getFont().deriveFont(Font.BOLD, 13f));
        banner.setBorder(new EmptyBorder(6, 10, 6, 10));
        setBanner("Ketik kalimat lalu tekan Cek (atau pilih contoh).", NETRAL);

        // ---- strip kata
        stripToken = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        stripToken.setBorder(BorderFactory.createTitledBorder("Pembaca input (hijau = sudah dibaca, kuning = kata yang dibaca berikutnya)"));

        JPanel sub = new JPanel(new BorderLayout(0, 6));
        sub.add(banner, BorderLayout.NORTH);
        sub.add(stripToken, BorderLayout.CENTER);
        JPanel atas = new JPanel(new BorderLayout(0, 6));
        atas.add(baris, BorderLayout.NORTH);
        atas.add(sub, BorderLayout.CENTER);
        p.add(atas, BorderLayout.NORTH);

        // ---- tabel hasil per kata
        modelKata = new DefaultTableModel(new String[]{"No", "Kata", "Kategori (terminal)", "Fungsi", "Sumber"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKata = new JTable(modelKata);
        tblKata.setRowHeight(22);
        tblKata.getColumnModel().getColumn(0).setMaxWidth(40);
        tblKata.getColumnModel().getColumn(1).setPreferredWidth(110);
        tblKata.getColumnModel().getColumn(2).setPreferredWidth(190);
        tblKata.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblKata.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                String fn = String.valueOf(t.getValueAt(r, 3));
                comp.setBackground(TreePanel.warna(fn.length() > 0 && fn.charAt(0) != '-' ? fn.substring(0, 1) : null));
                comp.setForeground(Color.BLACK);
                return comp;
            }
        });
        JScrollPane spKata = new JScrollPane(tblKata);
        spKata.setBorder(BorderFactory.createTitledBorder("Hasil per kata: Subjek / Predikat / Objek / Keterangan"));

        // ---- tabel langkah
        modelLangkah = new DefaultTableModel(new String[]{"No", "Aksi", "Tumpukan (puncak di kiri)", "Sisa input", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLangkah = new JTable(modelLangkah);
        tblLangkah.setRowHeight(22);
        tblLangkah.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblLangkah.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar = {36, 62, 230, 190, 520};
        for (int i = 0; i < lebar.length; i++) tblLangkah.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        tblLangkah.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) { comp.setBackground(warnaAksi(String.valueOf(t.getValueAt(r, 1)))); comp.setForeground(Color.BLACK); }
                return comp;
            }
        });
        tblLangkah.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || abaikanPilih) return;
            int r = tblLangkah.getSelectedRow();
            if (r >= 0) { timerBerhenti(); tampil(r); }
        });
        JScrollPane spLangkah = new JScrollPane(tblLangkah);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        nav.add(tombol("|<", "Langkah pertama", () -> { timerBerhenti(); tampil(0); }));
        nav.add(tombol("<", "Langkah sebelumnya", () -> { timerBerhenti(); tampil(idx - 1); }));
        nav.add(tombol(">", "Langkah berikutnya", () -> { timerBerhenti(); tampil(idx + 1); }));
        nav.add(tombol(">|", "Langkah terakhir", () -> { timerBerhenti(); if (hasil != null) tampil(hasil.langkah.size() - 1); }));
        btnPutar = tombol("Putar", "Putar otomatis dari awal", this::togglePutar);
        nav.add(btnPutar);
        txtInfo = new JTextArea(3, 20);
        txtInfo.setEditable(false);
        txtInfo.setLineWrap(true);
        txtInfo.setWrapStyleWord(true);
        txtInfo.setOpaque(false);
        txtInfo.setBorder(new EmptyBorder(2, 6, 2, 6));
        JPanel navInfo = new JPanel(new BorderLayout());
        navInfo.add(nav, BorderLayout.NORTH);
        navInfo.add(txtInfo, BorderLayout.CENTER);

        JPanel panelLangkah = new JPanel(new BorderLayout());
        panelLangkah.setBorder(BorderFactory.createTitledBorder("Proses mesin langkah demi langkah (simulasi PDA / penurunan paling kiri)"));
        JPanel navWrap = new JPanel(new BorderLayout());
        navWrap.add(navInfo, BorderLayout.NORTH);
        panelLangkah.add(navWrap, BorderLayout.NORTH);
        panelLangkah.add(spLangkah, BorderLayout.CENTER);

        JSplitPane kiri = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spKata, panelLangkah);
        kiri.setResizeWeight(0.28);
        kiri.setDividerLocation(175);

        // ---- pohon + tumpukan
        treePanel = new TreePanel();
        JScrollPane spTree = new JScrollPane(treePanel);
        JPanel panelTree = new JPanel(new BorderLayout());
        panelTree.setBorder(BorderFactory.createTitledBorder("Parse tree (kotak putus-putus = belum diekspansi, bingkai merah = simpul aktif)"));
        panelTree.add(spTree, BorderLayout.CENTER);
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        for (String k : new String[]{"S", "P", "O", "K"}) {
            JLabel l = new JLabel(" " + k + " = " + Grammar.NAMA_FUNGSI.get(k) + " ");
            l.setOpaque(true);
            l.setBackground(TreePanel.warna(k));
            legenda.add(l);
        }
        panelTree.add(legenda, BorderLayout.SOUTH);

        modelStack = new DefaultListModel<>();
        JList<String> lst = new JList<>(modelStack);
        lst.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        JScrollPane spStack = new JScrollPane(lst);
        spStack.setBorder(BorderFactory.createTitledBorder("Isi tumpukan (stack): puncak di atas"));

        JSplitPane kananSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelTree, spStack);
        kananSplit.setResizeWeight(0.75);
        kananSplit.setDividerLocation(420);

        JSplitPane tengah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, kananSplit);
        tengah.setResizeWeight(0.48);
        tengah.setDividerLocation(570);
        p.add(tengah, BorderLayout.CENTER);
        return p;
    }

    private JButton tombol(String teks, String tip, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setToolTipText(tip);
        b.setMargin(new Insets(2, 10, 2, 10));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private static Color warnaAksi(String aksi) {
        switch (aksi) {
            case "EXPAND": return new Color(0xEEF3FF);
            case "MATCH":  return new Color(0xEAF7EC);
            case "TERIMA": return new Color(0xB9EBC3);
            case "BUNTU":  return new Color(0xF5B5BB);
            default:       return Color.WHITE;
        }
    }

    // =====================================================================================
    //  LOGIKA CEK
    // =====================================================================================
    private void cek() {
        timerBerhenti();
        String teks = txtKalimat.getText().trim();
        if (teks.isEmpty() || Lexicon.tokenisasi(teks).isEmpty()) {
            setBanner("Ketik kalimat terlebih dahulu, lalu tekan Cek.", NETRAL);
            return;
        }
        Parser.HasilParse h = Parser.parse(teks);
        stat.catat(h);
        segarkanRingkasan();
        tampilHasil(h);
    }

    private void tampilHasil(Parser.HasilParse h) {
        hasil = h;

        StringBuilder sb = new StringBuilder();
        if (h.diterima) {
            sb.append("VALID  -  Pola kalimat: ").append(h.pola).append('\n');
            StringJoiner sj = new StringJoiner("   |   ");
            for (String k : new String[]{"S", "P", "O", "K"}) {
                StringJoiner kata = new StringJoiner(" ");
                for (Parser.HasilKata hk : h.kata) if (hk.fungsiKode.equals(k)) kata.add(hk.kata);
                if (kata.length() > 0) sj.add(Grammar.NAMA_FUNGSI.get(k) + " (" + k + "): " + kata);
            }
            sb.append(sj);
        } else {
            sb.append("TIDAK VALID  -  ").append(h.pesan);
        }
        for (String c : h.catatan) sb.append("\nCatatan: ").append(c);
        setBanner(sb.toString(), h.diterima ? HIJAU : MERAH);

        modelKata.setRowCount(0);
        for (Parser.HasilKata hk : h.kata)
            modelKata.addRow(new Object[]{hk.no, hk.kata, hk.kategori,
                    "-".equals(hk.fungsiKode) ? "-" : hk.fungsiKode + " - " + hk.fungsiNama, hk.sumber});

        modelLangkah.setRowCount(0);
        for (Parser.Langkah l : h.langkah)
            modelLangkah.addRow(new Object[]{l.no, l.aksi, l.stackTeks(), l.sisa, l.ket});

        stripToken.removeAll();
        lblToken.clear();
        for (Kata k : h.tokens) {
            JLabel l = new JLabel(k.teks);
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY), new EmptyBorder(3, 8, 3, 8)));
            l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
            l.setToolTipText("kategori: " + k.tagsTeks() + "  (" + k.sumber + ")");
            lblToken.add(l);
            stripToken.add(l);
        }
        stripToken.revalidate();
        stripToken.repaint();

        tampil(h.langkah.size() - 1);
    }

    private void setBanner(String teks, Color warna) {
        banner.setText(teks);
        banner.setBackground(warna);
        banner.setRows(teks.split("\n").length + (teks.length() > 140 ? 1 : 0));
        banner.revalidate();
    }

    /** Menampilkan keadaan mesin pada langkah ke-i: baris tabel, tumpukan, pembaca input, dan parse tree. */
    private void tampil(int i) {
        if (hasil == null || hasil.langkah.isEmpty()) return;
        i = Math.max(0, Math.min(i, hasil.langkah.size() - 1));
        idx = i;
        Parser.Langkah l = hasil.langkah.get(i);

        abaikanPilih = true;
        tblLangkah.setRowSelectionInterval(i, i);
        tblLangkah.scrollRectToVisible(tblLangkah.getCellRect(i, 0, true));
        abaikanPilih = false;

        txtInfo.setText("Langkah " + l.no + " dari " + (hasil.langkah.size() - 1) + ":  " + l.ket);

        modelStack.clear();
        if (l.stack.isEmpty()) modelStack.addElement("(tumpukan kosong)");
        for (int k = 0; k < l.stack.size(); k++) modelStack.addElement((k == 0 ? "\u25B6 " : "   ") + l.stack.get(k));

        for (int k = 0; k < lblToken.size(); k++) {
            JLabel t = lblToken.get(k);
            t.setBackground(k < l.pos ? new Color(0xC8E6C9) : k == l.pos ? new Color(0xFFF59D) : new Color(0xF1F3F5));
        }
        treePanel.setPohon(Parser.bangunPohon(hasil.langkah, i), l.aktif);
    }


    // ---- animasi otomatis
    private void togglePutar() {
        if (hasil == null) return;
        if (timer.isRunning()) { timerBerhenti(); return; }
        tampil(0);
        btnPutar.setText("Jeda");
        timer.start();
    }

    private void langkahOtomatis() {
        if (hasil == null || idx >= hasil.langkah.size() - 1) { timerBerhenti(); return; }
        tampil(idx + 1);
        if (idx >= hasil.langkah.size() - 1) timerBerhenti();
    }

    private void timerBerhenti() {
        timer.stop();
        if (btnPutar != null) btnPutar.setText("Putar");
    }
}
