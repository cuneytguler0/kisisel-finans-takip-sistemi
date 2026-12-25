package model;

import exception.GecersizIslemException;
import java.time.LocalDate;

/**
 * Kira, fatura, abonelik gibi duzenli sabit giderleri modelleyen 3. seviye alt sinif.
 */
public class SabitGider extends Gider {
    private byte odemeGunu;
    private int kalanTaksitSayisi;
    private boolean otomatikOdemeMi;
    private short hatirlatmaGunOncesi;

    public SabitGider(String hesapId, double tutar, Kategori kategori, String aciklama,
                      String satici, byte odemeGunu, int kalanTaksitSayisi) {
        this(sonrakiIdUret(), hesapId, tutar, LocalDate.now(), kategori, aciklama,
                "Otomatik Talimat", satici, true, (byte) 5, odemeGunu, kalanTaksitSayisi, true, (short) 3);
    }

    public SabitGider(long islemId, String hesapId, double tutar, LocalDate tarih,
                      Kategori kategori, String aciklama, String odemeYontemi, String satici,
                      boolean zorunluMu, byte oncelikPuani, byte odemeGunu,
                      int kalanTaksitSayisi, boolean otomatikOdemeMi, short hatirlatmaGunOncesi) {
        super(islemId, hesapId, tutar, tarih, kategori, aciklama, odemeYontemi,
                satici, zorunluMu, oncelikPuani);
        setOdemeGunu(odemeGunu);
        setKalanTaksitSayisi(kalanTaksitSayisi);
        setOtomatikOdemeMi(otomatikOdemeMi);
        setHatirlatmaGunOncesi(hatirlatmaGunOncesi);
    }

    @Override
    public String islemAltTuru() {
        return "SABIT_GIDER";
    }

    /**
     * Bir sonraki odeme tarihini hesaplar (tarih uzerinde gun/ay hesaplamasi).
     */
    public LocalDate sonrakiOdemeTarihi() {
        LocalDate gelecekAy = getTarih().plusMonths(1);
        int gecerliGun = Math.min(odemeGunu, gelecekAy.lengthOfMonth());
        return gelecekAy.withDayOfMonth(gecerliGun);
    }

    /**
     * Hatirlatma tarihini odeme tarihinden gun cikararak hesaplar.
     */
    public LocalDate hatirlatmaTarihi() {
        return sonrakiOdemeTarihi().minusDays(hatirlatmaGunOncesi);
    }

    /**
     * Kalan taksitleri yil ve ay olarak bolme (/) ve mod (%) operatorleriyle formatlar.
     */
    public String kalanSureOzeti() {
        int yil = kalanTaksitSayisi / 12;
        int ay = kalanTaksitSayisi % 12;
        return yil + " yil " + ay + " ay";
    }

    public byte getOdemeGunu() {
        return odemeGunu;
    }

    public void setOdemeGunu(byte odemeGunu) {
        if (odemeGunu < 1 || odemeGunu > 28) {
            throw new GecersizIslemException("Odeme gunu 1-28 arasinda olmalidir.", "ERR_ODEME_GUNU");
        }
        this.odemeGunu = odemeGunu;
    }

    public int getKalanTaksitSayisi() {
        return kalanTaksitSayisi;
    }

    public void setKalanTaksitSayisi(int kalanTaksitSayisi) {
        if (kalanTaksitSayisi < 0 || kalanTaksitSayisi > 120) {
            throw new GecersizIslemException("Kalan taksit 0-120 araliginda olmalidir.", "ERR_TAKSIT");
        }
        this.kalanTaksitSayisi = kalanTaksitSayisi;
    }

    public boolean isOtomatikOdemeMi() {
        return otomatikOdemeMi;
    }

    public void setOtomatikOdemeMi(boolean otomatikOdemeMi) {
        this.otomatikOdemeMi = otomatikOdemeMi;
    }

    public short getHatirlatmaGunOncesi() {
        return hatirlatmaGunOncesi;
    }

    public void setHatirlatmaGunOncesi(short hatirlatmaGunOncesi) {
        if (hatirlatmaGunOncesi < 0 || hatirlatmaGunOncesi > 15) {
            throw new GecersizIslemException("Hatirlatma gunu 0-15 araliginda olmalidir.", "ERR_HATIRLATMA");
        }
        this.hatirlatmaGunOncesi = hatirlatmaGunOncesi;
    }

    @Override
    public String raporOlustur() {
        return super.raporOlustur() + String.format(
                " | Odeme Gunu: %d | Kalan: %s | Otomatik: %s | Sonraki: %s",
                odemeGunu, kalanSureOzeti(),
                otomatikOdemeMi ? "Evet" : "Hayir",
                sonrakiOdemeTarihi()
        );
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + odemeGunu + ";" + kalanTaksitSayisi + ";"
                + otomatikOdemeMi + ";" + hatirlatmaGunOncesi;
    }

    @Override
    public String toString() {
        return super.toString() + " [Sabit - Her ayin " + odemeGunu + ". gunu]";
    }
}