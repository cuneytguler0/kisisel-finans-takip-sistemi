package model;

import exception.GecersizIslemException;
import java.time.LocalDate;

/**
 * Harcama ve gider islemlerini modelleyen alt sinif (2. seviye).
 */
public class Gider extends FinansalIslem {
    private String odemeYontemi;
    private String satici;
    private boolean zorunluMu;
    private byte oncelikPuani;

    public Gider(String hesapId, double tutar, Kategori kategori, String aciklama, String satici) {
        this(sonrakiIdUret(), hesapId, tutar, LocalDate.now(), kategori, aciklama,
                "Kart/Banka", satici, true, (byte) 3);
    }

    public Gider(long islemId, String hesapId, double tutar, LocalDate tarih,
                 Kategori kategori, String aciklama, String odemeYontemi,
                 String satici, boolean zorunluMu, byte oncelikPuani) {
        super(islemId, hesapId, tutar, tarih, kategori, aciklama);
        setOdemeYontemi(odemeYontemi);
        setSatici(satici);
        setZorunluMu(zorunluMu);
        setOncelikPuani(oncelikPuani);
    }

    @Override
    public IslemTipi getIslemTipi() {
        return IslemTipi.GIDER;
    }

    @Override
    public double netEtkiHesapla() {
        return -getTutar();
    }

    @Override
    public String islemAltTuru() {
        return "GIDER";
    }

    public String getOdemeYontemi() {
        return odemeYontemi;
    }

    public void setOdemeYontemi(String odemeYontemi) {
        if (odemeYontemi == null || odemeYontemi.trim().isEmpty()) {
            throw new GecersizIslemException("Odeme yontemi bos olamaz.", "ERR_ODEME_YONTEMI");
        }
        this.odemeYontemi = odemeYontemi.trim().replace(";", ",");
    }

    public String getSatici() {
        return satici;
    }

    public void setSatici(String satici) {
        if (satici == null || satici.trim().isEmpty()) {
            throw new GecersizIslemException("Satici/kurum adi bos olamaz.", "ERR_SATICI");
        }
        this.satici = satici.trim().replace(";", ",");
    }

    public boolean isZorunluMu() {
        return zorunluMu;
    }

    public void setZorunluMu(boolean zorunluMu) {
        this.zorunluMu = zorunluMu;
    }

    public byte getOncelikPuani() {
        return oncelikPuani;
    }

    public void setOncelikPuani(byte oncelikPuani) {
        if (oncelikPuani < 1 || oncelikPuani > 5) {
            throw new GecersizIslemException("Oncelik puani 1-5 araliginda olmalidir.", "ERR_ONCELIK");
        }
        this.oncelikPuani = oncelikPuani;
    }

    @Override
    public String raporOlustur() {
        return super.raporOlustur() + String.format(
                " | Satici: %s | Yontem: %s | %s | Oncelik: %d/5",
                satici, odemeYontemi, zorunluMu ? "Zorunlu" : "Istege Bagli", oncelikPuani
        );
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + odemeYontemi + ";" + satici + ";"
                + zorunluMu + ";" + oncelikPuani;
    }

    @Override
    public String toString() {
        return super.toString() + " [Satici: " + satici + "]";
    }
}