package model;

import exception.GecersizIslemException;
import java.time.LocalDate;

/**
 * Gelir islemlerini (maas, burs, ek gelir vb.) modelleyen alt sinif.
 */
public class Gelir extends FinansalIslem {
    private String kaynak;
    private boolean duzenliMi;
    private float vergiKesintiOrani;
    private short tekrarPeriyoduGun;

    public Gelir(String hesapId, double tutar, Kategori kategori, String aciklama, String kaynak) {
        this(sonrakiIdUret(), hesapId, tutar, LocalDate.now(), kategori, aciklama,
                kaynak, false, 0.0f, (short) 0);
    }

    public Gelir(long islemId, String hesapId, double tutar, LocalDate tarih,
                 Kategori kategori, String aciklama, String kaynak,
                 boolean duzenliMi, float vergiKesintiOrani, short tekrarPeriyoduGun) {
        super(islemId, hesapId, tutar, tarih, kategori, aciklama);
        setKaynak(kaynak);
        setDuzenliMi(duzenliMi);
        setVergiKesintiOrani(vergiKesintiOrani);
        setTekrarPeriyoduGun(tekrarPeriyoduGun);
    }

    @Override
    public IslemTipi getIslemTipi() {
        return IslemTipi.GELIR;
    }

    /**
     * Vergi kesintisi dusuldukten sonra hesaba net girecek tutari dondurur.
     */
    @Override
    public double netEtkiHesapla() {
        double kesinti = oranTutariHesapla(vergiKesintiOrani);
        return getTutar() - kesinti;
    }

    @Override
    public String islemAltTuru() {
        return "GELIR";
    }

    public String getKaynak() {
        return kaynak;
    }

    public void setKaynak(String kaynak) {
        if (kaynak == null || kaynak.trim().isEmpty()) {
            throw new GecersizIslemException("Gelir kaynagi bos olamaz.", "ERR_KAYNAK");
        }
        this.kaynak = kaynak.trim().replace(";", ",");
    }

    public boolean isDuzenliMi() {
        return duzenliMi;
    }

    public void setDuzenliMi(boolean duzenliMi) {
        this.duzenliMi = duzenliMi;
    }

    public float getVergiKesintiOrani() {
        return vergiKesintiOrani;
    }

    public void setVergiKesintiOrani(float vergiKesintiOrani) {
        if (vergiKesintiOrani < 0.0f || vergiKesintiOrani > 50.0f) {
            throw new GecersizIslemException("Vergi kesinti orani 0-50 araliginda olmalidir.", "ERR_VERGI");
        }
        this.vergiKesintiOrani = vergiKesintiOrani;
    }

    public short getTekrarPeriyoduGun() {
        return tekrarPeriyoduGun;
    }

    public void setTekrarPeriyoduGun(short tekrarPeriyoduGun) {
        if (tekrarPeriyoduGun < 0 || tekrarPeriyoduGun > 365) {
            throw new GecersizIslemException("Tekrar periyodu 0-365 gun araliginda olmalidir.", "ERR_PERIYOT");
        }
        this.tekrarPeriyoduGun = tekrarPeriyoduGun;
    }

    @Override
    public String raporOlustur() {
        return super.raporOlustur() + String.format(
                " | Kaynak: %s | Vergi: %%%.1f | Net: +%.2f TL",
                kaynak, vergiKesintiOrani, netEtkiHesapla()
        );
    }

    @Override
    public String csvFormatinaDonustur() {
        return super.csvFormatinaDonustur() + ";" + kaynak + ";" + duzenliMi + ";"
                + vergiKesintiOrani + ";" + tekrarPeriyoduGun;
    }

    @Override
    public String toString() {
        return super.toString() + " [Kaynak: " + kaynak + "]";
    }
}