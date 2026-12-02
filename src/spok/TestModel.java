package spok;

import java.util.*;

/** Uji otomatis tanpa library tambahan.  Jalankan:  java -cp out spok.TestModel */
public final class TestModel {
    private static int lulus = 0, gagal = 0;

    private static void cek(String kalimat, boolean valid, String polaHarapan, String... fungsiPerKata) {
        Parser.HasilParse h = Parser.parse(kalimat);
        StringBuilder err = new StringBuilder();
        if (h.diterima != valid) err.append(" diterima=").append(h.diterima).append(" (harapan ").append(valid).append(")");
        if (valid && polaHarapan != null && !polaHarapan.equals(h.pola)) err.append(" pola=").append(h.pola).append(" (harapan ").append(polaHarapan).append(")");
        if (valid && fungsiPerKata.length > 0) {
            for (int i = 0; i < fungsiPerKata.length; i++) {
                String f = i < h.kata.size() ? h.kata.get(i).fungsiKode : "?";
                if (!fungsiPerKata[i].equals(f)) err.append(" kata[").append(i).append("]=").append(f).append(" (harapan ").append(fungsiPerKata[i]).append(")");
            }
        }
        if (err.length() == 0) { lulus++; System.out.println("  LULUS  " + kalimat + "   -> " + (h.diterima ? h.pola : "ditolak")); }
        else { gagal++; System.out.println("  GAGAL  " + kalimat + " :" + err); }
    }

    public static void main(String[] args) {
        System.out.println("== Kalimat VALID ==");
        cek("Ibu memasak nasi di dapur", true, "S-P-O-K", "S", "P", "O", "K", "K");
        cek("Adik membaca buku baru di perpustakaan", true, "S-P-O-K", "S", "P", "O", "O", "K", "K");
        cek("Saya tidur", true, "S-P", "S", "P");
        cek("Kemarin kakak membeli sepatu baru", true, "K-S-P-O", "K", "S", "P", "O", "O");
        cek("Ayah saya guru", true, "S-P", "S", "S", "P");
        cek("Budi dan Siti pergi ke sekolah pagi ini", true, "S-P-K", "S", "S", "S", "P", "K", "K", "K", "K");
        cek("Ibu sedang memasak", true, "S-P", "S", "P", "P");
        cek("Buku itu sangat mahal", true, "S-P", "S", "S", "P", "P");
        cek("Anak-anak bermain bola di taman sore hari", true, "S-P-O-K");
        cek("Siti membeli dua buku baru", true, "S-P-O");
        cek("Kucing hitam itu tidur di kasur", true, "S-P-K");
        cek("Ibu di dapur", true, "S-P", "S", "P", "P");
        cek("Dia bukan guru", true, "S-P");
        cek("Mereka belum makan", true, "S-P");
        cek("Kami akan pergi ke Bali besok", true, "S-P-K");
        cek("Saya tidak makan nasi", true, "S-P-O");
        cek("Ibu memasak rendang di dapur", true, "S-P-O-K");

        System.out.println("== Kalimat TIDAK VALID ==");
        cek("Dia tidur buku", false, null);
        cek("Makan saya nasi", false, null);
        cek("Ibu membaca di", false, null);
        cek("Buku", false, null);
        cek("Saya makan makan", false, null);
        cek("Di dapur", false, null);

        System.out.println();
        System.out.println("Lulus: " + lulus + "  Gagal: " + gagal);
        if (gagal > 0) System.exit(1);
    }
}
