package spok;

import java.util.*;

/**
 * Mesin pengurai (parser) untuk grammar G = (V, T, P, S).
 *
 * Cara kerja = simulasi PDA nondeterministik yang ekuivalen dengan CFG (acceptance by empty stack):
 *   - Tumpukan awal berisi S (= KALIMAT).
 *   - Jika puncak tumpukan variabel A  : pop A, lalu push ruas kanan salah satu aturan A -> alpha
 *                                        (simbol paling kiri alpha menjadi puncak)   [aksi EXPAND]
 *   - Jika puncak tumpukan terminal a  : cocokkan dengan kata yang sedang dibaca; jika a termasuk
 *                                        kategori kata tsb, pop dan geser pembaca satu kata  [aksi MATCH]
 *   - Diterima jika seluruh kata terbaca DAN tumpukan kosong                            [aksi TERIMA]
 * Nondeterminisme diselesaikan dengan pencarian depth-first + backtracking (urutan aturan = urutan di P).
 * Ini sama dengan penurunan paling kiri (leftmost derivation).
 */
public final class Parser {
    private Parser() {}

    public static final int MAX_KONFIGURASI = 50_000;

    // ================================================================== struktur data publik

    /** Elemen tumpukan: simbol + id simpul pohon + fungsi (S/P/O/K) yang diwarisi. */
    public static final class Anak {
        public final String sym;
        public final int nid;
        public final String fn;
        Anak(String sym, int nid, String fn) { this.sym = sym; this.nid = nid; this.fn = fn; }
    }

    /** Simpul pohon urai (parse tree). */
    public static final class Node {
        public final int nid;
        public final String label;
        public final String fn;
        public final List<Node> children = new ArrayList<>();
        public String kata;        // terisi jika terminal sudah dicocokkan
        public int idx = -1;       // indeks kata
        public int aturanNo = 0;   // aturan yang dipakai meng-ekspansi simpul ini

        Node(int nid, String label, String fn) { this.nid = nid; this.label = label; this.fn = fn; }

        public boolean terminal() { return Grammar.T_SET.contains(label); }
    }

    /** Satu langkah dalam proses mesin (satu baris tabel proses). */
    public static final class Langkah {
        public int no;
        public String aksi;                 // AWAL | EXPAND | MATCH | TERIMA | BUNTU
        public String ket;
        public int ruleNo;                  // untuk EXPAND
        public List<String> stack = new ArrayList<>();   // puncak = elemen pertama
        public int pos;                     // jumlah kata yang sudah terbaca
        public String sisa = "";            // kata yang belum terbaca
        public int aktif = -1;              // id simpul di puncak tumpukan (status aktif)
        // data untuk membangun ulang pohon
        public int expandNid = -1;
        public List<Anak> anak;
        public int matchNid = -1;
        public int matchIdx;
        public String matchKata;
        public String matchSym;

        public String stackTeks() { return stack.isEmpty() ? "(kosong)" : String.join(" ", stack); }
    }

    public static final class HasilKata {
        public int no;
        public String kata;
        public String kategori;
        public String fungsiKode = "-";
        public String fungsiNama = "-";
        public String sumber;
    }

    public static final class HasilParse {
        public String kalimat;
        public List<Kata> tokens = new ArrayList<>();
        public boolean diterima;
        public List<Langkah> langkah = new ArrayList<>();
        public List<HasilKata> kata = new ArrayList<>();
        public String pola = "-";
        public int jumlahKonfigurasi;
        public String pesan = "";
        public List<String> catatan = new ArrayList<>();
    }

    // ================================================================== struktur data internal

    private static final class Konf {
        final int pos;
        final Anak[] stack;
        final int nxt;
        final int parent;
        final String jenis;
        int nid, ruleNo, idx;
        Anak[] anak;
        String kata, sym;

        Konf(int pos, Anak[] stack, int nxt, int parent, String jenis) {
            this.pos = pos; this.stack = stack; this.nxt = nxt; this.parent = parent; this.jenis = jenis;
        }
    }

    private static final class Buntu {
        final int pos, lenStack, konf;
        final String jenis, sym, fn;
        Buntu(int pos, int lenStack, int konf, String jenis, String sym, String fn) {
            this.pos = pos; this.lenStack = lenStack; this.konf = konf; this.jenis = jenis; this.sym = sym; this.fn = fn;
        }
    }

    // ================================================================== proses utama

    public static HasilParse parse(String kalimat) {
        HasilParse h = new HasilParse();
        h.kalimat = kalimat;
        List<Kata> tokens = Lexicon.analisisKalimat(kalimat);
        h.tokens = tokens;
        int n = tokens.size();
        if (n == 0) {
            h.pesan = "Kalimat kosong.";
            return h;
        }

        List<Konf> explored = new ArrayList<>();
        explored.add(new Konf(0, new Anak[]{new Anak(Grammar.S, 0, null)}, 1, -1, "AWAL"));
        ArrayDeque<Integer> frontier = new ArrayDeque<>();
        frontier.push(0);
        Set<String> visited = new HashSet<>();
        List<Buntu> buntu = new ArrayList<>();
        int goal = -1, jumlah = 0;
        boolean terpotong = false;

        while (!frontier.isEmpty()) {
            int i = frontier.pop();
            Konf k = explored.get(i);
            if (!visited.add(kunci(k))) continue;
            if (++jumlah > MAX_KONFIGURASI) { terpotong = true; break; }

            if (k.stack.length == 0) {
                if (k.pos == n) { goal = i; break; }
                buntu.add(new Buntu(k.pos, 0, i, "SISA", null, null));
                continue;
            }
            Anak atas = k.stack[0];
            Anak[] sisa = Arrays.copyOfRange(k.stack, 1, k.stack.length);

            if (Grammar.V_SET.contains(atas.sym)) {
                List<Grammar.Aturan> daftar = Grammar.ATURAN_DARI.get(atas.sym);
                for (int r = daftar.size() - 1; r >= 0; r--) {      // dibalik agar aturan pertama dicoba lebih dulu
                    Grammar.Aturan a = daftar.get(r);
                    Anak[] anak = new Anak[a.rhs.size()];
                    for (int c = 0; c < anak.length; c++) {
                        String s = a.rhs.get(c);
                        String fn = atas.fn != null ? atas.fn : Grammar.kodeFungsi(s);
                        anak[c] = new Anak(s, k.nxt + c, fn);
                    }
                    Anak[] baru = new Anak[anak.length + sisa.length];
                    System.arraycopy(anak, 0, baru, 0, anak.length);
                    System.arraycopy(sisa, 0, baru, anak.length, sisa.length);
                    Konf nk = new Konf(k.pos, baru, k.nxt + anak.length, i, "EXPAND");
                    nk.nid = atas.nid; nk.ruleNo = a.no; nk.anak = anak;
                    explored.add(nk);
                    frontier.push(explored.size() - 1);
                }
            } else {
                if (k.pos < n && tokens.get(k.pos).tags.contains(atas.sym)) {
                    Konf nk = new Konf(k.pos + 1, sisa, k.nxt, i, "MATCH");
                    nk.nid = atas.nid; nk.idx = k.pos; nk.kata = tokens.get(k.pos).teks; nk.sym = atas.sym;
                    explored.add(nk);
                    frontier.push(explored.size() - 1);
                } else {
                    buntu.add(new Buntu(k.pos, k.stack.length, i, "TERMINAL", atas.sym, atas.fn));
                }
            }
        }
        h.jumlahKonfigurasi = jumlah;
        h.diterima = goal >= 0;

        // ---------- pilih jalur yang akan ditampilkan
        int akhir;
        Buntu terbaik = null;
        Map<String, Set<String>> harapan = new LinkedHashMap<>();
        boolean sisaFlag = false;
        if (h.diterima) {
            akhir = goal;
        } else if (!buntu.isEmpty()) {
            int posMaks = -1;
            for (Buntu b : buntu) posMaks = Math.max(posMaks, b.pos);
            for (Buntu b : buntu) {
                if (b.pos != posMaks) continue;
                if (terbaik == null || b.lenStack < terbaik.lenStack
                        || (b.lenStack == terbaik.lenStack && b.konf < terbaik.konf)) terbaik = b;
                if ("SISA".equals(b.jenis)) sisaFlag = true;
                else harapan.computeIfAbsent(b.fn == null ? "?" : b.fn, x -> new LinkedHashSet<>()).add(b.sym);
            }
            akhir = terbaik.konf;
        } else {
            akhir = 0;
        }
        List<Integer> jalur = new ArrayList<>();
        for (int c = akhir; c != -1; c = explored.get(c).parent) jalur.add(c);
        Collections.reverse(jalur);

        h.langkah = susunLangkah(tokens, explored, jalur);

        if (h.diterima) {
            Langkah l = salin(h.langkah.get(h.langkah.size() - 1));
            l.no = h.langkah.size();
            l.aksi = "TERIMA";
            l.ket = "Semua kata terbaca dan tumpukan kosong \u2192 kalimat DITERIMA oleh grammar.";
            l.aktif = -1;
            h.langkah.add(l);
            h.pesan = "Kalimat diterima: seluruh kata terbaca dan tumpukan kosong.";
        } else {
            h.pesan = terpotong
                    ? "Pemrosesan dihentikan karena melebihi batas " + MAX_KONFIGURASI + " konfigurasi."
                    : pesanGagal(tokens, terbaik == null ? 0 : terbaik.pos, harapan, sisaFlag);
            if (!terpotong && terbaik != null && terbaik.pos > 0 && terbaik.pos < n) {
                String symSebelum = null;
                for (Langkah x : h.langkah) if (x.matchNid >= 0 && x.matchIdx == terbaik.pos - 1) symSebelum = x.matchSym;
                Kata w = tokens.get(terbaik.pos);
                if ("vi".equals(symSebelum) && (w.tags.contains("n") || w.tags.contains("nprop")
                        || w.tags.contains("pron") || w.tags.contains("num")))
                    h.pesan += " Petunjuk: '" + tokens.get(terbaik.pos - 1).teks
                            + "' berkategori verba intransitif sehingga tidak dapat diikuti objek.";
            }
            Langkah l = salin(h.langkah.get(h.langkah.size() - 1));
            l.no = h.langkah.size();
            l.aksi = "BUNTU";
            l.ket = "Buntu (jalur terjauh sebelum backtracking): " + h.pesan;
            h.langkah.add(l);
        }

        // ---------- hasil per kata
        Node pohon = bangunPohon(h.langkah, h.langkah.size() - 1);
        String[] sym = new String[n], fn = new String[n];
        kumpulDaun(pohon, sym, fn);
        for (int i = 0; i < n; i++) {
            HasilKata hk = new HasilKata();
            hk.no = i + 1;
            hk.kata = tokens.get(i).teks;
            hk.sumber = tokens.get(i).sumber;
            if (sym[i] != null) {
                hk.kategori = sym[i] + " (" + Grammar.NAMA_T.get(sym[i]) + ")";
                if (fn[i] != null) { hk.fungsiKode = fn[i]; hk.fungsiNama = Grammar.NAMA_FUNGSI.get(fn[i]); }
            } else {
                hk.kategori = tokens.get(i).tagsTeks() + " ?";
            }
            h.kata.add(hk);
            if ("tebakan".equals(tokens.get(i).sumber))
                h.catatan.add("Kata '" + hk.kata + "' tidak ada di kamus, ditebak sebagai "
                        + (tokens.get(i).tags.contains("nprop") ? "nomina/nama" : "nomina")
                        + " (tambahkan ke kamus_tambahan.txt jika keliru).");
        }
        if (h.diterima) {
            StringJoiner sj = new StringJoiner("-");
            for (Node c : pohon.children) sj.add(c.fn);
            h.pola = sj.toString();
        }
        return h;
    }

    // ================================================================== bantu

    private static String kunci(Konf k) {
        StringBuilder sb = new StringBuilder().append(k.pos).append('|');
        for (Anak a : k.stack) sb.append(a.sym).append(' ');
        return sb.toString();
    }

    private static Langkah salin(Langkah a) {
        Langkah l = new Langkah();
        l.stack = new ArrayList<>(a.stack);
        l.pos = a.pos;
        l.sisa = a.sisa;
        l.aktif = a.aktif;
        l.ruleNo = a.ruleNo;
        return l;
    }

    private static List<Langkah> susunLangkah(List<Kata> tokens, List<Konf> explored, List<Integer> jalur) {
        List<Langkah> hasil = new ArrayList<>();
        for (int no = 0; no < jalur.size(); no++) {
            Konf k = explored.get(jalur.get(no));
            Langkah l = new Langkah();
            l.no = no;
            l.aksi = k.jenis;
            l.pos = k.pos;
            for (Anak a : k.stack) l.stack.add(a.sym);
            l.aktif = k.stack.length > 0 ? k.stack[0].nid : -1;
            StringJoiner sj = new StringJoiner(" ");
            for (int i = k.pos; i < tokens.size(); i++) sj.add(tokens.get(i).teks);
            l.sisa = sj.length() == 0 ? "(habis)" : sj.toString();
            switch (k.jenis) {
                case "AWAL":
                    l.ket = "Konfigurasi awal: tumpukan berisi simbol awal S = " + Grammar.S + ", pembaca di kata ke-1.";
                    break;
                case "EXPAND": {
                    Grammar.Aturan a = Grammar.P.get(k.ruleNo - 1);
                    l.ruleNo = a.no;
                    l.ket = "EXPAND: pop " + a.lhs + ", push " + a.rhsTeks() + "  [" + a + "]";
                    l.expandNid = k.nid;
                    l.anak = Arrays.asList(k.anak);
                    break;
                }
                default: {
                    l.ket = "MATCH: terminal '" + k.sym + "' cocok dengan kata '" + k.kata
                            + "' \u2192 pop, geser pembaca ke kata berikutnya.";
                    l.matchNid = k.nid; l.matchIdx = k.idx; l.matchKata = k.kata; l.matchSym = k.sym;
                }
            }
            hasil.add(l);
        }
        return hasil;
    }

    /** Membangun pohon urai dari langkah 0..sampai (untuk animasi langkah demi langkah). */
    public static Node bangunPohon(List<Langkah> langkah, int sampai) {
        Node root = new Node(0, Grammar.S, null);
        Map<Integer, Node> peta = new HashMap<>();
        peta.put(0, root);
        for (int i = 0; i <= sampai && i < langkah.size(); i++) {
            Langkah l = langkah.get(i);
            if (l.expandNid >= 0) {
                Node induk = peta.get(l.expandNid);
                induk.aturanNo = l.ruleNo;
                for (Anak a : l.anak) {
                    Node nd = new Node(a.nid, a.sym, a.fn);
                    peta.put(a.nid, nd);
                    induk.children.add(nd);
                }
            } else if (l.matchNid >= 0) {
                Node nd = peta.get(l.matchNid);
                nd.kata = l.matchKata;
                nd.idx = l.matchIdx;
            }
        }
        return root;
    }

    private static void kumpulDaun(Node nd, String[] sym, String[] fn) {
        if (nd.terminal() && nd.idx >= 0) { sym[nd.idx] = nd.label; fn[nd.idx] = nd.fn; }
        for (Node c : nd.children) kumpulDaun(c, sym, fn);
    }

    private static String pesanGagal(List<Kata> tokens, int pos, Map<String, Set<String>> harapan, boolean sisaFlag) {
        int n = tokens.size();
        StringBuilder sb = new StringBuilder();
        if (pos >= n) {
            sb.append("Kalimat belum lengkap setelah kata '").append(tokens.get(n - 1).teks).append("'.");
        } else {
            Kata w = tokens.get(pos);
            sb.append("Kata ke-").append(pos + 1).append(" '").append(w.teks).append("' (kategori: ")
              .append(w.tagsTeks()).append(") tidak dapat diterima di posisi ini.");
        }
        if (!harapan.isEmpty()) {
            sb.append(" Yang diharapkan: ");
            StringJoiner sj = new StringJoiner("; ");
            for (Map.Entry<String, Set<String>> e : harapan.entrySet()) {
                String nama = Grammar.NAMA_FUNGSI.containsKey(e.getKey())
                        ? Grammar.NAMA_FUNGSI.get(e.getKey()) + " (" + e.getKey() + ")" : "unsur lain";
                List<String> nm = new ArrayList<>();
                for (String t : e.getValue()) nm.add(Grammar.NAMA_T.get(t));
                String daftar = nm.size() > 5 ? String.join(", ", nm.subList(0, 5)) + ", dll" : String.join(", ", nm);
                sj.add(nama + ": " + daftar);
            }
            sb.append(sj).append('.');
        }
        if (sisaFlag && pos < n) sb.append(" Struktur kalimat sebenarnya sudah dapat berakhir sebelum kata ini.");
        return sb.toString();
    }

    /** Pohon urai dalam bentuk teks (untuk CLI dan laporan). */
    public static String pohonTeks(Node root) {
        StringBuilder sb = new StringBuilder();
        cetak(root, "", true, true, sb);
        return sb.toString();
    }

    private static void cetak(Node nd, String awalan, boolean terakhir, boolean akar, StringBuilder sb) {
        String label = nd.label + (nd.kata != null ? "  \"" + nd.kata + "\"" : "");
        if (akar) sb.append(label).append('\n');
        else sb.append(awalan).append(terakhir ? "`-- " : "|-- ").append(label).append('\n');
        String anak = akar ? "" : awalan + (terakhir ? "    " : "|   ");
        for (int i = 0; i < nd.children.size(); i++)
            cetak(nd.children.get(i), anak, i == nd.children.size() - 1, false, sb);
    }
}
