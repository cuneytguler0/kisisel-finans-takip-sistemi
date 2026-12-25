package model;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;
import java.util.Locale;

/**
 * Banka tabanli hesaplar icin ara kalitim sinifi (2. seviye).
 */
public class BankaHesabi extends Hesap {
    private String bankaAdi;
    private String iban;
    private short subeKodu;
    private float yillikFaizOrani;

    public BankaHesabi(String hesapId, String hesapAdi, double bakiye, String bankaAdi, String iban) {
        this(hesapId, hesapAdi, bakiye, 'T', true, (byte) 2, bankaAdi, iban, (short) 1001, 0.0f);
    }

    public BankaHesabi(String hesapId, String hesapAdi, double bakiye, char paraBirimiKodu,
                       boolean aktifMi, byte riskSeviyesi, String bankaAdi, String iban,
                       short subeKodu, float yillikFaizOrani) {
        super(hesapId, hesapAdi, bakiye, paraBirimiKodu, aktifMi, riskSeviyesi);
        setBankaAdi(bankaAdi);
        setIban(iban);
        setSubeKodu(subeKodu);
        setYillikFaizOrani(yillikFaizOrani);
    }

    @Override
    public void paraCek(double tutar) throws YetersizBakiyeException {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new GecersizIslemException("Cekilen tutar pozitif ve gecerli olmalidir.", "ERR_TUTAR");
        }
        if (tutar > kullanilabilirBakiyeHesapla()) {
            throw new YetersizBakiyeException(
                    getHesapAdi() + " hesabinda yeterli bakiye yok.",
                    kullanilabilirBakiyeHesapla(),
                    tutar
            );
        }
        bakiyeGuncelle(getBakiye() - tutar);
    }

    @Override
    public double kullanilabilirBakiyeHesapla() {
        return getBakiye();
    }

    @Override
    public String hesapTuruAdi() {
        return "BANKA";
    }

    public String getBankaAdi() {
        return bankaAdi;
    }

    public void setBankaAdi(String bankaAdi) {
        if (bankaAdi == null || bankaAdi.trim().isEmpty()) {
            throw new GecersizIslemException("Banka adi bos olamaz.", "ERR_BANKA_ADI");
        }
        this.bankaAdi = bankaAdi.trim().replace(";", ",");
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        if (iban == null || iban.trim().length() < 8 || iban.contains(";")) {
            throw new GecersizIslemException("IBAN en az 8 karakter olmali ve ';' icermemelidir.", "ERR_IBAN");
        }
        this.iban = iban.trim().replace(" ", "").toUpperCase(Locale.ROOT);
    }

    public short getSubeKodu() {
        return subeKodu;
    }

    public void setSubeKodu(short subeKodu) {
        if (subeKodu < 100 || subeKodu > 9999) {
            throw new GecersizIslemException("Sube kodu 100-9999 araliginda olmalidir.", "ERR_SUBE");
        }
        this.subeKodu = subeKodu;
    }

    public float getYillikFaizOrani() {
        return yillikFaizOrani;
    }

    public void setYillikFaizOrani(float yillikFaizOrani) {
        if (yillikFaizOrani < 0.0f || yillikFaizOrani > 100.0f) {
            throw new GecersizIslemException("Faiz orani 0-100 araliginda olmalidir.", "ERR_FAIZ");
        }
        this.yillikFaizOrani = yillikFaizOrani;
    }

    /**
     * Ust sinifin raporOlustur davranisini super ile genisletir.
     */
    @Override
    public String raporOlustur() {
        return super.raporOlustur() + " | Banka: " + bankaAdi + " | IBAN: " + iban;
    }

    @Override
    public String ozetGetir() {
        return super.ozetGetir() + " [" + bankaAdi + "]";
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + bankaAdi + ";" + iban + ";" + subeKodu + ";" + yillikFaizOrani;
    }

    @Override
    public String toString() {
        return ozetGetir();
    }
}