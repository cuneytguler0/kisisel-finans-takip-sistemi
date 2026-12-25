package exception;

/**
 * Gecersiz parametre, null deger veya kural disi islem durumlarinda firlatilan
 * unchecked (calisma zamani) ozel istisna sinifidir.
 */
public class GecersizIslemException extends RuntimeException {
    private final String hataKodu;

    public GecersizIslemException(String mesaj) {
        this(mesaj, "ERR_GENEL");
    }

    public GecersizIslemException(String mesaj, String hataKodu) {
        super(mesaj);
        this.hataKodu = hataKodu;
    }

    public String getHataKodu() {
        return hataKodu;
    }
}