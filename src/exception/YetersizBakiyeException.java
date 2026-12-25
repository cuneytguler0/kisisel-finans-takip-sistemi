package exception;

/**
 * Hesap bakiyesi veya kredi karti limiti yetersiz oldugunda firlatilan
 * checked (kontrol edilen) ozel istisna sinifidir.
 */
public class YetersizBakiyeException extends Exception {
    private final double mevcutBakiye;
    private final double talepEdilenTutar;

    public YetersizBakiyeException(String mesaj) {
        this(mesaj, 0.0, 0.0);
    }

    public YetersizBakiyeException(String mesaj, double mevcutBakiye, double talepEdilenTutar) {
        super(mesaj);
        this.mevcutBakiye = mevcutBakiye;
        this.talepEdilenTutar = talepEdilenTutar;
    }

    public double getMevcutBakiye() {
        return mevcutBakiye;
    }

    public double getTalepEdilenTutar() {
        return talepEdilenTutar;
    }
}