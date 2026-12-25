package util;

import model.BankaHesabi;
import model.FinansalIslem;
import model.Gelir;
import model.Gider;
import model.Hesap;
import model.Kategori;
import model.KrediKartiHesabi;
import model.NakitKasa;
import model.SabitGider;
import model.VadesizHesap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

/**
 * Hesap, islem ve rapor dosyalarinin okuma/yazma islemlerini yoneten sinif.
 * Platform bagimsiz goreli dosya yollari icin File.separator kullanir.
 */
public class DosyaYoneticisi {
    public static final String VERI_KLASORU = "data";
    public static final String HESAPLAR_DOSYASI = VERI_KLASORU + File.separator + "hesaplar.csv";
    public static final String YEDEK_HESAPLAR_DOSYASI = VERI_KLASORU + File.separator + "yedek_hesaplar.csv";
    public static final String ISLEMLER_DOSYASI = VERI_KLASORU + File.separator + "islemler.csv";
    public static final String YEDEK_ISLEMLER_DOSYASI = VERI_KLASORU + File.separator + "yedek_islemler.csv";

    private static final String HESAP_BASLIK = "TUR;ID;AD;BAKIYE;PB;AKTIF;RISK;EK1;EK2;EK3;EK4;EK5;EK6;EK7;EK8";
    private static final String ISLEM_BASLIK = "TUR;ID;HESAP_ID;TUTAR;TARIH;KATEGORI;ACIKLAMA;EK1;EK2;EK3;EK4;EK5;EK6;EK7;EK8";

    /**
     * Veri klasorunun var oldugundan emin olur.
     */
    public void veriKlasorunuHazirla() {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }

    /**
     * Hesaplari varsayilan hesap dosyasina yazar (method overloading #1).
     */
    public synchronized void hesaplariKaydet(Collection<Hesap> hesaplar) throws IOException {
        hesaplariKaydet(hesaplar, HESAPLAR_DOSYASI);
    }

    /**
     * Hesaplari belirtilen dosya yoluna FileWriter + BufferedWriter ve UTF-8 ile yazar (method overloading #2).
     */
    public synchronized void hesaplariKaydet(Collection<Hesap> hesaplar, String dosyaYolu) throws IOException {
        veriKlasorunuHazirla();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosyaYolu, StandardCharsets.UTF_8))) {
            writer.write(HESAP_BASLIK);
            writer.newLine();
            for (Hesap hesap : hesaplar) {
                writer.write(hesap.csvFormatinaDonustur());
                writer.newLine();
            }
        }
    }

    /**
     * Hesaplari Scanner(File) ve hasNextLine() kontrolu ile dosyadan okur.
     */
    public synchronized List<Hesap> hesaplariOku() throws IOException {
        List<Hesap> hesaplar = new ArrayList<>();
        File dosya = new File(HESAPLAR_DOSYASI);
        if (!dosya.exists()) {
            return hesaplar;
        }

        Scanner dosyaScanner = null;
        try {
            dosyaScanner = new Scanner(dosya, StandardCharsets.UTF_8);
            boolean ilkSatir = true;
            while (dosyaScanner.hasNextLine()) {
                String satir = dosyaScanner.nextLine().trim();
                if (satir.isEmpty() || ilkSatir) {
                    ilkSatir = false;
                    continue;
                }
                try {
                    Hesap hesap = satirdanHesapOlustur(satir);
                    if (hesap != null) {
                        hesaplar.add(hesap);
                    }
                } catch (NumberFormatException e) {
                    GirdiYardimcisi.uyariYaz("Hesap satirinda sayisal bicim hatasi atlandi: " + satir);
                } catch (Exception e) {
                    GirdiYardimcisi.uyariYaz("Bozuk hesap satiri atlandi: " + e.getMessage());
                }
            }
        } finally {
            if (dosyaScanner != null) {
                dosyaScanner.close();
            }
        }
        return hesaplar;
    }

    /**
     * Islemleri belirtilen dosya yoluna FileWriter + BufferedWriter ve UTF-8 ile yazar.
     */
    public synchronized void islemleriKaydet(Collection<FinansalIslem> islemler, String dosyaYolu) throws IOException {
        veriKlasorunuHazirla();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosyaYolu, StandardCharsets.UTF_8))) {
            writer.write(ISLEM_BASLIK);
            writer.newLine();
            for (FinansalIslem islem : islemler) {
                writer.write(islem.csvFormatinaDonustur());
                writer.newLine();
            }
        }
    }

    /**
     * Islemleri BufferedReader + FileReader ve UTF-8 ile dosyadan okur.
     */
    public synchronized List<FinansalIslem> islemleriOku(String dosyaYolu) throws IOException {
        List<FinansalIslem> islemler = new ArrayList<>();
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            return islemler;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir;
            boolean ilkSatir = true;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || ilkSatir) {
                    ilkSatir = false;
                    continue;
                }
                try {
                    FinansalIslem islem = satirdanIslemOlustur(satir);
                    if (islem != null) {
                        islemler.add(islem);
                    }
                } catch (NumberFormatException e) {
                    GirdiYardimcisi.uyariYaz("Islem satirinda sayi donusum hatasi atlandi: " + satir);
                } catch (Exception e) {
                    GirdiYardimcisi.uyariYaz("Bozuk islem satiri atlandi: " + e.getMessage());
                }
            }
        }
        return islemler;
    }

    /**
     * Ozet finansal ekstreyi metin dosyasina disa aktarir.
     */
    public synchronized String ozetRaporuDosyayaYaz(String dosyaAdi, String raporIcerigi) throws IOException {
        veriKlasorunuHazirla();
        String duzenliAd = FormatVeTarihYardimcisi.dosyaAdiDuzenle(dosyaAdi, ".txt");
        String tamYol = VERI_KLASORU + File.separator + duzenliAd;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tamYol, StandardCharsets.UTF_8))) {
            writer.write(raporIcerigi);
        }
        return tamYol;
    }

    private Hesap satirdanHesapOlustur(String satir) {
        String[] p = satir.split(";");
        if (p.length < 7) {
            return null;
        }
        String tur = p[0];
        String id = p[1];
        String ad = p[2];
        double bakiye = Double.parseDouble(p[3]);
        char paraBirimi = p[4].charAt(0);
        boolean aktifMi = Boolean.parseBoolean(p[5]);
        byte risk = Byte.parseByte(p[6]);

        switch (tur) {
            case "VADESIZ":
                if (p.length < 15) return null;
                return new VadesizHesap(
                        id, ad, bakiye, paraBirimi, aktifMi, risk,
                        p[7], p[8], Short.parseShort(p[9]), Float.parseFloat(p[10]),
                        Double.parseDouble(p[11]), Integer.parseInt(p[12]),
                        Boolean.parseBoolean(p[13]), Double.parseDouble(p[14])
                );
            case "KREDI_KARTI":
                if (p.length < 15) return null;
                return new KrediKartiHesabi(
                        id, ad, bakiye, paraBirimi, aktifMi, risk,
                        p[7], p[8], Short.parseShort(p[9]), Float.parseFloat(p[10]),
                        Double.parseDouble(p[11]), Byte.parseByte(p[12]),
                        Float.parseFloat(p[13]), Integer.parseInt(p[14])
                );
            case "NAKIT":
                if (p.length < 11) return null;
                return new NakitKasa(
                        id, ad, bakiye, paraBirimi, aktifMi, risk,
                        p[7], Double.parseDouble(p[8]),
                        Boolean.parseBoolean(p[9]), Integer.parseInt(p[10])
                );
            case "BANKA":
                if (p.length < 11) return null;
                return new BankaHesabi(
                        id, ad, bakiye, paraBirimi, aktifMi, risk,
                        p[7], p[8], Short.parseShort(p[9]), Float.parseFloat(p[10])
                );
            default:
                return null;
        }
    }

    private FinansalIslem satirdanIslemOlustur(String satir) {
        String[] p = satir.split(";");
        if (p.length < 7) {
            return null;
        }
        String tur = p[0];
        long islemId = Long.parseLong(p[1]);
        String hesapId = p[2];
        double tutar = Double.parseDouble(p[3]);
        LocalDate tarih = LocalDate.parse(p[4], FormatVeTarihYardimcisi.TARIH_FORMATI);
        Kategori kategori = Kategori.metindenBul(p[5]);
        String aciklama = p[6];

        switch (tur) {
            case "GELIR":
                if (p.length < 11) return null;
                return new Gelir(
                        islemId, hesapId, tutar, tarih, kategori, aciklama,
                        p[7], Boolean.parseBoolean(p[8]),
                        Float.parseFloat(p[9]), Short.parseShort(p[10])
                );
            case "GIDER":
                if (p.length < 11) return null;
                return new Gider(
                        islemId, hesapId, tutar, tarih, kategori, aciklama,
                        p[7], p[8], Boolean.parseBoolean(p[9]), Byte.parseByte(p[10])
                );
            case "SABIT_GIDER":
                if (p.length < 15) return null;
                return new SabitGider(
                        islemId, hesapId, tutar, tarih, kategori, aciklama,
                        p[7], p[8], Boolean.parseBoolean(p[9]), Byte.parseByte(p[10]),
                        Byte.parseByte(p[11]), Integer.parseInt(p[12]),
                        Boolean.parseBoolean(p[13]), Short.parseShort(p[14])
                );
            default:
                return null;
        }
    }
}