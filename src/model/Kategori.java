package model;

/**
 * Formda tanimlanan harcama/islem kategorileri ve varsayilan aylik limitleri.
 */
public enum Kategori {
    GIDA("Gida", 8000.0),
    ULASIM("Ulasim", 3000.0),
    FATURA("Fatura", 4500.0),
    EGITIM("Egitim", 5000.0),
    DIGER("Diger", 3000.0);

    private final String gorunenAd;
    private final double varsayilanAylikLimit;

    Kategori(String gorunenAd, double varsayilanAylikLimit) {
        this.gorunenAd = gorunenAd;
        this.varsayilanAylikLimit = varsayilanAylikLimit;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    public double getVarsayilanAylikLimit() {
        return varsayilanAylikLimit;
    }

    /**
     * Metin olarak girilen kategori adini uygun Enum sabitine cevirir.
     */
    public static Kategori metindenBul(String metin) {
        if (metin == null || metin.trim().isEmpty()) {
            return DIGER;
        }
        String aranan = metin.trim().toUpperCase(java.util.Locale.ROOT);
        for (Kategori k : values()) {
            if (k.name().equalsIgnoreCase(aranan) || k.gorunenAd.equalsIgnoreCase(aranan)) {
                return k;
            }
        }
        return DIGER;
    }
}