package spok;

import java.util.*;

/**
 * Definisi formal Context-Free Grammar (CFG):  G = (V, T, P, S)
 *
 *   V : himpunan variabel / non-terminal
 *   T : himpunan terminal (kategori kata hasil analisis leksikal)
 *   P : himpunan aturan produksi  A -> alpha   (R1 ... R53)
 *   S : simbol awal = KALIMAT
 *
 * Nama variabel, terminal, dan nomor aturan di sini SAMA dengan yang ada di LAPORAN.md.
 */
public final class Grammar {
    private Grammar() {}

    /** Satu aturan produksi  lhs -> rhs[0] rhs[1] ... */
    public static final class Aturan {
        public final int no;
        public final String lhs;
        public final List<String> rhs;

        Aturan(int no, String lhs, List<String> rhs) {
            this.no = no;
            this.lhs = lhs;
            this.rhs = Collections.unmodifiableList(rhs);
        }

        public String rhsTeks() { return String.join(" ", rhs); }

        @Override public String toString() { return "R" + no + ": " + lhs + " \u2192 " + rhsTeks(); }
    }

    // ------------------------------------------------------------------ S
    public static final String S = "KALIMAT";

    // ------------------------------------------------------------------ V
    public static final List<String> V = List.of(
        "KALIMAT", "SUBJ", "PRED", "PRED_VT", "PRED_VI", "PRED_ADJ", "PRED_NOM",
        "PRED_NUM", "PRED_PREP", "OBJ", "KET", "FKET", "AUX", "FN", "FN_DASAR", "NH");
    public static final Set<String> V_SET = new HashSet<>(V);

    public static final Map<String, String> NAMA_V = new LinkedHashMap<>();

    // ------------------------------------------------------------------ T
    public static final List<String> T = List.of(
        "pron", "nprop", "n", "nw", "num", "det", "vt", "vi",
        "adj", "deg", "adv", "asp", "neg", "negn", "prep", "conj");
    public static final Set<String> T_SET = new HashSet<>(T);

    public static final Map<String, String> NAMA_T = new LinkedHashMap<>();
    public static final Map<String, String> CONTOH_T = new LinkedHashMap<>();

    // ------------------------------------------------------------------ P
    private static final String TEKS_ATURAN = """
        # --- Struktur kalimat dasar (S-P-O-K) ---
        KALIMAT -> SUBJ PRED
        KALIMAT -> SUBJ PRED_VT OBJ
        KALIMAT -> SUBJ PRED KET
        KALIMAT -> SUBJ PRED_VT OBJ KET
        KALIMAT -> KET SUBJ PRED
        KALIMAT -> KET SUBJ PRED_VT OBJ
        # --- Subjek dan Objek ---
        SUBJ -> FN
        OBJ -> FN
        # --- Predikat ---
        PRED -> PRED_VT
        PRED -> PRED_VI
        PRED -> PRED_ADJ
        PRED -> PRED_NOM
        PRED -> PRED_NUM
        PRED -> PRED_PREP
        PRED_VT -> vt
        PRED_VT -> AUX vt
        PRED_VI -> vi
        PRED_VI -> AUX vi
        PRED_ADJ -> adj
        PRED_ADJ -> AUX adj
        PRED_ADJ -> deg adj
        PRED_ADJ -> AUX deg adj
        PRED_NOM -> FN
        PRED_NOM -> negn FN
        PRED_NUM -> num
        PRED_PREP -> prep FN
        AUX -> neg
        AUX -> asp
        AUX -> neg asp
        AUX -> asp neg
        # --- Keterangan ---
        KET -> FKET
        KET -> FKET KET
        FKET -> prep FN
        FKET -> prep adj
        FKET -> adv
        FKET -> adv nw
        FKET -> nw det
        FKET -> nw nw
        FKET -> nw
        # --- Frasa nomina ---
        FN -> FN_DASAR
        FN -> FN_DASAR conj FN
        FN_DASAR -> pron
        FN_DASAR -> nprop
        FN_DASAR -> NH
        FN_DASAR -> NH det
        FN_DASAR -> num NH
        NH -> n
        NH -> n n
        NH -> n adj
        NH -> n pron
        NH -> n nprop
        NH -> n n adj
        NH -> n adj pron
        """;

    public static final List<Aturan> P;
    public static final Map<String, List<Aturan>> ATURAN_DARI = new LinkedHashMap<>();

    // ------------------------------------------------------------------ fungsi S-P-O-K
    private static final Map<String, String> KODE_FUNGSI = new HashMap<>();
    public static final Map<String, String> NAMA_FUNGSI = new LinkedHashMap<>();

    static {
        NAMA_V.put("KALIMAT", "Kalimat dasar (simbol awal S)");
        NAMA_V.put("SUBJ", "Subjek (S)");
        NAMA_V.put("PRED", "Predikat (P), umum");
        NAMA_V.put("PRED_VT", "Predikat verba transitif (boleh diikuti objek)");
        NAMA_V.put("PRED_VI", "Predikat verba intransitif");
        NAMA_V.put("PRED_ADJ", "Predikat adjektival");
        NAMA_V.put("PRED_NOM", "Predikat nominal");
        NAMA_V.put("PRED_NUM", "Predikat numeral");
        NAMA_V.put("PRED_PREP", "Predikat frasa preposisi");
        NAMA_V.put("OBJ", "Objek (O)");
        NAMA_V.put("KET", "Keterangan (K), satu atau lebih");
        NAMA_V.put("FKET", "Satu frasa keterangan");
        NAMA_V.put("AUX", "Kata bantu sebelum predikat (negasi/aspek)");
        NAMA_V.put("FN", "Frasa nomina (dapat digabung konjungsi)");
        NAMA_V.put("FN_DASAR", "Frasa nomina tunggal");
        NAMA_V.put("NH", "Inti frasa nomina + pewatas");

        String[][] t = {
            {"pron", "pronomina", "saya, dia, mereka"},
            {"nprop", "nama diri", "Budi, Bali"},
            {"n", "nomina", "buku, ibu, dapur"},
            {"nw", "nomina waktu", "pagi, sore, hari"},
            {"num", "numeralia", "dua, banyak, sebuah"},
            {"det", "demonstratif", "ini, itu"},
            {"vt", "verba transitif", "membaca, membeli"},
            {"vi", "verba intransitif", "tidur, pergi"},
            {"adj", "adjektiva", "besar, baru, cantik"},
            {"deg", "adverbia derajat", "sangat, agak"},
            {"adv", "adverbia waktu/cara", "kemarin, besok"},
            {"asp", "aspek/modalitas", "sedang, akan, sudah"},
            {"neg", "negasi verbal", "tidak, belum"},
            {"negn", "negasi nominal", "bukan"},
            {"prep", "preposisi", "di, ke, dari"},
            {"conj", "konjungsi", "dan, atau"}
        };
        for (String[] r : t) { NAMA_T.put(r[0], r[1]); CONTOH_T.put(r[0], r[2]); }

        List<Aturan> hasil = new ArrayList<>();
        for (String baris : TEKS_ATURAN.split("\n")) {
            baris = baris.trim();
            if (baris.isEmpty() || baris.startsWith("#")) continue;
            String[] bagian = baris.split("->");
            hasil.add(new Aturan(hasil.size() + 1, bagian[0].trim(),
                    new ArrayList<>(Arrays.asList(bagian[1].trim().split("\\s+")))));
        }
        P = Collections.unmodifiableList(hasil);
        for (Aturan a : P) ATURAN_DARI.computeIfAbsent(a.lhs, k -> new ArrayList<>()).add(a);

        KODE_FUNGSI.put("SUBJ", "S");
        KODE_FUNGSI.put("PRED", "P");
        KODE_FUNGSI.put("PRED_VT", "P");
        KODE_FUNGSI.put("OBJ", "O");
        KODE_FUNGSI.put("KET", "K");
        NAMA_FUNGSI.put("S", "Subjek");
        NAMA_FUNGSI.put("P", "Predikat");
        NAMA_FUNGSI.put("O", "Objek");
        NAMA_FUNGSI.put("K", "Keterangan");

        validasi();
    }

    /** Kode fungsi (S/P/O/K) untuk simbol anak langsung dari KALIMAT; null bila bukan. */
    public static String kodeFungsi(String simbol) { return KODE_FUNGSI.get(simbol); }

    private static void validasi() {
        if (!V_SET.contains(S)) throw new IllegalStateException("S bukan anggota V");
        for (String v : V) if (T_SET.contains(v)) throw new IllegalStateException("V dan T beririsan: " + v);
        for (Aturan a : P) {
            if (!V_SET.contains(a.lhs)) throw new IllegalStateException("Ruas kiri bukan variabel: " + a);
            for (String s : a.rhs)
                if (!V_SET.contains(s) && !T_SET.contains(s))
                    throw new IllegalStateException("Simbol tidak dikenal di " + a + ": " + s);
        }
        for (String v : V)
            if (!ATURAN_DARI.containsKey(v)) throw new IllegalStateException("Variabel tanpa aturan: " + v);
    }
}
