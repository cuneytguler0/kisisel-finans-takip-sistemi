package model;

import exception.GecersizIslemException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Tum gelir ve gider islemleri icin soyut (abstract) ust sinif.
 * Hem Raporlanabilir hem de Comparable arayuzlerini implemente eder.
 */
public abstract class FinansalIslem implements Raporlanabilir, Comparable<FinansalIslem> {
    public static final double MAKS_TEK_ISLEM_TUTARI = 1_000_000.0;
    public static final String VARSAYILAN_ACIKLAMA = "Genel Finansal Islem";
    private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static long sonrakiIslemId = 1001L;

    private final long islemId;
    private String hesapId;
    private double tutar;
    private LocalDate tarih;
    private Kategori kategori;
    private String aciklama;

    /**
     * Otomatik ID ve bugunun tarihi ile islem olusturan yapici (overloading + this).
     */
    public FinansalIslem(String hesapId, double tutar, Kategori kategori, String aciklama) {
        this(sonrakiIdUret(), hesapId, tutar, LocalDate.now(), kategori, aciklama);
    }

    /**
     * Dosyadan okuma veya ozel tarihli kayitlar icin tam parametreli yapici.
     */
    public FinansalIslem(long islemId, String hesapId, double tutar,
                         LocalDate tarih, Kategori kategori, String aciklama) {
        if (islemId <= 0) {
            throw new GecersizIslemException("Islem ID sifirdan buyuk olmalidir.", "ERR_ISLEM_ID");
        }
        this.islemId = islemId;
        idSayaciniGuncelle(islemId);
        setHesapId(hesapId);
        setTutar(tutar);
        setTarih(tarih);
        setKategori(kategori);
        setAciklama(aciklama);
    }

    // --- Soyut (Abstract) Metotlar ---

    public abstract IslemTipi getIslemTipi();

    public abstract double netEtkiHesapla();

    public abstract String islemAltTuru();

    // --- Somut (Concrete) Metotlar ---

    /**
     * Yalnizca alt siniflarin vergi/kesinti hesaplamasi icin protected metot.
     */
    protected double oranTutariHesapla(float oranYuzde) {
        // Implicit tip donusumu: float -> double
        double oran = oranYuzde;
        return this.tutar * (oran / 100.0);
    }

    /**
     * Aciklamayi degistirir (method overloading #1).
     */
    public void aciklamaGuncelle(String yeniAciklama) {
        setAciklama(yeniAciklama);
    }

    /**
     * Aciklamayi degistirir veya mevcut aciklamanin sonuna ekler (method overloading #2).
     */
    public void aciklamaGuncelle(String ekMetin, boolean sonunaEkle) {
        if (ekMetin == null || ekMetin.trim().isEmpty()) {
            throw new GecersizIslemException("Ek aciklama bos olamaz.", "ERR_ACIKLAMA");
        }
        if (sonunaEkle) {
            this.aciklama = this.aciklama + " - " + ekMetin.trim();
        } else {
            setAciklama(ekMetin);
        }
    }

    public String getFormatliTarih() {
        return tarih.format(TARIH_FORMATI);
    }

    public static synchronized long sonrakiIdUret() {
        return sonrakiIslemId++;
    }

    public static synchronized void idSayaciniGuncelle(long mevcutId) {
        if (mevcutId >= sonrakiIslemId) {
            sonrakiIslemId = mevcutId + 1;
        }
    }

    // --- Getter ve Setter Metotlari ---

    public long getIslemId() {
        return islemId;
    }

    public String getHesapId() {
        return hesapId;
    }

    public void setHesapId(String hesapId) {
        if (hesapId == null || hesapId.trim().isEmpty() || hesapId.contains(";")) {
            throw new GecersizIslemException("Isleme bagli hesap ID bos olamaz ve ';' iceremez.", "ERR_HESAP_ID");
        }
        this.hesapId = hesapId.trim().toUpperCase(Locale.ROOT);
    }

    public double getTutar() {
        return tutar;
    }

    public void setTutar(double tutar) {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0 || tutar > MAKS_TEK_ISLEM_TUTARI) {
            throw new GecersizIslemException(
                    "Tutar 0 ile " + MAKS_TEK_ISLEM_TUTARI + " arasinda gecerli bir sayi olmalidir.",
                    "ERR_TUTAR_ARALIK"
            );
        }
        this.tutar = tutar;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        if (tarih == null) {
            throw new GecersizIslemException("Islem tarihi null olamaz.", "ERR_TARIH");
        }
        this.tarih = tarih;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        if (kategori == null) {
            throw new GecersizIslemException("Kategori null olamaz.", "ERR_KATEGORI");
        }
        this.kategori = kategori;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        if (aciklama == null || aciklama.trim().isEmpty()) {
            this.aciklama = VARSAYILAN_ACIKLAMA;
        } else {
            this.aciklama = aciklama.trim().replace(";", ",");
        }
    }

    // --- Comparable ve Raporlanabilir Metotlari ---

    /**
     * Dogal siralama: once tarihe gore, ayni gunde ise islem ID'sine gore artan siralar.
     */
    @Override
    public int compareTo(FinansalIslem diger) {
        int tarihKarsilastirma = this.tarih.compareTo(diger.tarih);
        if (tarihKarsilastirma != 0) {
            return tarihKarsilastirma;
        }
        return Long.compare(this.islemId, diger.islemId);
    }

    @Override
    public String raporOlustur() {
        return String.format(
                "#%d | %s | %s | Hesap: %s | Kategori: %s | Tutar: %c%.2f | Aciklama: %s",
                islemId, getFormatliTarih(), islemAltTuru(), hesapId,
                kategori.getGorunenAd(), getIslemTipi().getIsaret(), tutar, aciklama
        );
    }

    @Override
    public String ozetGetir() {
        return String.format(
                "[#%d | %s] %c%.2f TL (%s - %s)",
                islemId, getFormatliTarih(), getIslemTipi().getIsaret(),
                tutar, kategori.getGorunenAd(), aciklama
        );
    }

    @Override
    public String csvFormatinaDonustur() {
        return String.join(";",
                islemAltTuru(),
                String.valueOf(islemId),
                hesapId,
                String.valueOf(tutar),
                getFormatliTarih(),
                kategori.name(),
                aciklama
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FinansalIslem)) return false;
        FinansalIslem diger = (FinansalIslem) o;
        return this.islemId == diger.islemId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(islemId);
    }

    @Override
    public String toString() {
        return ozetGetir();
    }
}