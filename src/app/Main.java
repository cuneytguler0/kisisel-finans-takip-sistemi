package app;

import exception.GecersizIslemException;
import exception.YetersizBakiyeException;
import model.Filtrelenebilir;
import model.FinansalIslem;
import model.Gelir;
import model.Gider;
import model.Hesap;
import model.Kategori;
import model.KrediKartiHesabi;
import model.NakitKasa;
import model.Raporlanabilir;
import model.SabitGider;
import model.VadesizHesap;
import service.FinansYoneticisi;
import thread.ButceDenetleyiciTask;
import thread.OtomatikYedeklemeThread;
import util.FormatVeTarihYardimcisi;
import util.GirdiYardimcisi;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Kisisel Finans, Varlik ve Butce Yonetim Sistemi ana sinifi.
 * 8 temel islev ve  guvenli cikis iceren konsol menusu ile tum modulleri koordine eder.
 */
public class Main {
    private static final List<String> SERVIS_LOGLARI = new ArrayList<>();

    private static OtomatikYedeklemeThread yedeklemeThread;
    private static ButceDenetleyiciTask denetimGorevi;
    private static Thread denetimThread;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GirdiYardimcisi girdi = new GirdiYardimcisi(scanner);
        FinansYoneticisi yonetici = FinansYoneticisi.getInstance();

        try {
            GirdiYardimcisi.baslikYaz("KISISEL FINANS, VARLIK VE BUTCE YONETIM SISTEMI");
            yonetici.sistemiBaslat();

            // Interface turunden referans kullanimi (Raporlanabilir)
            Raporlanabilir sistemOzeti = yonetici;
            GirdiYardimcisi.bilgiYaz(sistemOzeti.ozetGetir());

            int secim;
            // do-while ana menu dongusu
            do {
                anaMenuyuYazdir();
                secim = girdi.tamSayiOku("Seciminiz (0-8): ", 0, 8);

                switch (secim) {
                    case 1:
                        islemYonetimiMenusu(yonetici, girdi);
                        break;
                    case 2:
                        hesapVeVarlikMenusu(yonetici, girdi);
                        break;
                    case 3:
                        listelemeSiralamaVeFiltrelemeMenusu(yonetici, girdi);
                        break;
                    case 4:
                        kategoriBazliHarcamaAnalizi(yonetici);
                        break;
                    case 5:
                        periyodikButceMatrisiGoster(yonetici);
                        break;
                    case 6:
                        arkaPlanServisleriMenusu(yonetici, girdi);
                        break;
                    case 7:
                        dosyaIslemleriMenusu(yonetici, girdi);
                        break;
                    case 8:
                        grafikselRaporBaslat(yonetici);
                        break;
                    case 0:
                        GirdiYardimcisi.bilgiYaz("Cikis hazirlaniyor, veriler kaydediliyor...");
                        arkaPlanServisleriniDurdur();
                        try {
                            yonetici.verileriKaydet();
                            GirdiYardimcisi.basariYaz("Tum veriler guvenli sekilde kaydedildi.");
                        } catch (IOException e) {
                            GirdiYardimcisi.hataYaz("Cikista kaydetme hatasi: " + e.getMessage());
                        }
                        break;
                    default:
                        GirdiYardimcisi.uyariYaz("Gecersiz secim! Lutfen 0 ile 8 arasinda bir deger girin.");
                }
            } while (secim != 0);

        } finally {
            arkaPlanServisleriniDurdur();
            try {
                GrafikRaporEkrani.kapat();
            } catch (Throwable ignored) {
                // JavaFX modulu yuklu degilse konsol cikisini engelleme
            }
            scanner.close();
            GirdiYardimcisi.basariYaz("Program sonlandirildi. Iyi gunler!");
        }
    }

    private static void anaMenuyuYazdir() {
        GirdiYardimcisi.baslikYaz("ANA MENU");
        System.out.println("1. Gelir ve Gider Kaydi Ekleme / Silme / Guncelleme");
        System.out.println("2. Hesap ve Varlik Yonetimi (Bakiye, Yeni Hesap, Transfer)");
        System.out.println("3. Islemleri Listeleme, Dinamik Siralama ve Filtreleme");
        System.out.println("4. Kategori Bazli Harcama ve Dagilim Analizi");
        System.out.println("5. Periyodik Butce Matrisi Inceleme (2D Aylik/Haftalik Tablo)");
        System.out.println("6. Arka Plan Otomatik Kayit ve Butce Denetim Servisleri (Thread)");
        System.out.println("7. Dosya Islemleri (I/O - Kaydet, Yeniden Yukle, Ekstre Disa Aktar)");
        System.out.println("8. Grafiksel Harcama Raporu (JavaFX PieChart & BarChart)");
        System.out.println("0. Guvenli Cikis");
    }

    // --- 1. Gelir / Gider Kaydi Ekleme, Silme, Guncelleme ---

    private static void islemYonetimiMenusu(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        GirdiYardimcisi.baslikYaz("1. GELIR / GIDER ISLEM YONETIMI");
        System.out.println("1. Yeni Gelir Ekle");
        System.out.println("2. Yeni Gider Ekle");
        System.out.println("3. Yeni Sabit Gider Ekle (Kira, Fatura, Abonelik)");
        System.out.println("4. Islem Sil (ID ile)");
        System.out.println("5. Islem Aciklamasi Guncelle");
        System.out.println("0. Ana Menuye Don");

        int altSecim = girdi.tamSayiOku("Alt secim: ", 0, 5);
        if (altSecim == 0) {
            return;
        }

        try {
            switch (altSecim) {
                case 1:
                    yeniGelirEkle(yonetici, girdi);
                    break;
                case 2:
                    yeniGiderEkle(yonetici, girdi);
                    break;
                case 3:
                    yeniSabitGiderEkle(yonetici, girdi);
                    break;
                case 4:
                    Long silinecekId = (long) girdi.tamSayiOku("Silinecek Islem ID: ", 1, Integer.MAX_VALUE);
                    if (yonetici.islemSil(silinecekId)) {
                        yonetici.verileriKaydet();
                        GirdiYardimcisi.basariYaz("#" + silinecekId + " numarali islem silindi ve bakiye guncellendi.");
                    } else {
                        GirdiYardimcisi.uyariYaz("Belirtilen ID ile islem bulunamadi.");
                    }
                    break;
                case 5:
                    long guncellenecekId = girdi.tamSayiOku("Guncellenecek Islem ID: ", 1, Integer.MAX_VALUE);
                    String yeniAciklama = girdi.metinOku("Yeni aciklama: ");
                    if (yonetici.islemAciklamaGuncelle(guncellenecekId, yeniAciklama)) {
                        yonetici.verileriKaydet();
                        GirdiYardimcisi.basariYaz("Islem aciklamasi guncellendi.");
                    } else {
                        GirdiYardimcisi.uyariYaz("Islem bulunamadi.");
                    }
                    break;
                default:
                    break;
            }
        } catch (YetersizBakiyeException e) {
            // Coklu catch #1: once ozel checked exception
            GirdiYardimcisi.hataYaz(String.format(
                    "%s (Kullanilabilir: %.2f TL, Talep: %.2f TL)",
                    e.getMessage(), e.getMevcutBakiye(), e.getTalepEdilenTutar()
            ));
        } catch (GecersizIslemException e) {
            // Coklu catch #2: ozel unchecked exception
            GirdiYardimcisi.hataYaz("[" + e.getHataKodu() + "] " + e.getMessage());
        } catch (Exception e) {
            // Coklu catch #3: genel exception
            GirdiYardimcisi.hataYaz("Islem sirasinda beklenmeyen hata: " + e.getMessage());
        }
    }

    private static void yeniGelirEkle(FinansYoneticisi yonetici, GirdiYardimcisi girdi)
            throws YetersizBakiyeException, IOException {
        hesaplariKisaListele(yonetici);
        String hesapId = girdi.metinOku("Hesap ID (or: HSP-01): ");
        if (yonetici.hesapBul(hesapId) == null) {
            throw new GecersizIslemException("Belirtilen hesap bulunamadi: " + hesapId, "ERR_HESAP_YOK");
        }
        double tutar = girdi.ondalikliSayiOku("Gelir tutari (TL): ", 0.01, FinansalIslem.MAKS_TEK_ISLEM_TUTARI);
        LocalDate tarih = girdi.tarihOku("Islem tarihi");
        Kategori kategori = kategoriSec(girdi);
        String aciklama = girdi.opsiyonelMetinOku("Aciklama: ", "Gelir Kaydi");
        String kaynak = girdi.metinOku("Gelir kaynagi (or: Maas, Burs): ");
        boolean duzenliMi = girdi.onayOku("Duzenli gelir mi?");
        float vergiOrani = (float) girdi.ondalikliSayiOku("Vergi kesinti orani (% 0-50): ", 0.0, 50.0);
        short periyot = duzenliMi ? (short) girdi.tamSayiOku("Tekrar periyodu (gun): ", 1, 365) : 0;

        Gelir yeniGelir = new Gelir(
                FinansalIslem.sonrakiIdUret(), hesapId, tutar, tarih,
                kategori, aciklama, kaynak, duzenliMi, vergiOrani, periyot
        );
        yonetici.islemEkle(yeniGelir);
        yonetici.verileriKaydet();
        GirdiYardimcisi.basariYaz("Gelir kaydedildi: " + yeniGelir.raporOlustur());
    }

    private static void yeniGiderEkle(FinansYoneticisi yonetici, GirdiYardimcisi girdi)
            throws YetersizBakiyeException, IOException {
        hesaplariKisaListele(yonetici);
        String hesapId = girdi.metinOku("Hesap ID (or: HSP-02): ");
        if (yonetici.hesapBul(hesapId) == null) {
            throw new GecersizIslemException("Belirtilen hesap bulunamadi: " + hesapId, "ERR_HESAP_YOK");
        }
        double tutar = girdi.ondalikliSayiOku("Gider tutari (TL): ", 0.01, FinansalIslem.MAKS_TEK_ISLEM_TUTARI);
        LocalDate tarih = girdi.tarihOku("Islem tarihi");
        Kategori kategori = kategoriSec(girdi);
        String aciklama = girdi.opsiyonelMetinOku("Aciklama: ", "Harcama");
        String satici = girdi.metinOku("Satici / Kurum adi: ");
        String yontem = girdi.opsiyonelMetinOku("Odeme yontemi (bos=Kart/Banka): ", "Kart/Banka");
        boolean zorunluMu = girdi.onayOku("Zorunlu harcama mi?");
        byte oncelik = (byte) girdi.tamSayiOku("Oncelik puani (1-5): ", 1, 5);

        Gider yeniGider = new Gider(
                FinansalIslem.sonrakiIdUret(), hesapId, tutar, tarih,
                kategori, aciklama, yontem, satici, zorunluMu, oncelik
        );
        List<String> uyarilar = yonetici.islemEkle(yeniGider);
        yonetici.verileriKaydet();
        GirdiYardimcisi.basariYaz("Gider kaydedildi: " + yeniGider.raporOlustur());
        butceUyarilariniYazdir(uyarilar);
    }

    private static void yeniSabitGiderEkle(FinansYoneticisi yonetici, GirdiYardimcisi girdi)
            throws YetersizBakiyeException, IOException {
        hesaplariKisaListele(yonetici);
        String hesapId = girdi.metinOku("Hesap ID: ");
        if (yonetici.hesapBul(hesapId) == null) {
            throw new GecersizIslemException("Belirtilen hesap bulunamadi: " + hesapId, "ERR_HESAP_YOK");
        }
        double tutar = girdi.ondalikliSayiOku("Sabit gider tutari (TL): ", 0.01, FinansalIslem.MAKS_TEK_ISLEM_TUTARI);
        LocalDate tarih = girdi.tarihOku("Ilk odeme tarihi");
        Kategori kategori = kategoriSec(girdi);
        String aciklama = girdi.metinOku("Aciklama (or: Ev Kirasi, Internet): ");
        String satici = girdi.metinOku("Kurum / Alacakli: ");
        byte odemeGunu = (byte) girdi.tamSayiOku("Her ayin odeme gunu (1-28): ", 1, 28);
        int taksit = girdi.tamSayiOku("Kalan taksit / ay sayisi (0-120): ", 0, 120);
        boolean otomatikMi = girdi.onayOku("Otomatik odeme talimati var mi?");
        short hatirlatma = (short) girdi.tamSayiOku("Kac gun once hatirlatilsin (0-15): ", 0, 15);

        SabitGider sabitGider = new SabitGider(
                FinansalIslem.sonrakiIdUret(), hesapId, tutar, tarih, kategori, aciklama,
                otomatikMi ? "Otomatik Talimat" : "Manuel Odeme", satici, true, (byte) 5,
                odemeGunu, taksit, otomatikMi, hatirlatma
        );
        List<String> uyarilar = yonetici.islemEkle(sabitGider);
        yonetici.verileriKaydet();
        GirdiYardimcisi.basariYaz("Sabit gider kaydedildi: " + sabitGider.raporOlustur());
        butceUyarilariniYazdir(uyarilar);
    }

    // --- 2. Hesap ve Varlik Yonetimi ---

    private static void hesapVeVarlikMenusu(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        GirdiYardimcisi.baslikYaz("2. HESAP VE VARLIK YONETIMI");
        System.out.println("1. Tum Hesaplari ve Bakiyeleri Listele");
        System.out.println("2. Yeni Hesap Ekle (Vadesiz / Kredi Karti / Nakit Kasa)");
        System.out.println("3. Hesaplar Arasi Bakiye Transferi Yap");
        System.out.println("4. Tur Bazli Ozel Varlik ve Sabit Gider Analizi");
        System.out.println("0. Ana Menuye Don");

        int altSecim = girdi.tamSayiOku("Alt secim: ", 0, 4);
        switch (altSecim) {
            case 1:
                System.out.println("\n--- KAYITLI HESAPLAR (Toplam: " + Hesap.getToplamHesapSayisi() + ") ---");
                for (Hesap h : yonetici.tumHesaplariGetir()) {
                    System.out.println(" * " + h.raporOlustur());
                }
                GirdiYardimcisi.bilgiYaz("Toplam Net Varlik: "
                        + FormatVeTarihYardimcisi.paraFormatla(yonetici.toplamNetVarlikHesapla(), 'T'));
                break;
            case 2:
                yeniHesapEkle(yonetici, girdi);
                break;
            case 3:
                hesapTransferiYap(yonetici, girdi);
                break;
            case 4:
                System.out.println("\n--- TUR BAZLI OZEL ANALIZ (instanceof) ---");
                for (String detay : yonetici.ozelVarlikAnaliziGetir()) {
                    System.out.println(" > " + detay);
                }
                break;
            default:
                break;
        }
    }

    private static void yeniHesapEkle(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        System.out.println("Hesap Turu: 1-Vadesiz Hesap | 2-Kredi Karti | 3-Nakit Kasa");
        int tur = girdi.tamSayiOku("Tur seciniz: ", 1, 3);
        String id = girdi.metinOku("Yeni Hesap ID (or: HSP-04): ");
        if (yonetici.hesapBul(id) != null) {
            GirdiYardimcisi.hataYaz("Bu ID ile kayitli bir hesap zaten var: " + id.trim().toUpperCase(java.util.Locale.ROOT));
            return;
        }
        String ad = FormatVeTarihYardimcisi.basHarfBuyut(girdi.metinOku("Hesap adi: "));
        double minBakiye = (tur == 3) ? 0.0 : -1_000_000.0;
        String bakiyeMesaji = (tur == 3)
                ? "Baslangic nakit bakiyesi (TL, en az 0): "
                : "Baslangic bakiyesi (Kredi karti/ek hesap borcu icin negatif girilebilir): ";
        double bakiye = girdi.ondalikliSayiOku(bakiyeMesaji, minBakiye, 10_000_000.0);

        try {
            Hesap yeniHesap;
            if (tur == 1) {
                String banka = girdi.metinOku("Banka adi: ");
                String iban = girdi.metinOku("IBAN (en az 8 karakter): ");
                yeniHesap = new VadesizHesap(id, ad, bakiye, banka, iban);
            } else if (tur == 2) {
                String banka = girdi.metinOku("Banka adi: ");
                String iban = girdi.metinOku("Kart/IBAN kodu (en az 8 karakter): ");
                double limit = girdi.ondalikliSayiOku("Kredi karti limiti (TL): ", 500.0, 5_000_000.0);
                yeniHesap = new KrediKartiHesabi(id, ad, bakiye, banka, iban, limit);
            } else {
                String konum = girdi.metinOku("Kasa konumu (or: Ev, Ofis): ");
                yeniHesap = new NakitKasa(id, ad, bakiye, konum);
            }
            yonetici.hesapEkle(yeniHesap);
            yonetici.verileriKaydet();
            GirdiYardimcisi.basariYaz("Yeni hesap eklendi: " + yeniHesap.ozetGetir());
        } catch (GecersizIslemException e) {
            GirdiYardimcisi.hataYaz("[" + e.getHataKodu() + "] " + e.getMessage());
        } catch (Exception e) {
            GirdiYardimcisi.hataYaz("Hesap eklenemedi: " + e.getMessage());
        }
    }

    private static void hesapTransferiYap(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        hesaplariKisaListele(yonetici);
        String kaynak = girdi.metinOku("Kaynak Hesap ID: ");
        String hedef = girdi.metinOku("Hedef Hesap ID: ");
        double tutar = girdi.ondalikliSayiOku("Transfer tutari (TL): ", 1.0, FinansalIslem.MAKS_TEK_ISLEM_TUTARI);

        try {
            yonetici.hesaplarArasiTransfer(kaynak, hedef, tutar);
            yonetici.verileriKaydet();
            GirdiYardimcisi.basariYaz(String.format("%.2f TL transfer edildi (%s -> %s).", tutar, kaynak, hedef));
        } catch (YetersizBakiyeException e) {
            GirdiYardimcisi.hataYaz(e.getMessage() + " (Kullanilabilir: " + e.getMevcutBakiye() + " TL)");
        } catch (GecersizIslemException e) {
            GirdiYardimcisi.hataYaz(e.getMessage());
        } catch (IOException e) {
            GirdiYardimcisi.hataYaz("Transfer yapildi ancak dosyaya yazilamadi: " + e.getMessage());
        }
    }

    // --- 3. Listeleme, Dinamik Siralama (Comparator) ve Filtreleme (Filtrelenebilir) ---

    private static void listelemeSiralamaVeFiltrelemeMenusu(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        GirdiYardimcisi.baslikYaz("3. ISLEMLERI SIRALAMA VE FILTRELEME");
        System.out.println("1. Dogal Siralama (Tarihe Gore Artan - Comparable / TreeSet)");
        System.out.println("2. Tarihe Gore Azalan (Anonim Sinif Comparator)");
        System.out.println("3. Tutara Gore Artan (Ic Sinif Comparator)");
        System.out.println("4. Tutara Gore Azalan (Ic Sinif Comparator)");
        System.out.println("5. Kategoriye Gore Alfabetik (Lambda Comparator)");
        System.out.println("6. Kategoriye Gore Filtrele (Filtrelenebilir)");
        System.out.println("7. Son 30 Gune / Tarih Araligina Gore Filtrele");
        System.out.println("8. Tutar Araligina Gore Filtrele");
        System.out.println("9. Anahtar Kelime ile Ara");
        System.out.println("0. Ana Menuye Don");

        int altSecim = girdi.tamSayiOku("Secim: ", 0, 9);
        if (altSecim == 0) {
            return;
        }

        // Interface turunden referans kullanimi (Filtrelenebilir)
        Filtrelenebilir filtreleyici = yonetici;
        List<FinansalIslem> sonuc;

        if (altSecim >= 1 && altSecim <= 5) {
            sonuc = yonetici.siraliIslemleriGetir(altSecim);
        } else if (altSecim == 6) {
            Kategori kat = kategoriSec(girdi);
            sonuc = filtreleyici.kategoriyeGoreFiltrele(kat.getGorunenAd());
        } else if (altSecim == 7) {
            boolean son30Gun = girdi.onayOku("Son 30 gun otomatik secilsin mi?");
            LocalDate baslangic;
            LocalDate bitis;
            if (son30Gun) {
                bitis = LocalDate.now();
                baslangic = FormatVeTarihYardimcisi.gunEkleVeyaCikar(bitis, -30);
            } else {
                baslangic = girdi.tarihOku("Baslangic tarihi");
                bitis = girdi.tarihOku("Bitis tarihi");
            }
            sonuc = filtreleyici.tariheGoreFiltrele(baslangic, bitis);
        } else if (altSecim == 8) {
            double min = girdi.ondalikliSayiOku("Minimum tutar (TL): ", 0.0, FinansalIslem.MAKS_TEK_ISLEM_TUTARI);
            double max = girdi.ondalikliSayiOku("Maksimum tutar (TL): ", min, FinansalIslem.MAKS_TEK_ISLEM_TUTARI);
            sonuc = filtreleyici.limiteGoreFiltrele(min, max);
        } else {
            String kelime = girdi.metinOku("Aranacak kelime (aciklama veya kategori): ");
            sonuc = yonetici.islemAra(kelime);
        }

        islemleriYazdir(sonuc);
    }

    // --- 4. Kategori Bazli Harcama ve Dagilim Analizi (Ic Ice Map) ---

    private static void kategoriBazliHarcamaAnalizi(FinansYoneticisi yonetici) {
        GirdiYardimcisi.baslikYaz("4. KATEGORI BAZLI HARCAMA ANALIZI");
        Map<String, List<Gider>> harita = yonetici.getKategoriGiderHaritasi();
        Map<String, Double> toplamlar = yonetici.kategoriToplamlariniHesapla();

        if (harita.isEmpty()) {
            GirdiYardimcisi.uyariYaz("Henuz kayitli gider bulunmamaktadir.");
            return;
        }

        // Map uzerinde keySet() ile dolasma ornegi
        double genelToplam = yonetici.toplamGiderHesapla();
        for (String kategoriAdi : harita.keySet()) {
            List<Gider> giderListesi = harita.get(kategoriAdi);
            double katToplam = toplamlar.getOrDefault(kategoriAdi, 0.0);
            double pay = genelToplam > 0 ? (katToplam / genelToplam) * 100.0 : 0.0;
            Kategori enumKat = Kategori.metindenBul(kategoriAdi);

            System.out.printf("\n[%s] Adet: %d | Toplam: %.2f TL (Pay: %%%.1f) | Aylik Limit: %.2f TL%n",
                    kategoriAdi, giderListesi.size(), katToplam, pay, enumKat.getVarsayilanAylikLimit());
            for (Gider g : giderListesi) {
                System.out.println("   - " + g.ozetGetir());
            }
        }

        butceUyarilariniYazdir(yonetici.butceAsimUyarilariniKontrolEt());
    }

    // --- 5. Periyodik Butce Matrisi Inceleme (2D Array + 1D Array) ---

    private static void periyodikButceMatrisiGoster(FinansYoneticisi yonetici) {
        GirdiYardimcisi.baslikYaz("5. PERIYODIK BUTCE MATRISI (" + yonetici.getAktifMatrisYili() + " - 12 AY x 4 HAFTA)");
        double[][] matris = yonetici.getYillikHarcamaMatrisiKopyasi();
        double[] aylikToplamlar = yonetici.aylikToplamHarcamalariGetir();

        System.out.printf("%-10s | %10s | %10s | %10s | %10s | %12s%n",
                "Ay", "1. Hafta", "2. Hafta", "3. Hafta", "4. Hafta", "Aylik Toplam");
        System.out.println("----------------------------------------------------------------------------");

        // 1D (AY_ADLARI) ve 2D (matris) dizilerinin ic ice donguyle dolasilmasi
        for (int ay = 0; ay < matris.length; ay++) {
            System.out.printf("%-10s", FinansYoneticisi.AY_ADLARI[ay]);
            for (int hafta = 0; hafta < matris[ay].length; hafta++) {
                System.out.printf(" | %10.2f", matris[ay][hafta]);
            }
            System.out.printf(" | %12.2f%n", aylikToplamlar[ay]);
        }

        butceUyarilariniYazdir(yonetici.butceAsimUyarilariniKontrolEt());
    }

    // --- 6. Arka Plan Otomatik Kayit ve Butce Denetim Servisleri (Thread & Runnable) ---

    private static void arkaPlanServisleriMenusu(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        GirdiYardimcisi.baslikYaz("6. ARKA PLAN SERVISLERI (THREAD & RUNNABLE)");
        boolean yedekAktif = yedeklemeThread != null && yedeklemeThread.isCalisiyor();
        boolean denetimAktif = denetimThread != null && denetimThread.isAlive();

        System.out.println("Otomatik Yedekleme Thread : " + (yedekAktif ? "CALISIYOR" : "DURDURULDU"));
        System.out.println("Butce Denetim Runnable    : " + (denetimAktif ? "CALISIYOR" : "DURDURULDU"));
        System.out.println("Son Yedek Zamani          : " + yonetici.getSonYedekZamani());
        System.out.println("------------------------------------------");
        System.out.println("1. Arka Plan Servislerini Baslat (Yedekleme + Denetim)");
        System.out.println("2. Arka Plan Servislerini Guvenli Durdur (join ile bekle)");
        System.out.println("3. Servis Calisma Loglarini Goruntule");
        System.out.println("0. Ana Menuye Don");

        int altSecim = girdi.tamSayiOku("Alt secim: ", 0, 3);
        switch (altSecim) {
            case 1:
                if (yedekAktif || denetimAktif) {
                    GirdiYardimcisi.uyariYaz("Servisler zaten aktif durumda.");
                    return;
                }
                Integer saniye = girdi.tamSayiOku("Calisma periyodu (saniye, or: 10): ", 3, 300);
                long aralikMs = saniye * 1000L;

                yedeklemeThread = new OtomatikYedeklemeThread(yonetici, SERVIS_LOGLARI, aralikMs);
                denetimGorevi = new ButceDenetleyiciTask(yonetici, SERVIS_LOGLARI, aralikMs);
                denetimThread = new Thread(denetimGorevi, "ButceDenetleyiciThread");

                yedeklemeThread.start();
                denetimThread.start();
                GirdiYardimcisi.basariYaz("Her iki arka plan servisi " + saniye + " sn periyotla baslatildi.");
                break;
            case 2:
                arkaPlanServisleriniDurdur();
                GirdiYardimcisi.basariYaz("Arka plan servisleri guvenli sekilde durduruldu.");
                break;
            case 3:
                synchronized (SERVIS_LOGLARI) {
                    if (SERVIS_LOGLARI.isEmpty()) {
                        GirdiYardimcisi.bilgiYaz("Henuz servis logu olusmadi.");
                    } else {
                        System.out.println("\n--- ARKA PLAN SERVIS LOGLARI ---");
                        for (String log : SERVIS_LOGLARI) {
                            System.out.println(" * " + log);
                        }
                    }
                }
                if (yedeklemeThread != null) {
                    GirdiYardimcisi.bilgiYaz(yedeklemeThread.raporOlustur());
                }
                break;
            default:
                break;
        }
    }

    private static void arkaPlanServisleriniDurdur() {
        if (yedeklemeThread != null && yedeklemeThread.isAlive()) {
            yedeklemeThread.servisiDurdur();
            try {
                yedeklemeThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (denetimGorevi != null) {
            denetimGorevi.goreviDurdur();
        }
        if (denetimThread != null && denetimThread.isAlive()) {
            denetimThread.interrupt();
            try {
                denetimThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // --- 7. Dosya Islemleri (I/O) ---

    private static void dosyaIslemleriMenusu(FinansYoneticisi yonetici, GirdiYardimcisi girdi) {
        GirdiYardimcisi.baslikYaz("7. DOSYA ISLEMLERI VE RAPOR DISA AKTARMA");
        System.out.println("1. Tum Verileri Dosyaya Kaydet (data/hesaplar.csv & data/islemler.csv)");
        System.out.println("2. Verileri Dosyadan Yeniden Yukle");
        System.out.println("3. Ozet Finansal Ekstreyi Metin Dosyasina Disa Aktar (.txt)");
        System.out.println("4. Tam Finansal Raporu Konsolda Goruntule");
        System.out.println("0. Ana Menuye Don");

        int altSecim = girdi.tamSayiOku("Alt secim: ", 0, 4);
        try {
            switch (altSecim) {
                case 1:
                    yonetici.verileriKaydet();
                    GirdiYardimcisi.basariYaz("Hesap ve islem verileri kaydedildi.");
                    break;
                case 2:
                    yonetici.sistemiBaslat();
                    break;
                case 3:
                    String dosyaAdi = girdi.opsiyonelMetinOku("Rapor dosya adi (bos=finans_ekstre.txt): ", "finans_ekstre.txt");
                    String olusanYol = yonetici.raporDisaAktar(dosyaAdi);
                    GirdiYardimcisi.basariYaz("Ozet finansal ekstre olusturuldu -> " + olusanYol);
                    break;
                case 4:
                    System.out.println(yonetici.raporOlustur());
                    break;
                default:
                    break;
            }
        } catch (IOException e) {
            GirdiYardimcisi.hataYaz("Dosya islemi sirasinda hata olustu: " + e.getMessage());
        }
    }

    // --- 8. Grafiksel Harcama Raporu (JavaFX) ---

    private static void grafikselRaporBaslat(FinansYoneticisi yonetici) {
        GirdiYardimcisi.baslikYaz("8. JAVAFX GRAFIKSEL HARCAMA RAPORU");
        try {
            GrafikRaporEkrani.goster(yonetici);
            GirdiYardimcisi.basariYaz("JavaFX grafik penceresi acildi. Pencereyi kapattiginizda konsoldan devam edebilirsiniz.");
        } catch (Throwable t) {
            GirdiYardimcisi.hataYaz("JavaFX penceresi acilamadi: " + t.getMessage());
            GirdiYardimcisi.uyariYaz("VM Options icinde JavaFX --module-path ayarlarinin yapildigindan emin olun (bkz. README.txt).");
        }
    }

    // --- Ortak Konsol Yardimcilari ---

    private static void hesaplariKisaListele(FinansYoneticisi yonetici) {
        System.out.println("\nMevcut Hesaplar:");
        for (Hesap h : yonetici.tumHesaplariGetir()) {
            System.out.println(" - " + h.ozetGetir());
        }
    }

    private static Kategori kategoriSec(GirdiYardimcisi girdi) {
        Kategori[] kategoriler = Kategori.values();
        System.out.println("Kategoriler:");
        for (int i = 0; i < kategoriler.length; i++) {
            System.out.printf(" %d. %s (Aylik Limit: %.0f TL)%n",
                    i + 1, kategoriler[i].getGorunenAd(), kategoriler[i].getVarsayilanAylikLimit());
        }
        int secim = girdi.tamSayiOku("Kategori numarasi: ", 1, kategoriler.length);
        return kategoriler[secim - 1];
    }

    private static void islemleriYazdir(List<FinansalIslem> islemler) {
        if (islemler.isEmpty()) {
            GirdiYardimcisi.uyariYaz("Kriterlere uygun islem kaydi bulunamadi.");
            return;
        }
        System.out.println("\n--- BULUNAN ISLEMLER (" + islemler.size() + " adet) ---");
        for (FinansalIslem islem : islemler) {
            // Dinamik baglama (polimorfizm): her alt sinif kendi raporOlustur() metodunu calistirir
            System.out.println(" * " + islem.raporOlustur());
        }
    }

    private static void butceUyarilariniYazdir(List<String> uyarilar) {
        if (uyarilar == null || uyarilar.isEmpty()) {
            return;
        }
        System.out.println();
        for (String uyari : uyarilar) {
            GirdiYardimcisi.uyariYaz(uyari);
        }
    }
}
