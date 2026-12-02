package spok;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Statistik sejak aplikasi dijalankan: persentase keberhasilan = kalimat diterima / total pengecekan. */
public final class Statistik {
    public static final class Baris {
        public final String waktu, kalimat, hasil, pola;
        Baris(String w, String k, String h, String p) { waktu = w; kalimat = k; hasil = h; pola = p; }
    }

    public LocalDateTime mulai;
    public int total, diterima;
    public final List<Baris> riwayat = new ArrayList<>();
    public final Map<String, Integer> pola = new LinkedHashMap<>();

    public Statistik() { reset(); }

    public void reset() {
        mulai = LocalDateTime.now();
        total = 0;
        diterima = 0;
        riwayat.clear();
        pola.clear();
    }

    public int ditolak() { return total - diterima; }

    public double persen() { return total == 0 ? 0.0 : 100.0 * diterima / total; }

    public void catat(Parser.HasilParse h) {
        total++;
        if (h.diterima) {
            diterima++;
            pola.merge(h.pola, 1, Integer::sum);
        }
        riwayat.add(new Baris(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                h.kalimat, h.diterima ? "Valid" : "Tidak valid", h.pola));
    }
}
