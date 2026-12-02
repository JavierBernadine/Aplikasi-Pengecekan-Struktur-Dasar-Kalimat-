package spok;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/** Menggambar parse tree. Simpul yang belum diekspansi digambar putus-putus; simpul aktif (puncak tumpukan) diberi bingkai merah. */
public final class TreePanel extends JPanel {
    private static final int SPASI = 90, GAP_Y = 48, MARGIN = 30, TINGGI_KOTAK = 22;
    private static final Map<String, Color> WARNA = new HashMap<>();
    static {
        WARNA.put("S", new Color(0xCFE2FF));
        WARNA.put("P", new Color(0xF8D7DA));
        WARNA.put("O", new Color(0xD1E7DD));
        WARNA.put("K", new Color(0xFFE8B3));
    }
    private static final Color ABU = new Color(0xEEEEEE);

    public static Color warna(String fn) { return fn == null ? ABU : WARNA.getOrDefault(fn, ABU); }

    private Parser.Node root;
    private int aktif = -1;
    private final Map<Integer, Integer> xs = new HashMap<>(), ys = new HashMap<>();
    private int daun, kedalaman;

    public TreePanel() { setBackground(Color.WHITE); setPreferredSize(new Dimension(300, 200)); }

    public void setPohon(Parser.Node root, int aktif) {
        this.root = root;
        this.aktif = aktif;
        xs.clear(); ys.clear(); daun = 0; kedalaman = 0;
        if (root != null) {
            letak(root, 0);
            setPreferredSize(new Dimension(MARGIN * 2 + daun * SPASI, MARGIN * 2 + kedalaman * GAP_Y + 40));
        }
        revalidate();
        repaint();
    }

    private void letak(Parser.Node n, int depth) {
        kedalaman = Math.max(kedalaman, depth);
        ys.put(n.nid, MARGIN + depth * GAP_Y);
        if (n.children.isEmpty()) {
            xs.put(n.nid, MARGIN + daun * SPASI + SPASI / 2);
            daun++;
        } else {
            for (Parser.Node c : n.children) letak(c, depth + 1);
            xs.put(n.nid, (xs.get(n.children.get(0).nid) + xs.get(n.children.get(n.children.size() - 1).nid)) / 2);
        }
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Font f = getFont().deriveFont(Font.PLAIN, 12f);
        g.setFont(f);
        if (root == null) {
            g.setColor(Color.GRAY);
            g.drawString("Parse tree akan tampil di sini setelah kalimat dicek.", 20, 30);
        } else {
            garisAnak(g, root);
            gambar(g, root, f);
        }
        g.dispose();
    }

    private void garisAnak(Graphics2D g, Parser.Node n) {
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(new Color(0x868E96));
        for (Parser.Node c : n.children) {
            g.drawLine(xs.get(n.nid), ys.get(n.nid) + TINGGI_KOTAK / 2, xs.get(c.nid), ys.get(c.nid) - TINGGI_KOTAK / 2);
            garisAnak(g, c);
        }
    }

    private void gambar(Graphics2D g, Parser.Node n, Font f) {
        FontMetrics fm = g.getFontMetrics(f);
        int x = xs.get(n.nid), y = ys.get(n.nid);
        int w = fm.stringWidth(n.label) + 16, h = TINGGI_KOTAK;
        boolean selesai = !n.children.isEmpty() || (n.terminal() && n.kata != null);

        g.setColor(warna(n.fn));
        g.fillRoundRect(x - w / 2, y - h / 2, w, h, 8, 8);
        g.setColor(new Color(0x495057));
        g.setStroke(selesai ? new BasicStroke(1.3f)
                : new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f));
        g.drawRoundRect(x - w / 2, y - h / 2, w, h, 8, 8);
        if (n.nid == aktif) {
            g.setColor(new Color(0xE03131));
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect(x - w / 2 - 3, y - h / 2 - 3, w + 6, h + 6, 10, 10);
        }
        g.setColor(Color.BLACK);
        g.setFont(f);
        g.drawString(n.label, x - fm.stringWidth(n.label) / 2, y + fm.getAscent() / 2 - 1);

        if (n.terminal() && n.kata != null) {
            g.setColor(new Color(0x868E96));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{2f, 3f}, 0f));
            g.drawLine(x, y + h / 2, x, y + h / 2 + 14);
            Font fb = f.deriveFont(Font.BOLD, 13f);
            g.setFont(fb);
            g.setColor(Color.BLACK);
            g.drawString(n.kata, x - g.getFontMetrics(fb).stringWidth(n.kata) / 2, y + h / 2 + 30);
            g.setFont(f);
        }
        for (Parser.Node c : n.children) gambar(g, c, f);
    }
}
