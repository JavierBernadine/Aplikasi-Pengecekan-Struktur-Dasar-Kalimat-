package spok;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Analisis leksikal: memecah kalimat menjadi kata lalu menentukan himpunan kategori (terminal T)
 * tiap kata. Urutan: angka -> kamus -> huruf kapital (nama) -> reduplikasi -> klitik -> imbuhan -> tebakan.
 *
 * Catatan: tahap ini BUKAN bagian dari CFG; CFG bekerja pada terminal (kategori kata) yang dihasilkan di sini.
 */
public final class Lexicon {
    private Lexicon() {}

    private static final Map<String, Set<String>> KAMUS = new HashMap<>();
    private static final Set<String> TAMBAHAN = new HashSet<>();
    private static final Pattern TOKEN = Pattern.compile("[\\p{L}\\p{N}]+(?:[-'][\\p{L}\\p{N}]+)*");
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private static void tambah(String tag, String kata) {
        for (String w : kata.trim().split("\\s+"))
            KAMUS.computeIfAbsent(w, k -> new LinkedHashSet<>()).add(tag);
    }

    static {
        tambah("pron", "saya aku kamu engkau anda dia ia beliau kami kita mereka kalian");
        tambah("nprop", "budi siti ani andi dewi rina joko made wayan putu nyoman ketut ahmad ali fitri dian agus bayu "
                + "tono tini lina rudi bali jakarta bandung surabaya yogyakarta medan denpasar indonesia jawa sumatera "
                + "kalimantan sulawesi papua lombok ubud kuta");
        tambah("n", "ibu bapak ayah adik kakak nenek kakek guru murid siswa dosen mahasiswa dokter petani nelayan "
                + "pedagang polisi sopir anak teman sahabat kawan tetangga pak bu kucing anjing ayam burung ikan sapi "
                + "kambing kuda nasi roti kue buku majalah koran surat tas baju celana sepatu topi meja kursi rumah "
                + "sekolah kampus kantor pasar toko dapur kamar kebun taman sawah laut pantai gunung sungai jalan kota "
                + "desa negara perpustakaan masjid gereja pura bandara stasiun mobil motor sepeda bus kereta pesawat "
                + "kapal bola lagu cerita puisi pelajaran tugas pekerjaan makanan minuman air susu teh kopi gula garam "
                + "buah apel pisang mangga jeruk sayur sayuran bunga pohon kayu batu pasir uang gaji harga komputer "
                + "laptop telepon ponsel televisi radio lampu pintu jendela lantai atap gambar foto film musik "
                + "permainan olahraga matematika bahasa sampah pakaian piring gelas sendok pisau lukisan kado hadiah "
                + "paket tamu pembeli penjual pemain atlet artis penyanyi pelajar penulis pelukis pasien perawat "
                + "atas bawah depan belakang samping luar tengah sebelah minggu");
        tambah("nw", "pagi siang sore malam hari minggu bulan tahun subuh senin selasa rabu kamis jumat sabtu");
        tambah("num", "satu dua tiga empat lima enam tujuh delapan sembilan sepuluh sebelas seratus seribu banyak "
                + "beberapa semua sedikit seorang sebuah seekor");
        tambah("det", "ini itu tersebut");
        // verba transitif
        tambah("vt", "ambil bawa buka tutup lihat dengar cari pakai bantu panggil pukul tendang jual beli kirim terima "
                + "beri pegang angkat tarik dorong membeli menjual mengambil membawa membuka menutup melihat mendengar "
                + "mencari memakai membantu memanggil memukul menendang memakan meminum membuat mengirim menerima "
                + "memberi mengajak menonton mendengarkan melukis memotong memetik memancing menolong menjaga "
                + "mengajarkan memeriksa mengisi menaruh meletakkan membangun menjahit menyetir menyapu mengerjakan "
                + "menyiram menanam memelihara memperbaiki membersihkan menyanyikan mengendarai membayar mengunjungi "
                + "menemui menyukai mencintai menyayangi menggunakan memilih memasukkan mengeluarkan menyimpan "
                + "membereskan mengantar menjemput membuang mengangkat mendorong menarik");
        // verba intransitif
        tambah("vi", "tidur pergi datang pulang tiba lari duduk berdiri berjalan berlari berenang bekerja berangkat "
                + "bernyanyi berbicara bersekolah menangis tertawa tersenyum mandi bangun terbang tinggal berlibur "
                + "berdoa istirahat beristirahat bersepeda berkumpul menginap hidup meninggal lahir jatuh terjatuh "
                + "tenggelam berhenti berdagang berjualan jalan");
        // verba yang dapat transitif maupun intransitif
        String dual = "makan minum baca membaca tulis menulis masak memasak nyanyi menyanyi belajar bermain mengajar "
                + "menggambar menari mencuci cuci mengetik naik masuk keluar turun";
        tambah("vt", dual);
        tambah("vi", dual);
        tambah("adj", "besar kecil baru lama tinggi rendah panjang pendek cantik indah bagus baik buruk jelek pintar "
                + "bodoh rajin malas senang sedih bahagia marah takut lapar haus lelah capek sakit sehat kuat lemah "
                + "mahal murah cepat lambat pelan dekat jauh dingin panas hangat sejuk bersih kotor basah kering "
                + "penuh kosong ramai sepi gemuk kurus muda tua kaya miskin manis asin pahit pedas enak lezat segar "
                + "goreng merah biru hijau kuning putih hitam coklat mudah sulit sukar penting luas sempit tebal "
                + "tipis berat ringan terang gelap sibuk nyaman aman lucu seru menarik menyenangkan membosankan");
        tambah("deg", "sangat agak cukup paling lebih terlalu amat kurang");
        tambah("adv", "kemarin tadi besok lusa nanti sekarang kini dulu segera pelan-pelan cepat-cepat diam-diam baik-baik");
        tambah("asp", "sedang akan sudah telah masih pernah selalu sering jarang harus bisa dapat mau ingin boleh mesti sempat");
        tambah("neg", "tidak tak belum");
        tambah("negn", "bukan");
        tambah("prep", "di ke dari pada untuk dengan bersama kepada dalam sampai tanpa");
        tambah("conj", "dan serta atau");

        muatTambahan(Paths.get("kamus_tambahan.txt"));
    }

    /** Muat kamus_tambahan.txt (format: kata = tag1, tag2). Diabaikan jika berkas tidak ada. */
    private static void muatTambahan(Path berkas) {
        if (!Files.isRegularFile(berkas)) return;
        try {
            for (String baris : Files.readAllLines(berkas, StandardCharsets.UTF_8)) {
                baris = baris.trim();
                if (baris.isEmpty() || baris.startsWith("#") || !baris.contains("=")) continue;
                String[] b = baris.split("=", 2);
                String kata = b[0].trim().toLowerCase(ID);
                for (String tag : b[1].split(",")) {
                    tag = tag.trim();
                    if (Grammar.T_SET.contains(tag)) {
                        tambah(tag, kata);
                        TAMBAHAN.add(kata);
                    } else if (!tag.isEmpty()) {
                        System.err.println("kamus_tambahan.txt: tag tidak dikenal '" + tag + "' untuk kata '" + kata + "'");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca kamus_tambahan.txt: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ tokenisasi
    public static List<String> tokenisasi(String kalimat) {
        List<String> hasil = new ArrayList<>();
        Matcher m = TOKEN.matcher(kalimat);
        while (m.find()) hasil.add(m.group());
        return hasil;
    }

    public static List<Kata> analisisKalimat(String kalimat) {
        List<Kata> hasil = new ArrayList<>();
        List<String> tok = tokenisasi(kalimat);
        for (int i = 0; i < tok.size(); i++) hasil.add(analisisKata(tok.get(i), i == 0));
        return hasil;
    }

    // ------------------------------------------------------------------ analisis satu kata
    public static Kata analisisKata(String teks, boolean awalKalimat) {
        String low = teks.toLowerCase(ID);

        if (low.matches("\\d+([.,]\\d+)?"))
             return new Kata(teks, urut(Set.of("num")), "angka");

        Set<String> t = KAMUS.get(low);
        if (t != null) 
            return new Kata(teks, urut(t), TAMBAHAN.contains(low) ? "kamus tambahan" : "kamus");

        boolean kapital = Character.isUpperCase(teks.charAt(0));
        if (kapital && !awalKalimat) 
            return new Kata(teks, urut(Set.of("nprop")), "huruf kapital");

        if (low.contains("-")) {
            String[] b = low.split("-");
            if (b.length == 2 && b[0].equals(b[1]) && KAMUS.containsKey(b[0]))
                return new Kata(teks, urut(KAMUS.get(b[0])), "reduplikasi");
        }

        for (String suf : new String[]{"nya", "ku", "mu"}) {
            if (low.endsWith(suf) && low.length() > suf.length() + 2) {
                String akar = low.substring(0, low.length() - suf.length());
                Set<String> ta = KAMUS.get(akar);
                if (ta != null && ta.contains("n"))
                    return new Kata(teks, urut(Set.of("n")), "akar '" + akar + "' + -" + suf);
            }
        }

        Kata imb = tebakImbuhan(teks, low);
        if (imb != null) return imb;

        return new Kata(teks, urut(kapital ? Set.of("nprop", "n") : Set.of("n")), "tebakan");
    }

    private static Kata tebakImbuhan(String teks, String w) {
        if (w.length() >= 6 && w.matches("^(meny|meng|mem|men|me).*")) {
            if (w.endsWith("kan") || w.endsWith("i")) return new Kata(teks, urut(Set.of("vt")), "imbuhan meN- + sufiks");
            return new Kata(teks, urut(Set.of("vt", "vi")), "imbuhan meN-");
        }
        if (w.length() >= 6 && w.startsWith("ber")) return new Kata(teks, urut(Set.of("vi")), "imbuhan ber-");
        if (w.length() >= 6 && w.startsWith("ter")) return new Kata(teks, urut(Set.of("vi", "adj")), "imbuhan ter-");
        if (w.length() >= 7 && w.matches("^(pe|per|ke)\\p{L}+an$")) return new Kata(teks, urut(Set.of("n")), "konfiks pe-/ke- + -an");
        if (w.length() >= 6 && w.endsWith("an")) return new Kata(teks, urut(Set.of("n")), "sufiks -an");
        return null;
    }

    /** Urutkan himpunan tag mengikuti urutan terminal di Grammar.T agar tampilan stabil. */
    private static Set<String> urut(Set<String> tags) {
        Set<String> hasil = new LinkedHashSet<>();
        for (String x : Grammar.T) if (tags.contains(x)) hasil.add(x);
        return hasil;
    }
}
