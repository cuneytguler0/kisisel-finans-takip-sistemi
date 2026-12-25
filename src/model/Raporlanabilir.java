package model;

/**
 * Rapor, ozet ve CSV ciktisi uretebilen finansal varliklar icin sozlesme.
 */
public interface Raporlanabilir {
    String raporOlustur();
    String ozetGetir();
    String csvFormatinaDonustur();
}