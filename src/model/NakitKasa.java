package model;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;

/**
 * Fiziksel nakit kasa / cuzdan varliklarini modelleyen alt sinif.
 */
public class NakitKasa extends Hesap {
    private String konum;
    private double guvenlikLimiti;
    private boolean yedekKasaMi;
    private int islemAdedi;

    public NakitKasa(String hesapId, String hesapAdi, double bakiye, String konum) {
        this(hesapId, hesapAdi, bakiye, 'T', true, (byte) 3, konum, 15000.0, false, 0);
    }

    public NakitKasa(String hesapId, String hesapAdi, double bakiye, char paraBirimiKodu,
                     boolean aktifMi, byte riskSeviyesi, String konum, double guvenlikLimiti,
                     boolean yedekKasaMi, int islemAdedi) {
        super(hesapId, hesapAdi, bakiye, paraBirimiKodu, aktifMi, riskSeviyesi);
        setKonum(konum);
        setGuvenlikLimiti(guvenlikLimiti);
        setYedekKasaMi(yedekKasaMi);
        setIslemAdedi(islemAdedi);
    }

    @Override
    public void paraCek(double tutar) throws YetersizBakiyeException {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new GecersizIslemException("Cekilen nakit tutar pozitif ve gecerli olmalidir.", "ERR_TUTAR");
        }
        if (tutar > getBakiye()) {
            throw new YetersizBakiyeException(
                    "Nakit kasada yeterli tutar bulunmuyor.",
                    getBakiye(),
                    tutar
            );
        }
        bakiyeGuncelle(getBakiye() - tutar);
        islemAdedi++;
    }

    @Override
    public void paraYatir(double tutar) {
        super.paraYatir(tutar);
        islemAdedi++;
    }

    @Override
    public double kullanilabilirBakiyeHesapla() {
        return getBakiye();
    }

    @Override
    public String hesapTuruAdi() {
        return "NAKIT";
    }

    @Override
    public void setBakiye(double bakiye) {
        if (Double.isNaN(bakiye) || Double.isInfinite(bakiye) || bakiye < 0) {
            throw new GecersizIslemException("Nakit kasa bakiyesi negatif olamaz.", "ERR_NAKIT_BAKIYE");
        }
        super.setBakiye(bakiye);
    }

    public String getKonum() {
        return konum;
    }

    public void setKonum(String konum) {
        if (konum == null || konum.trim().isEmpty()) {
            throw new GecersizIslemException("Nakit kasa konumu bos olamaz.", "ERR_KONUM");
        }
        this.konum = konum.trim().replace(";", ",");
    }

    public double getGuvenlikLimiti() {
        return guvenlikLimiti;
    }

    public void setGuvenlikLimiti(double guvenlikLimiti) {
        if (guvenlikLimiti < 0) {
            throw new GecersizIslemException("Guvenlik limiti negatif olamaz.", "ERR_GUVENLIK");
        }
        this.guvenlikLimiti = guvenlikLimiti;
    }

    public boolean isYedekKasaMi() {
        return yedekKasaMi;
    }

    public void setYedekKasaMi(boolean yedekKasaMi) {
        this.yedekKasaMi = yedekKasaMi;
    }

    public int getIslemAdedi() {
        return islemAdedi;
    }

    public void setIslemAdedi(int islemAdedi) {
        if (islemAdedi < 0) {
            throw new GecersizIslemException("Islem adedi negatif olamaz.", "ERR_ADET");
        }
        this.islemAdedi = islemAdedi;
    }

    @Override
    public String ozetGetir() {
        return super.ozetGetir() + " | Konum: " + konum + " | Islem Sayisi: " + islemAdedi;
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + konum + ";" + guvenlikLimiti + ";"
                + yedekKasaMi + ";" + islemAdedi;
    }

    @Override
    public String toString() {
        return ozetGetir();
    }
}