package service;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;
import model.Filtrelenebilir;
import model.FinansalIslem;
import model.Gelir;
import model.Gider;
import model.Hesap;
import model.IslemTipi;
import model.Kategori;
import model.KrediKartiHesabi;
import model.NakitKasa;
import model.Raporlanabilir;
import model.SabitGider;
import model.VadesizHesap;
import util.DosyaYoneticisi;
import util.FormatVeTarihYardimcisi;
import util.GirdiYardimcisi;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Tum hesap, islem, butce matrisi ve dosya akislarini yoneten Singleton sinif.
 * Hem Filtrelenebilir hem de Raporlanabilir arayuzlerini implemente eder.
 */
public class FinansYoneticisi implements Filtrelenebilir, Raporlanabilir {
    public static final String[] AY_ADLARI = {
            "Ocak", "Subat", "Mart", "Nisan", "Mayis", "Haziran",
            "Temmuz", "Agustos", "Eylul", "Ekim", "Kasim", "Aralik"
    };

    private static FinansYoneticisi instance;

    private final Map<String, Hesap> hesapHaritasi;
    private final Set<Hesap> benzersizHesapKumesi;
    private final FinansDeposu<FinansalIslem> islemDeposu;
    private final Map<String, List<Gider>> kategoriGiderHaritasi;
    private final double[][] yillikHarcamaMatrisi;
    private final DosyaYoneticisi dosyaYoneticisi;

    private String sonYedekZamani;
    private int aktifMatrisYili;

    /**
     * Singleton deseni geregi disaridan nesne olusturulmasini engelleyen private yapici.
     */
    private FinansYoneticisi() {
        this.hesapHaritasi = new HashMap<>();
        this.benzersizHesapKumesi = new HashSet<>();
        this.islemDeposu = new FinansDeposu<>();
        this.kategoriGiderHaritasi = new HashMap<>();
        this.yillikHarcamaMatrisi = new double[PaketIciYardimci.AY_SAYISI][PaketIciYardimci.HAFTA_SAYISI];
        this.dosyaYoneticisi = new DosyaYoneticisi();
        this.sonYedekZamani = "Henuz yedeklenmedi";
        this.aktifMatrisYili = LocalDate.now().getYear();
    }

    /**
     * Singleton ornegini thread-safe sekilde dondurur.
     */
    public static synchronized FinansYoneticisi getInstance() {
        if (instance == null) {
            instance = new FinansYoneticisi();
        }
        return instance;
    }

    // --- Baslangic Yukleme ve Dosya I/O ---

    public synchronized void sistemiBaslat() {
        try {
            List<Hesap> okunanHesaplar = dosyaYoneticisi.hesaplariOku();
            List<FinansalIslem> okunanIslemler = dosyaYoneticisi.islemleriOku(DosyaYoneticisi.ISLEMLER_DOSYASI);

            if (okunanHesaplar.isEmpty()) {
                hesapHaritasi.clear();
                benzersizHesapKumesi.clear();
                islemDeposu.temizle();
                Hesap.sayaciSifirla();
                ornekVerileriOlustur();
                verileriKaydet();
                GirdiYardimcisi.bilgiYaz("Ilk acilis icin ornek hesap ve islem verileri olusturuldu.");
            } else {
                hesapHaritasi.clear();
                benzersizHesapKumesi.clear();
                islemDeposu.temizle();

                for (Hesap h : okunanHesaplar) {
                    hesapHaritasi.put(h.getHesapId(), h);
                    benzersizHesapKumesi.add(h);
                }
                Hesap.sayaciAyarla(hesapHaritasi.size());
                for (FinansalIslem islem : okunanIslemler) {
                    islemDeposu.ekle(islem);
                }
                analizYapilariniYenile();
                GirdiYardimcisi.basariYaz(
                        okunanHesaplar.size() + " hesap ve " + okunanIslemler.size() + " islem dosyadan yuklendi."
                );
            }
        } catch (IOException e) {
            GirdiYardimcisi.hataYaz("Veriler okunurken dosya hatasi olustu: " + e.getMessage());
            if (hesapHaritasi.isEmpty()) {
                Hesap.sayaciSifirla();
                ornekVerileriOlustur();
            }
        }
    }

    public synchronized void verileriKaydet() throws IOException {
        dosyaYoneticisi.hesaplariKaydet(tumHesaplariGetir());
        dosyaYoneticisi.islemleriKaydet(islemDeposu.tumunuGetir(), DosyaYoneticisi.ISLEMLER_DOSYASI);
    }

    /**
     * Arka plan yedekleme thread'i tarafindan synchronized olarak cagrilir.
     */
    public synchronized void arkaPlanYedekAl() throws IOException {
        dosyaYoneticisi.hesaplariKaydet(tumHesaplariGetir(), DosyaYoneticisi.YEDEK_HESAPLAR_DOSYASI);
        dosyaYoneticisi.islemleriKaydet(islemDeposu.tumunuGetir(), DosyaYoneticisi.YEDEK_ISLEMLER_DOSYASI);
        this.sonYedekZamani = FormatVeTarihYardimcisi.simdikiZamanDamgasi();
    }

    public synchronized String raporDisaAktar(String dosyaAdi) throws IOException {
        return dosyaYoneticisi.ozetRaporuDosyayaYaz(dosyaAdi, raporOlustur());
    }

    public synchronized String getSonYedekZamani() {
        return sonYedekZamani;
    }

    private void ornekVerileriOlustur() {
        Hesap vadesiz = new VadesizHesap("HSP-01", "Maas Vadesiz", 28500.0, "Ziraat Bankasi", "TR3300010012345678905001");
        Hesap krediKarti = new KrediKartiHesabi("HSP-02", "Bonus Kredi Karti", -4250.0, "Garanti BBVA", "TR7100062000112233445566", 35000.0);
        Hesap nakit = new NakitKasa("HSP-03", "Gunluk Cuzdan", 4800.0, "Ev / Cuzdan");

        hesapHaritasi.put(vadesiz.getHesapId(), vadesiz);
        hesapHaritasi.put(krediKarti.getHesapId(), krediKarti);
        hesapHaritasi.put(nakit.getHesapId(), nakit);

        benzersizHesapKumesi.add(vadesiz);
        benzersizHesapKumesi.add(krediKarti);
        benzersizHesapKumesi.add(nakit);

        LocalDate bugun = LocalDate.now();
        int yil = (bugun.getMonthValue() == 12) ? bugun.getYear() : bugun.getYear() - 1;

        double[] maaslar = {
                32000.0, 32000.0, 32000.0, 32500.0, 32500.0, 34000.0,
                35000.0, 35000.0, 35000.0, 35000.0, 35000.0, 36000.0
        };
        double[] gidaTutarlari = {
                4200.0, 3600.0, 3900.0, 4100.0, 4800.0, 5200.0,
                4400.0, 3950.0, 4300.0, 4950.0, 5400.0, 6200.0
        };
        double[] ulasimTutarlari = {
                1800.0, 1350.0, 1500.0, 1200.0, 2100.0, 1600.0,
                4600.0, 1400.0, 1750.0, 1650.0, 1550.0, 1450.0
        };
        Kategori[] ekKategoriler = {
                Kategori.FATURA, Kategori.EGITIM, Kategori.DIGER, Kategori.EGITIM,
                Kategori.FATURA, Kategori.DIGER, Kategori.DIGER, Kategori.FATURA,
                Kategori.EGITIM, Kategori.DIGER, Kategori.EGITIM, Kategori.EGITIM
        };
        double[] ekTutarlar = {
                3100.0, 2400.0, 2700.0, 1950.0, 1650.0, 3400.0,
                1900.0, 1450.0, 4600.0, 2200.0, 2900.0, 3200.0
        };
        String[] ekAciklamalar = {
                "Dogalgaz ve Elektrik Faturasi", "Bahar Donemi Ders Kitaplari",
                "Bilgisayar Ekipman ve Bakim", "Online Java ve Yazilim Kursu",
                "Internet ve Elektrik Faturasi", "Giyim ve Kisisel Harcamalar",
                "Sosyal Etkinlik ve Hobi", "Su Elektrik ve Fiber Internet",
                "Guz Donemi Kitap ve Materyal", "Kislik Giyim ve Aksesuar",
                "Sertifika ve Teknik Kitap", "Teknik Kitaplar ve Kurs"
        };
        String[] ekSaticilar = {
                "Baskentgaz", "Kitapyurdu", "Teknosa", "Udemy",
                "Turk Telekom", "LCW / AVM", "Etkinlik Merkezi", "Enerjisa",
                "Kitapyurdu", "Boyner", "D&R", "Kitapyurdu"
        };

        for (int ay = 1; ay <= 12; ay++) {
            int i = ay - 1;

            islemDeposu.ekle(new Gelir(FinansalIslem.sonrakiIdUret(), "HSP-01", maaslar[i],
                    LocalDate.of(yil, ay, 2), Kategori.DIGER, "Aylik Maas Odemesi",
                    "Teknoloji A.S.", true, 5.0f, (short) 30));

            islemDeposu.ekle(new SabitGider(FinansalIslem.sonrakiIdUret(), "HSP-01", 12500.0,
                    LocalDate.of(yil, ay, 5), Kategori.FATURA, "Ev Kirasi ve Aidat",
                    "Otomatik Talimat", "Ev Sahibi", true, (byte) 5, (byte) 5, 13 - ay, true, (short) 3));

            islemDeposu.ekle(new Gider(FinansalIslem.sonrakiIdUret(), "HSP-02", gidaTutarlari[i],
                    LocalDate.of(yil, ay, 11), Kategori.GIDA, "Aylik Market ve Mutfak",
                    "Kredi Karti", (ay % 2 == 0) ? "CarrefourSA" : "Migros", true, (byte) 4));

            islemDeposu.ekle(new Gider(FinansalIslem.sonrakiIdUret(), "HSP-03", ulasimTutarlari[i],
                    LocalDate.of(yil, ay, 18), Kategori.ULASIM, "Toplu Tasima ve Akaryakit",
                    "Nakit", "EGO / Istasyon", true, (byte) 4));

            boolean faturaMi = (ekKategoriler[i] == Kategori.FATURA);
            boolean zorunluMu = (ekKategoriler[i] != Kategori.DIGER);
            islemDeposu.ekle(new Gider(FinansalIslem.sonrakiIdUret(),
                    faturaMi ? "HSP-01" : "HSP-02", ekTutarlar[i],
                    LocalDate.of(yil, ay, 22), ekKategoriler[i], ekAciklamalar[i],
                    faturaMi ? "Banka Karti" : "Kredi Karti", ekSaticilar[i],
                    zorunluMu, (byte) (zorunluMu ? 5 : 3)));
        }

        analizYapilariniYenile();
    }

    // --- Hesap Yonetimi ---

    public synchronized void hesapEkle(Hesap hesap) {
        if (hesap == null) {
            throw new GecersizIslemException("Eklenecek hesap null olamaz.", "ERR_HESAP_NULL");
        }
        if (hesapHaritasi.containsKey(hesap.getHesapId())) {
            Hesap.sayaciAyarla(hesapHaritasi.size());
            throw new GecersizIslemException("Bu ID ile kayitli bir hesap zaten var: " + hesap.getHesapId(), "ERR_HESAP_VAR");
        }
        hesapHaritasi.put(hesap.getHesapId(), hesap);
        benzersizHesapKumesi.add(hesap);
        Hesap.sayaciAyarla(hesapHaritasi.size());
    }

    public synchronized boolean hesapGuncelle(Hesap guncelHesap) {
        if (guncelHesap == null || !hesapHaritasi.containsKey(guncelHesap.getHesapId())) {
            return false;
        }
        hesapHaritasi.replace(guncelHesap.getHesapId(), guncelHesap);
        benzersizHesapKumesi.remove(guncelHesap);
        benzersizHesapKumesi.add(guncelHesap);
        Hesap.sayaciAyarla(hesapHaritasi.size());
        return true;
    }

    public synchronized Hesap hesapBul(String hesapId) {
        if (hesapId == null) {
            return null;
        }
        return hesapHaritasi.get(hesapId.trim().toUpperCase(Locale.ROOT));
    }

    public synchronized List<Hesap> tumHesaplariGetir() {
        List<Hesap> sirali = new ArrayList<>(benzersizHesapKumesi);
        sirali.sort(Comparator.comparing(Hesap::getHesapId));
        return sirali;
    }

    /**
     * Iki hesap arasinda bakiye transferi yapar; bakiye yetersizse checked exception firlatir.
     */
    public synchronized void hesaplarArasiTransfer(String kaynakId, String hedefId, double tutar)
            throws YetersizBakiyeException {
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new GecersizIslemException("Transfer tutari pozitif ve gecerli olmalidir.", "ERR_TUTAR");
        }
        if (FormatVeTarihYardimcisi.metinlerEsitMi(kaynakId, hedefId)) {
            throw new GecersizIslemException("Kaynak ve hedef hesap ayni olamaz.", "ERR_TRANSFER_AYNI");
        }
        Hesap kaynak = hesapBul(kaynakId);
        Hesap hedef = hesapBul(hedefId);
        if (kaynak == null || hedef == null) {
            throw new GecersizIslemException("Kaynak veya hedef hesap bulunamadi.", "ERR_HESAP_YOK");
        }
        if (!kaynak.isAktifMi() || !hedef.isAktifMi()) {
            throw new GecersizIslemException("Pasif hesaplar arasinda transfer yapilamaz.", "ERR_PASIF_HESAP");
        }
        if (kaynak.getParaBirimiKodu() != hedef.getParaBirimiKodu()) {
            throw new GecersizIslemException("Farkli para birimine sahip hesaplar arasi transfer desteklenmiyor.", "ERR_PARA_BIRIMI");
        }

        double masraf = 0.0;
        VadesizHesap vadesizKaynak = null;
        // instanceof ile guvenli tur donusumu (downcasting)
        if (kaynak instanceof VadesizHesap) {
            vadesizKaynak = (VadesizHesap) kaynak;
            if (tutar > vadesizKaynak.getGunlukTransferLimiti()) {
                throw new GecersizIslemException(
                        String.format("Gunluk transfer limiti (%.2f TL) asildi.", vadesizKaynak.getGunlukTransferLimiti()),
                        "ERR_TRANSFER_LIMIT"
                );
            }
            masraf = vadesizKaynak.havaleMasrafiOnizle(tutar);
        }

        kaynak.paraCek(tutar + masraf);
        if (vadesizKaynak != null) {
            vadesizKaynak.havaleMasrafiHesapla(tutar);
        }
        hedef.paraYatir(tutar, "Hesaplar arasi transfer: " + kaynak.getHesapId());
    }

    // --- Islem Yonetimi ---

    /**
     * Yeni bir gelir veya gider ekler, ilgili hesap bakiyesini ve analiz yapilarini gunceller.
     */
    public synchronized List<String> islemEkle(FinansalIslem islem) throws YetersizBakiyeException {
        if (islem == null) {
            throw new GecersizIslemException("Islem nesnesi null olamaz.", "ERR_ISLEM_NULL");
        }
        if (islemDeposu.idIleBul(islem.getIslemId()) != null) {
            throw new GecersizIslemException("Bu ID ile kayitli bir islem zaten var: #" + islem.getIslemId(), "ERR_ISLEM_VAR");
        }
        Hesap hesap = hesapBul(islem.getHesapId());
        if (hesap == null) {
            throw new GecersizIslemException("Belirtilen hesap bulunamadi: " + islem.getHesapId(), "ERR_HESAP_YOK");
        }
        if (!hesap.isAktifMi()) {
            throw new GecersizIslemException("Pasif hesaba islem yapilamaz: " + hesap.getHesapAdi(), "ERR_PASIF_HESAP");
        }

        if (islem.getIslemTipi() == IslemTipi.GIDER) {
            hesap.paraCek(islem.getTutar());
        } else {
            hesap.paraYatir(islem.netEtkiHesapla());
        }

        islemDeposu.ekle(islem);
        analizYapilariniYenile();
        return butceAsimUyarilariniKontrolEt();
    }

    /**
     * ID ile islem siler ve hesap bakiyesindeki etkisini geri alir.
     */
    public synchronized boolean islemSil(long islemId) {
        FinansalIslem hedef = islemDeposu.idIleBul(islemId);
        if (hedef == null) {
            return false;
        }
        Hesap hesap = hesapBul(hedef.getHesapId());
        if (hesap != null) {
            if (hedef.getIslemTipi() == IslemTipi.GIDER) {
                hesap.setBakiye(hesap.getBakiye() + hedef.getTutar());
                if (hesap instanceof KrediKartiHesabi) {
                    KrediKartiHesabi kk = (KrediKartiHesabi) hesap;
                    int geriAlinacakPuan = (int) (hedef.getTutar() / 100.0);
                    kk.setBirikenPuan(Math.max(0, kk.getBirikenPuan() - geriAlinacakPuan));
                }
            } else {
                double yeniBakiye = hesap.getBakiye() - hedef.netEtkiHesapla();
                if (hesap instanceof NakitKasa && yeniBakiye < 0) {
                    throw new GecersizIslemException(
                            "Bu gelir silinirse nakit kasa bakiyesi negatife dusecegi icin silinemedi.",
                            "ERR_NEGATIF_NAKIT"
                    );
                }
                hesap.setBakiye(yeniBakiye);
            }
            if (hesap instanceof NakitKasa) {
                NakitKasa nk = (NakitKasa) hesap;
                nk.setIslemAdedi(Math.max(0, nk.getIslemAdedi() - 1));
            }
        }
        boolean silindi = islemDeposu.sil(hedef);
        if (silindi) {
            analizYapilariniYenile();
        }
        return silindi;
    }

    /**
     * Mevcut bir islemin aciklamasini depo uzerinde gunceller (List.set ornegi).
     */
    public synchronized boolean islemAciklamaGuncelle(long islemId, String yeniAciklama) {
        FinansalIslem hedef = islemDeposu.idIleBul(islemId);
        if (hedef == null) {
            return false;
        }
        int indeks = islemDeposu.indeksBul(hedef);
        hedef.aciklamaGuncelle(yeniAciklama);
        return islemDeposu.guncelle(indeks, hedef);
    }

    /**
     * Method overloading #1: ID ile tek islem arar.
     */
    public synchronized FinansalIslem islemAra(long islemId) {
        return islemDeposu.idIleBul(islemId);
    }

    /**
     * Method overloading #2: Aciklama veya kategori icinde anahtar kelimeyle arar.
     */
    public synchronized List<FinansalIslem> islemAra(String anahtarKelime) {
        List<FinansalIslem> sonuclar = new ArrayList<>();
        if (anahtarKelime == null || anahtarKelime.trim().isEmpty()) {
            return sonuclar;
        }
        String aranan = anahtarKelime.trim().toLowerCase(Locale.ROOT);
        for (FinansalIslem islem : islemDeposu.tumunuGetir()) {
            if (islem.getAciklama().toLowerCase(Locale.ROOT).contains(aranan)
                    || islem.getKategori().getGorunenAd().toLowerCase(Locale.ROOT).contains(aranan)) {
                sonuclar.add(islem);
            }
        }
        return sonuclar;
    }

    public synchronized List<FinansalIslem> tumIslemleriGetir() {
        return islemDeposu.tumunuGetir();
    }

    /**
     * Kullanicinin menuden sectigi olcute gore islemleri siralar.
     * 1: Dogal siralama (Comparable / TreeSet), 2: Tarih Azalan,
     * 3: Tutar Artan, 4: Tutar Azalan, 5: Kategori
     */
    public synchronized List<FinansalIslem> siraliIslemleriGetir(int siralamaSecimi) {
        List<FinansalIslem> liste = islemDeposu.tumunuGetir();
        switch (siralamaSecimi) {
            case 1:
                // Comparable<FinansalIslem> dogal siralamasi TreeSet ile uygulanir
                Set<FinansalIslem> dogalSirali = new TreeSet<>(liste);
                return new ArrayList<>(dogalSirali);
            case 2:
                Collections.sort(liste, IslemKarsilastirici.tariheGoreAzalan());
                return liste;
            case 3:
                liste.sort(new IslemKarsilastirici.TutarArtanKarsilastirici());
                return liste;
            case 4:
                liste.sort(new IslemKarsilastirici.TutarAzalanKarsilastirici());
                return liste;
            case 5:
                liste.sort(IslemKarsilastirici.kategoriyeGoreArtan());
                return liste;
            default:
                Collections.sort(liste);
                return liste;
        }
    }

    // --- Filtrelenebilir Arayuzu (Bonus: Lambda & Stream API) ---

    @Override
    public synchronized List<FinansalIslem> kategoriyeGoreFiltrele(String kategori) {
        return islemDeposu.tumunuGetir().stream()
                .filter(i -> FormatVeTarihYardimcisi.metinlerEsitMi(i.getKategori().getGorunenAd(), kategori)
                        || FormatVeTarihYardimcisi.metinlerEsitMi(i.getKategori().name(), kategori))
                .collect(Collectors.toList());
    }

    @Override
    public synchronized List<FinansalIslem> tariheGoreFiltrele(LocalDate baslangic, LocalDate bitis) {
        return islemDeposu.tumunuGetir().stream()
                .filter(i -> FormatVeTarihYardimcisi.tarihAraligindaMi(i.getTarih(), baslangic, bitis))
                .collect(Collectors.toList());
    }

    @Override
    public synchronized List<FinansalIslem> limiteGoreFiltrele(double minTutar, double maxTutar) {
        return islemDeposu.tumunuGetir().stream()
                .filter(i -> i.getTutar() >= minTutar && i.getTutar() <= maxTutar)
                .collect(Collectors.toList());
    }

    // --- Analiz, Ic Ice Koleksiyon, 2D Matris ve Butce Denetimi ---

    /**
     * Ic ice kategori-gider haritasini ve 2D aylik/haftalik harcama matrisini gunceller.
     */
    private void analizYapilariniYenile() {
        kategoriGiderHaritasi.clear();
        PaketIciYardimci.matrisiSifirla(yillikHarcamaMatrisi);

        List<FinansalIslem> islemler = islemDeposu.tumunuGetir();
        int guncelYil = LocalDate.now().getYear();
        boolean guncelYildaGiderVar = false;
        int enSonGiderYili = -1;
        for (FinansalIslem islem : islemler) {
            if (islem instanceof Gider) {
                int yil = islem.getTarih().getYear();
                if (yil == guncelYil) {
                    guncelYildaGiderVar = true;
                }
                if (yil > enSonGiderYili) {
                    enSonGiderYili = yil;
                }
            }
        }
        this.aktifMatrisYili = guncelYildaGiderVar ? guncelYil : (enSonGiderYili > 0 ? enSonGiderYili : guncelYil);

        int i = 0;
        // while dongusu ornegi
        while (i < islemler.size()) {
            FinansalIslem islem = islemler.get(i);
            i++;
            if (!(islem instanceof Gider)) {
                continue; // Gelirleri gider matrisine dahil etme (continue ornegi)
            }
            Gider gider = (Gider) islem;
            String katAdi = gider.getKategori().getGorunenAd();
            kategoriGiderHaritasi.computeIfAbsent(katAdi, k -> new ArrayList<>()).add(gider);

            if (gider.getTarih().getYear() == this.aktifMatrisYili) {
                int ayIndeks = gider.getTarih().getMonthValue() - 1;
                int haftaIndeks = PaketIciYardimci.haftaIndeksiBul(gider.getTarih());
                yillikHarcamaMatrisi[ayIndeks][haftaIndeks] += gider.getTutar();
            }
        }
    }

    public synchronized int getAktifMatrisYili() {
        return aktifMatrisYili;
    }

    public synchronized Map<String, List<Gider>> getKategoriGiderHaritasi() {
        Map<String, List<Gider>> kopya = new HashMap<>();
        for (Map.Entry<String, List<Gider>> giris : kategoriGiderHaritasi.entrySet()) {
            kopya.put(giris.getKey(), new ArrayList<>(giris.getValue()));
        }
        return kopya;
    }

    /**
     * Her kategori icin toplam harcama tutarini dondurur (JavaFX PieChart ve konsol analizi icin).
     */
    public synchronized Map<String, Double> kategoriToplamlariniHesapla() {
        Map<String, Double> toplamlar = new HashMap<>();
        for (Map.Entry<String, List<Gider>> giris : kategoriGiderHaritasi.entrySet()) {
            List<Double> tutarlar = giris.getValue().stream()
                    .map(FinansalIslem::getTutar)
                    .collect(Collectors.toList());
            // Wildcard (? extends Number) kullanan generic sinif metodu
            toplamlar.put(giris.getKey(), FinansDeposu.sayilariTopla(tutarlar));
        }
        return toplamlar;
    }

    /**
     * 2D matristen 12 ayin toplam harcamalarini hesaplar (JavaFX BarChart icin).
     */
    public synchronized double[] aylikToplamHarcamalariGetir() {
        double[] aylikToplam = new double[PaketIciYardimci.AY_SAYISI];
        for (int ay = 0; ay < yillikHarcamaMatrisi.length; ay++) {
            double toplam = 0.0;
            for (int hafta = 0; hafta < yillikHarcamaMatrisi[ay].length; hafta++) {
                toplam += yillikHarcamaMatrisi[ay][hafta];
            }
            aylikToplam[ay] = toplam;
        }
        return aylikToplam;
    }

    public synchronized double[][] getYillikHarcamaMatrisiKopyasi() {
        double[][] kopya = new double[PaketIciYardimci.AY_SAYISI][PaketIciYardimci.HAFTA_SAYISI];
        for (int ay = 0; ay < yillikHarcamaMatrisi.length; ay++) {
            System.arraycopy(yillikHarcamaMatrisi[ay], 0, kopya[ay], 0, PaketIciYardimci.HAFTA_SAYISI);
        }
        return kopya;
    }

    /**
     * Kategori limitlerini ay bazinda (YearMonth) asan harcamalari denetler; uyari metinlerini dondurur.
     */
    public synchronized List<String> butceAsimUyarilariniKontrolEt() {
        List<String> uyarilar = new ArrayList<>();
        for (Kategori kat : Kategori.values()) {
            double limit = kat.getVarsayilanAylikLimit();
            if (limit <= 0) {
                continue;
            }
            List<Gider> giderler = kategoriGiderHaritasi.getOrDefault(kat.getGorunenAd(), Collections.emptyList());
            Map<YearMonth, Double> aylikHarcamalar = new TreeMap<>();
            for (Gider gider : giderler) {
                YearMonth donem = YearMonth.from(gider.getTarih());
                aylikHarcamalar.put(donem, aylikHarcamalar.getOrDefault(donem, 0.0) + gider.getTutar());
            }
            for (Map.Entry<YearMonth, Double> giris : aylikHarcamalar.entrySet()) {
                double harcanan = giris.getValue();
                if (harcanan > limit) {
                    double oran = PaketIciYardimci.butceKullanimYuzdesi(kat, harcanan);
                    uyarilar.add(String.format(
                            "%s kategorisi %s donemi aylik limitini asti! (Harcanan: %.2f TL / Limit: %.2f TL - %%%.1f)",
                            kat.getGorunenAd(), giris.getKey(), harcanan, limit, oran
                    ));
                }
            }
        }
        return uyarilar;
    }

    /**
     * Toplam gelir, gider ve net varlik ozetini hesaplar (Stream API).
     */
    public synchronized double toplamGelirHesapla() {
        return islemDeposu.tumunuGetir().stream()
                .filter(i -> i.getIslemTipi() == IslemTipi.GELIR)
                .mapToDouble(FinansalIslem::netEtkiHesapla)
                .sum();
    }

    public synchronized double toplamGiderHesapla() {
        return islemDeposu.tumunuGetir().stream()
                .filter(i -> i.getIslemTipi() == IslemTipi.GIDER)
                .mapToDouble(FinansalIslem::getTutar)
                .sum();
    }

    public synchronized double toplamNetVarlikHesapla() {
        return hesapHaritasi.values().stream()
                .mapToDouble(Hesap::getBakiye)
                .sum();
    }

    /**
     * Polimorfik koleksiyon uzerinde instanceof ile alt siniflara ozel detay raporu uretir.
     */
    public synchronized List<String> ozelVarlikAnaliziGetir() {
        List<String> detaylar = new ArrayList<>();
        for (Hesap h : hesapHaritasi.values()) {
            if (h instanceof KrediKartiHesabi) {
                KrediKartiHesabi kk = (KrediKartiHesabi) h;
                detaylar.add(String.format(
                        "%s -> Asgari Odeme: %.2f TL | Hesap Kesim: Her ayin %d. gunu | Puan: %d",
                        kk.getHesapAdi(), kk.asgariOdemeTutariHesapla(), kk.getHesapKesimGunu(), kk.getBirikenPuan()
                ));
            } else if (h instanceof VadesizHesap) {
                VadesizHesap vh = (VadesizHesap) h;
                detaylar.add(String.format(
                        "%s -> Maskeli IBAN: %s | Kalan Ucretsiz Havale: %d",
                        vh.getHesapAdi(), FormatVeTarihYardimcisi.ibanMaskele(vh.getIban()),
                        vh.getAylikUcretsizHavaleHakki()
                ));
            } else if (h instanceof NakitKasa) {
                NakitKasa nk = (NakitKasa) h;
                detaylar.add(String.format(
                        "%s -> Konum: %s | Guvenlik Limiti: %.2f TL",
                        nk.getHesapAdi(), nk.getKonum(), nk.getGuvenlikLimiti()
                ));
            }
        }

        for (FinansalIslem islem : islemDeposu.tumunuGetir()) {
            if (islem instanceof SabitGider) {
                SabitGider sg = (SabitGider) islem;
                detaylar.add(String.format(
                        "Sabit Gider [%s] -> Sonraki Odeme: %s | Hatirlatma: %s | Kalan: %s",
                        sg.getAciklama(),
                        FormatVeTarihYardimcisi.tarihFormatla(sg.sonrakiOdemeTarihi()),
                        FormatVeTarihYardimcisi.tarihFormatla(sg.hatirlatmaTarihi()),
                        sg.kalanSureOzeti()
                ));
            }
        }
        return detaylar;
    }

    // --- Raporlanabilir Metotlari ---

    @Override
    public synchronized String raporOlustur() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================\n");
        sb.append("   KISISEL FINANS, VARLIK VE BUTCE YONETIM RAPORU\n");
        sb.append("   Olusturma Zamani: ").append(FormatVeTarihYardimcisi.simdikiZamanDamgasi()).append("\n");
        sb.append("========================================================\n\n");

        sb.append(ozetGetir()).append("\n\n");

        sb.append("--- HESAPLAR (").append(FinansDeposu.listeElemanSayisi(tumHesaplariGetir())).append(") ---\n");
        for (String satir : FinansDeposu.raporMetinleriUret(tumHesaplariGetir())) {
            sb.append(" * ").append(satir).append("\n");
        }

        sb.append("\n--- SON ISLEMLER ---\n");
        List<FinansalIslem> sonIslemler = FinansDeposu.sonKayitlariGetir(siraliIslemleriGetir(1), 15);
        for (String satir : FinansDeposu.raporMetinleriUret(sonIslemler)) {
            sb.append(" * ").append(satir).append("\n");
        }

        sb.append("\n--- KATEGORI BAZLI HARCAMALAR ---\n");
        for (Map.Entry<String, Double> entry : kategoriToplamlariniHesapla().entrySet()) {
            sb.append(String.format(" * %-10s : %.2f TL\n", entry.getKey(), entry.getValue()));
        }

        List<String> uyarilar = butceAsimUyarilariniKontrolEt();
        sb.append("\n--- BUTCE UYARILARI ---\n");
        if (uyarilar.isEmpty()) {
            sb.append(" * Tum kategoriler aylik butce limiti dahilindedir.\n");
        } else {
            for (String u : uyarilar) {
                sb.append(" ! ").append(u).append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public synchronized String ozetGetir() {
        return String.format(
                "Toplam Net Varlik: %.2f TL | Toplam Gelir: %.2f TL | Toplam Gider: %.2f TL | Son Yedek: %s",
                toplamNetVarlikHesapla(), toplamGelirHesapla(), toplamGiderHesapla(), sonYedekZamani
        );
    }

    @Override
    public synchronized String csvFormatinaDonustur() {
        return String.format(
                Locale.ROOT,
                "OZET;%.2f;%.2f;%.2f;%d;%d",
                toplamNetVarlikHesapla(), toplamGelirHesapla(), toplamGiderHesapla(),
                hesapHaritasi.size(), islemDeposu.boyut()
        );
    }
}