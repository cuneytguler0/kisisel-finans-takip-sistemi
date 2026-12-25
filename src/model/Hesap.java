package model;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;
import java.util.Locale;
import java.util.Objects;

/**
 * Tum finansal hesap turleri icin temel soyut (abstract) ust sinif.
 */
public abstract class Hesap implements Raporlanabilir {
    public static final byte MIN_RISK_SEVIYESI = 1;
    public static final byte MAKS_RISK_SEVIYESI = 5;

    private static int toplamHesapSayisi;

    // Baslangic durumunu hazirlayan static blok
    static {
        toplamHesapSayisi = 0;
    }

    private final String hesapId;
    private String hesapAdi;
    private double bakiye;
    private char paraBirimiKodu; // Ornek: 'T' (TL), '$' (USD), 'E' (EUR)
    private boolean aktifMi;
    private byte riskSeviyesi;

    /**
     * Kisa yapici - constructor overloading ve this(...) kullanimi.
     */
    public Hesap(String hesapId, String hesapAdi, double bakiye) {
        this(hesapId, hesapAdi, bakiye, 'T', true, (byte) 1);
    }

    /**
     * Tam parametreli yapici.
     */
    public Hesap(String hesapId, String hesapAdi, double bakiye,
                 char paraBirimiKodu, boolean aktifMi, byte riskSeviyesi) {
        if (hesapId == null || hesapId.trim().isEmpty()) {
            throw new GecersizIslemException("Hesap ID bos olamaz.", "ERR_HESAP_ID");
        }
        if (hesapId.contains(";")) {
            throw new GecersizIslemException("Hesap ID ';' karakteri iceremez.", "ERR_HESAP_ID");
        }
        this.hesapId = hesapId.trim().toUpperCase(Locale.ROOT);
        setHesapAdi(hesapAdi);
        setBakiye(bakiye);
        setParaBirimiKodu(paraBirimiKodu);
        setAktifMi(aktifMi);
        setRiskSeviyesi(riskSeviyesi);
        toplamHesapSayisi++;
    }

    // --- Soyut (Abstract) Metotlar ---

    public abstract void paraCek(double tutar) throws YetersizBakiyeException;

    public abstract double kullanilabilirBakiyeHesapla();

    public abstract String hesapTuruAdi();

    // --- Somut (Concrete) Metotlar ---

    /**
     * Hesaba para yatirir (method overloading #1).
     */
    public void paraYatir(double tutar) {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new GecersizIslemException("Yatirilan tutar sifirdan buyuk ve gecerli olmalidir.", "ERR_TUTAR");
        }
        bakiyeGuncelle(this.bakiye + tutar);
    }

    /**
     * Aciklama ile hesaba para yatirir (method overloading #2).
     */
    public void paraYatir(double tutar, String aciklama) {
        if (aciklama == null || aciklama.trim().isEmpty()) {
            throw new GecersizIslemException("Yatirma aciklamasi bos olamaz.", "ERR_ACIKLAMA");
        }
        paraYatir(tutar);
    }

    /**
     * Alt siniflar tarafindan degistirilmesini onlemek icin final tanimlanmistir.
     */
    public final String hesapKimlikBilgisi() {
        return "[" + hesapId + "] " + hesapAdi + " (" + hesapTuruAdi() + ")";
    }

    /**
     * Yalnizca alt siniflarin bakiyeyi kontrollu guncellemesi icin protected tanimlanmistir.
     */
    protected void bakiyeGuncelle(double yeniBakiye) {
        this.bakiye = yeniBakiye;
    }

    /**
     * Alt siniflarin islem komisyonu hesaplamasi icin protected yardimci metot.
     */
    protected double komisyonHesapla(double tutar, double oran) {
        return tutar * (oran / 100.0);
    }

    public static int getToplamHesapSayisi() {
        return toplamHesapSayisi;
    }

    public static void sayaciSifirla() {
        toplamHesapSayisi = 0;
    }

    public static void sayaciAyarla(int yeniDeger) {
        toplamHesapSayisi = Math.max(0, yeniDeger);
    }

    // --- Getter ve Setter Metotlari ---

    public String getHesapId() {
        return hesapId;
    }

    public String getHesapAdi() {
        return hesapAdi;
    }

    public void setHesapAdi(String hesapAdi) {
        if (hesapAdi == null || hesapAdi.trim().isEmpty()) {
            throw new GecersizIslemException("Hesap adi null veya bos olamaz.", "ERR_HESAP_ADI");
        }
        this.hesapAdi = hesapAdi.trim().replace(";", ",");
    }

    public double getBakiye() {
        return bakiye;
    }

    public void setBakiye(double bakiye) {
        if (Double.isNaN(bakiye) || Double.isInfinite(bakiye)) {
            throw new GecersizIslemException("Bakiye gecerli bir sayi olmalidir.", "ERR_BAKIYE");
        }
        this.bakiye = bakiye;
    }

    public char getParaBirimiKodu() {
        return paraBirimiKodu;
    }

    public void setParaBirimiKodu(char paraBirimiKodu) {
        if (paraBirimiKodu != 'T' && paraBirimiKodu != '$' && paraBirimiKodu != 'E') {
            throw new GecersizIslemException("Gecersiz para birimi kodu (T, $, E olmali).", "ERR_PARA_BIRIMI");
        }
        this.paraBirimiKodu = paraBirimiKodu;
    }

    public boolean isAktifMi() {
        return aktifMi;
    }

    public void setAktifMi(boolean aktifMi) {
        this.aktifMi = aktifMi;
    }

    public byte getRiskSeviyesi() {
        return riskSeviyesi;
    }

    public void setRiskSeviyesi(byte riskSeviyesi) {
        if (riskSeviyesi < MIN_RISK_SEVIYESI || riskSeviyesi > MAKS_RISK_SEVIYESI) {
            throw new GecersizIslemException(
                    "Risk seviyesi " + MIN_RISK_SEVIYESI + "-" + MAKS_RISK_SEVIYESI + " arasinda olmalidir.",
                    "ERR_RISK"
            );
        }
        this.riskSeviyesi = riskSeviyesi;
    }

    // --- Raporlanabilir Metotlari ---

    @Override
    public String raporOlustur() {
        return String.format(
                "Hesap: %s | Tur: %s | Bakiye: %.2f %c | Kullanilabilir: %.2f %c | Durum: %s",
                hesapAdi, hesapTuruAdi(), bakiye, paraBirimiKodu,
                kullanilabilirBakiyeHesapla(), paraBirimiKodu,
                aktifMi ? "Aktif" : "Pasif"
        );
    }

    @Override
    public String ozetGetir() {
        return hesapKimlikBilgisi() + " -> Bakiye: " + String.format("%.2f %c", bakiye, paraBirimiKodu);
    }

    @Override
    public String csvFormatinaDonustur() {
        return String.join(";",
                hesapTuruAdi(),
                hesapId,
                hesapAdi,
                String.valueOf(bakiye),
                String.valueOf(paraBirimiKodu),
                String.valueOf(aktifMi),
                String.valueOf(riskSeviyesi)
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Hesap)) return false;
        Hesap diger = (Hesap) o;
        return Objects.equals(this.hesapId, diger.hesapId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hesapId);
    }

    @Override
    public String toString() {
        return ozetGetir();
    }
}