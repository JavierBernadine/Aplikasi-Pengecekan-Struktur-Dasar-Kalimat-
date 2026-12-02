package spok;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 0) {
            cli(String.join(" ", args));
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }

    private static String a(String s) { return s.replace("\u2192", "->"); }

    private static void cli(String kalimat) {
        Parser.HasilParse h = Parser.parse(kalimat);
        System.out.println("Kalimat : " + kalimat);
        System.out.println("Hasil   : " + (h.diterima ? "VALID, pola " + h.pola : "TIDAK VALID"));
        System.out.println("Pesan   : " + a(h.pesan));
        for (String c : h.catatan) System.out.println("Catatan : " + c);
        System.out.println("\nPer kata:");
        for (Parser.HasilKata k : h.kata)
            System.out.printf("  %2d  %-14s %-26s %-3s %-10s [%s]%n", k.no, k.kata, k.kategori, k.fungsiKode, k.fungsiNama, k.sumber);
        System.out.println("\nProses (tumpukan: puncak di kiri):");
        for (Parser.Langkah l : h.langkah)
            System.out.printf("  %2d  %-7s | %-40s | sisa: %s%n      %s%n", l.no, l.aksi, l.stackTeks(), l.sisa, a(l.ket));
        System.out.println("\nPohon urai:");
        System.out.print(Parser.pohonTeks(Parser.bangunPohon(h.langkah, h.langkah.size() - 1)));
        System.out.println("\nKonfigurasi dijelajahi: " + h.jumlahKonfigurasi);
    }
}
