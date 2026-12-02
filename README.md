# Pengecekan Struktur Dasar Kalimat Bahasa Indonesia (S-P-O-K) dengan CFG — Java

Aplikasi desktop (Java Swing) yang memeriksa apakah sebuah kalimat Bahasa Indonesia memenuhi struktur
**Subjek – Predikat – Objek – Keterangan** memakai **Context-Free Grammar (CFG)** `G = (V, T, P, S)`,
lalu menampilkan fungsi tiap kata (S/P/O/K), proses mesin langkah demi langkah (isi tumpukan),
dan parse tree.

Tanpa library tambahan, hanya JDK.

![Tab Cek](docs/cek-valid.png)

## Fitur

* **Tab Cek** — ketik kalimat lalu tekan **Cek** (atau Enter):
  * hasil VALID / TIDAK VALID beserta pola (mis. `S-P-O-K`) dan alasan bila ditolak;
  * tabel per kata: kategori (terminal) dan fungsi **S / P / O / K**;
  * **proses langkah demi langkah**: tabel aksi (EXPAND / MATCH / TERIMA / BUNTU), isi **tumpukan**,
    sisa input, dan nomor aturan `Rn`; navigasi `|<  <  >  >|` atau **Putar** (animasi otomatis);
  * **parse tree** yang tumbuh sesuai langkah; simpul aktif diberi bingkai merah.
* **Tab Ringkasan** — **persentase keberhasilan sejak mesin dijalankan** (kalimat diterima ÷ total pengecekan),
  jumlah valid/tidak valid, pola yang terdeteksi, dan riwayat pengecekan. Tombol *Reset statistik* tersedia.

## Prasyarat

**JDK 17 atau lebih baru** (perlu `javac`, bukan hanya JRE). Cek dengan:

```
java -version
javac -version
```

Unduh JDK gratis dari https://adoptium.net bila belum ada.


### Windows

Klik dua kali `build.bat`, lalu `run.bat` (atau jalankan keduanya dari Command Prompt di folder ini).

### Tanpa skrip (semua sistem)

```sh
javac -encoding UTF-8 -d out src/spok/*.java
java -cp out spok.Main
```

> Jalankan dari **folder proyek ini** agar berkas `kamus_tambahan.txt` terbaca.

### Mode teks (tanpa GUI)

```sh
java -cp out spok.Main "Ibu memasak nasi di dapur"
```

Mencetak hasil, tabel per kata, seluruh langkah proses, dan parse tree dalam bentuk teks.

### Uji otomatis

```sh
./test.sh          # Windows: test.bat
```

Menjalankan 23 kasus (kalimat valid dan tidak valid). Harus berakhir dengan `Lulus: 23  Gagal: 0`.

## Contoh kalimat

| Valid | Pola |
|---|---|
| Ibu memasak nasi di dapur | S-P-O-K |
| Kemarin kakak membeli sepatu baru | K-S-P-O |
| Budi dan Siti pergi ke sekolah pagi ini | S-P-K |
| Ayah saya guru | S-P |
| Buku itu sangat mahal | S-P |

| Tidak valid | Alasan |
|---|---|
| Dia tidur buku | verba intransitif tidak boleh diikuti objek |
| Makan saya nasi | kalimat tidak boleh dimulai verba |
| Ibu membaca di | preposisi belum diikuti frasa nomina |

Di aplikasi, daftar contoh ada pada kotak **Contoh** di tab Cek.

## Struktur proyek

```
.
├── README.md
├── LAPORAN.md              # definisi formal G = (V, T, P, S), tabel aturan, PDA, contoh proses, hasil uji
├── kamus_tambahan.txt      # tambahan kata (opsional)
├── build.sh / run.sh / test.sh      (Windows: build.bat / run.bat / test.bat)
├── docs/                   # tangkapan layar
└── src/spok/
    ├── Grammar.java        # G = (V, T, P, S): variabel, terminal, aturan R1…R53, simbol awal
    ├── Lexicon.java        # kamus + heuristik imbuhan: kata -> terminal
    ├── Parser.java         # mesin pengurai (simulasi PDA), pencatat langkah, pohon urai
    ├── Statistik.java      # statistik tab Ringkasan
    ├── MainPanel.java      # isi GUI (tab Ringkasan dan Cek)
    ├── MainFrame.java      # jendela
    ├── TreePanel.java      # penggambar parse tree
    ├── Main.java           # titik masuk (GUI / CLI)
    ├── Kata.java
    └── TestModel.java      # uji otomatis
```

Nama variabel, terminal, status mesin (aksi), dan nomor aturan di kode **sama** dengan yang ada di `LAPORAN.md`.

## Cara kerja singkat

1. **Analisis leksikal** (`Lexicon`): tiap kata diubah menjadi himpunan kategori (terminal), mis. `makan` = `{vt, vi}`.
2. **CFG** (`Grammar`): aturan produksi R1…R53 dengan simbol awal `KALIMAT`.
3. **Pengurai** (`Parser`): simulasi PDA nondeterministik — tumpukan berisi `KALIMAT`; variabel di puncak
   diganti ruas kanan aturan (EXPAND), terminal di puncak dicocokkan dengan kata (MATCH); diterima bila kata
   habis dan tumpukan kosong. Pilihan aturan diselesaikan dengan DFS + backtracking.

Algoritma di luar CFG (kamus/heuristik imbuhan dan DFS + backtracking) dijelaskan di `LAPORAN.md` bagian 5.

## Menambah kata ke kamus

Kata yang tidak ada di kamus ditebak sebagai nomina dan ditandai pada banner (*tebakan*).
Untuk mengoreksi, tambahkan ke `kamus_tambahan.txt`, satu kata per baris:

```
rendang = n
mengepel = vt
imut = adj
```

Tag yang tersedia: `pron nprop n nw num det vt vi adj deg adv asp neg negn prep conj`
(arti tiap tag ada di `LAPORAN.md` bagian 2.2). Restart aplikasi setelah mengubah berkas.

## Mengubah / menambah aturan grammar

Aturan ada pada teks `TEKS_ATURAN` di `src/spok/Grammar.java`, satu aturan per baris (`A -> B C`).
Setelah diubah, jalankan ulang `build`. Grammar divalidasi saat program mulai (variabel tak dikenal,
variabel tanpa aturan, dsb. akan menghasilkan pesan galat yang jelas). Hindari rekursi kiri.
Nomor aturan (R1, R2, …) mengikuti urutan baris.

## Keterbatasan

Kalimat tunggal berita; tanpa pelengkap, pasif, dan kalimat majemuk bertingkat; cakupan kamus terbatas;
bila kalimat ambigu hanya satu parse yang ditampilkan. Rincian di `LAPORAN.md` bagian 9.

## Pemecahan masalah

| Masalah | Solusi |
|---|---|
| `javac: command not found` | Yang terpasang hanya JRE. Pasang **JDK** 17+ lalu buka terminal baru. |
| `HeadlessException` | Dijalankan di lingkungan tanpa layar (server/SSH). Gunakan mode teks atau desktop biasa. |
| Karakter panah/simbol tampak aneh di terminal Windows | Hanya tampilan terminal; jalankan `chcp 65001` sebelum mode teks. GUI tidak terpengaruh. |
| Kata baru ditolak/salah kategori | Tambahkan ke `kamus_tambahan.txt` (lihat di atas). |
