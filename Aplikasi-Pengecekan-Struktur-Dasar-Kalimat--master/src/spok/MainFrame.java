package spok;

import java.awt.Dimension;
import javax.swing.JFrame;

public final class MainFrame extends JFrame {
    public MainFrame() {
        super("Pengecekan Struktur Kalimat Bahasa Indonesia (S-P-O-K) dengan CFG");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(new MainPanel());
        pack();
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
    }
}
