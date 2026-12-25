package model;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;

/**
 * Kredi karti limiti, donem borcu ve puan takibini yapan 3. seviye alt sinif.
 * Bakiye degeri 0 veya negatif (borc) olarak tutulur; odeme yapildikca 0'a yaklasir.
 */
public class KrediKartiHesabi extends BankaHesabi {
    public static final double ASGARI_ODEME_ORANI = 0.20;

    private double krediLimiti;
    private byte hesapKesimGunu;
    private float gecikmeFaizOrani;
    private int birikenPuan;

    public KrediKartiHesabi(String hesapId, String hesapAdi, double bakiye,
                            String bankaAdi, String iban, double krediLimiti) {
        this(hesapId, hesapAdi, bakiye, 'T', true, (byte) 4, bankaAdi, iban,
                (short) 2020, 4.25f, krediLimiti, (byte) 15, 4.55f, 0);
    }

    public KrediKartiHesabi(String hesapId, String hesapAdi, double bakiye, char paraBirimiKodu,
                            boolean aktifMi, byte riskSeviyesi, String bankaAdi, String iban,
                            short subeKodu, float yillikFaizOrani, double krediLimiti,
                            byte hesapKesimGunu, float gecikmeFaizOrani, int birikenPuan) {
        super(hesapId, hesapAdi, bakiye, paraBirimiKodu, aktifMi, riskSeviyesi,
                bankaAdi, iban, subeKodu, yillikFaizOrani);
        setKrediLimiti(krediLimiti);
        setHesapKesimGunu(hesapKesimGunu);
        setGecikmeFaizOrani(gecikmeFaizOrani);
        setBirikenPuan(birikenPuan);
    }

    @Override
    public void paraCek(double tutar) throws YetersizBakiyeException {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new GecersizIslemException("Harcama tutari pozitif ve gecerli olmalidir.", "ERR_TUTAR");
        }
        double kalanLimit = kullanilabilirBakiyeHesapla();
        if (tutar > kalanLimit) {
            throw new YetersizBakiyeException(
                    "Kredi karti limiti yetersiz.",
                    kalanLimit,
                    tutar
            );
        }
        bakiyeGuncelle(getBakiye() - tutar);
        // Explicit tip donusumu: her 100 birim harcamada 1 puan kazanilir
        int kazanilanPuan = (int) (tutar / 100.0);
        this.birikenPuan += kazanilanPuan;
    }

    @Override
    public double kullanilabilirBakiyeHesapla() {
        return krediLimiti + getBakiye();
    }

    public double asgariOdemeTutariHesapla() {
        return getBakiye() < 0 ? Math.abs(getBakiye()) * ASGARI_ODEME_ORANI : 0.0;
    }

    @Override
    public String hesapTuruAdi() {
        return "KREDI_KARTI";
    }

    public double getKrediLimiti() {
        return krediLimiti;
    }

    public void setKrediLimiti(double krediLimiti) {
        if (Double.isNaN(krediLimiti) || Double.isInfinite(krediLimiti) || krediLimiti <= 0) {
            throw new GecersizIslemException("Kredi limiti sifirdan buyuk olmalidir.", "ERR_KREDI_LIMIT");
        }
        this.krediLimiti = krediLimiti;
    }

    public byte getHesapKesimGunu() {
        return hesapKesimGunu;
    }

    public void setHesapKesimGunu(byte hesapKesimGunu) {
        if (hesapKesimGunu < 1 || hesapKesimGunu > 28) {
            throw new GecersizIslemException("Hesap kesim gunu 1-28 arasinda olmalidir.", "ERR_KESIM_GUNU");
        }
        this.hesapKesimGunu = hesapKesimGunu;
    }

    public float getGecikmeFaizOrani() {
        return gecikmeFaizOrani;
    }

    public void setGecikmeFaizOrani(float gecikmeFaizOrani) {
        if (gecikmeFaizOrani < 0.0f || gecikmeFaizOrani > 50.0f) {
            throw new GecersizIslemException("Gecikme faizi 0-50 araliginda olmalidir.", "ERR_GECIKME_FAIZ");
        }
        this.gecikmeFaizOrani = gecikmeFaizOrani;
    }

    public int getBirikenPuan() {
        return birikenPuan;
    }

    public void setBirikenPuan(int birikenPuan) {
        if (birikenPuan < 0) {
            throw new GecersizIslemException("Biriken puan negatif olamaz.", "ERR_PUAN");
        }
        this.birikenPuan = birikenPuan;
    }

    @Override
    public String ozetGetir() {
        return super.ozetGetir() + String.format(" | Limit: %.2f | Kalan: %.2f | Puan: %d",
                krediLimiti, kullanilabilirBakiyeHesapla(), birikenPuan);
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + krediLimiti + ";"
                + hesapKesimGunu + ";" + gecikmeFaizOrani + ";" + birikenPuan;
    }

    @Override
    public String toString() {
        return ozetGetir();
    }
}