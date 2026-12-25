package model;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;

/**
 * Gunluk odeme ve havale islemleri icin 3. seviye vadesiz banka hesabi sinifi.
 */
public class VadesizHesap extends BankaHesabi {
    private double gunlukTransferLimiti;
    private int aylikUcretsizHavaleHakki;
    private boolean ekHesapAcikMi;
    private double ekHesapLimiti;

    public VadesizHesap(String hesapId, String hesapAdi, double bakiye, String bankaAdi, String iban) {
        this(hesapId, hesapAdi, bakiye, 'T', true, (byte) 1, bankaAdi, iban,
                (short) 1050, 0.0f, 50000.0, 5, true, 5000.0);
    }

    public VadesizHesap(String hesapId, String hesapAdi, double bakiye, char paraBirimiKodu,
                        boolean aktifMi, byte riskSeviyesi, String bankaAdi, String iban,
                        short subeKodu, float yillikFaizOrani, double gunlukTransferLimiti,
                        int aylikUcretsizHavaleHakki, boolean ekHesapAcikMi, double ekHesapLimiti) {
        super(hesapId, hesapAdi, bakiye, paraBirimiKodu, aktifMi, riskSeviyesi,
                bankaAdi, iban, subeKodu, yillikFaizOrani);
        setGunlukTransferLimiti(gunlukTransferLimiti);
        setAylikUcretsizHavaleHakki(aylikUcretsizHavaleHakki);
        setEkHesapAcikMi(ekHesapAcikMi);
        setEkHesapLimiti(ekHesapLimiti);
    }

    @Override
    public void paraCek(double tutar) throws YetersizBakiyeException {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new GecersizIslemException("Cekilecek tutar pozitif ve gecerli olmalidir.", "ERR_TUTAR");
        }
        double kullanilabilir = kullanilabilirBakiyeHesapla();
        if (tutar > kullanilabilir) {
            throw new YetersizBakiyeException(
                    "Vadesiz hesap ve ek hesap limiti asildi.",
                    kullanilabilir,
                    tutar
            );
        }
        bakiyeGuncelle(getBakiye() - tutar);
    }

    /**
     * Havale hakki tuketmeden olusacak komisyon tutarini onizler.
     */
    public double havaleMasrafiOnizle(double tutar) {
        if (aylikUcretsizHavaleHakki > 0) {
            return 0.0;
        }
        return komisyonHesapla(tutar, 0.5);
    }

    /**
     * Havale hakki bittiyse protected komisyonHesapla metoduyla komisyon uygular.
     */
    public double havaleMasrafiHesapla(double tutar) {
        if (aylikUcretsizHavaleHakki > 0) {
            aylikUcretsizHavaleHakki--;
            return 0.0;
        }
        return komisyonHesapla(tutar, 0.5);
    }

    @Override
    public double kullanilabilirBakiyeHesapla() {
        return ekHesapAcikMi ? (getBakiye() + ekHesapLimiti) : getBakiye();
    }

    @Override
    public String hesapTuruAdi() {
        return "VADESIZ";
    }

    public double getGunlukTransferLimiti() {
        return gunlukTransferLimiti;
    }

    public void setGunlukTransferLimiti(double gunlukTransferLimiti) {
        if (gunlukTransferLimiti < 0) {
            throw new GecersizIslemException("Transfer limiti negatif olamaz.", "ERR_LIMIT");
        }
        this.gunlukTransferLimiti = gunlukTransferLimiti;
    }

    public int getAylikUcretsizHavaleHakki() {
        return aylikUcretsizHavaleHakki;
    }

    public void setAylikUcretsizHavaleHakki(int aylikUcretsizHavaleHakki) {
        if (aylikUcretsizHavaleHakki < 0) {
            throw new GecersizIslemException("Havale hakki negatif olamaz.", "ERR_HAVALE");
        }
        this.aylikUcretsizHavaleHakki = aylikUcretsizHavaleHakki;
    }

    public boolean isEkHesapAcikMi() {
        return ekHesapAcikMi;
    }

    public void setEkHesapAcikMi(boolean ekHesapAcikMi) {
        this.ekHesapAcikMi = ekHesapAcikMi;
    }

    public double getEkHesapLimiti() {
        return ekHesapLimiti;
    }

    public void setEkHesapLimiti(double ekHesapLimiti) {
        if (ekHesapLimiti < 0) {
            throw new GecersizIslemException("Ek hesap limiti negatif olamaz.", "ERR_EK_HESAP");
        }
        this.ekHesapLimiti = ekHesapLimiti;
    }

    @Override
    public String ozetGetir() {
        return super.ozetGetir() + String.format(" | Ek Hesap: %s (%.2f)",
                ekHesapAcikMi ? "Acik" : "Kapali", ekHesapLimiti);
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + gunlukTransferLimiti + ";"
                + aylikUcretsizHavaleHakki + ";" + ekHesapAcikMi + ";" + ekHesapLimiti;
    }

    @Override
    public String toString() {
        return ozetGetir();
    }
}