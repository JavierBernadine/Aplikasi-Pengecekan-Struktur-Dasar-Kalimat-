package spok;

import java.util.Set;

/** Satu kata hasil analisis leksikal: teks asli, himpunan kategori (terminal) yang mungkin, dan sumbernya. */
public final class Kata {
    public final String teks;
    public final Set<String> tags;
    public final String sumber;

    public Kata(String teks, Set<String> tags, String sumber) {
        this.teks = teks;
        this.tags = tags;
        this.sumber = sumber;
    }

    public String tagsTeks() { return String.join("/", tags); }
}
