package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Tarih-saat islemleri, metin formatlama ve dogrulama araclarini iceren
 * final yardimci (utility) sinifidir. Miras alinmasini onlemek icin final yapilmistir.
 */
public final class FormatVeTarihYardimcisi {
    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter GORUNUM_TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter TARIH_SAAT_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private FormatVeTarihYardimcisi() {
        // Yardimci siniftan nesne uretilmesini engellemek icin private yapici
    }

    /**
     * LocalDate nesnesini okunabilir (dd.MM.yyyy) bicime donusturur.
     */
    public static String tarihFormatla(LocalDate tarih) {
        return tarih != null ? tarih.format(GORUNUM_TARIH_FORMATI) : "-";
    }

    /**
     * Anlik tarih ve saati (dd.MM.yyyy HH:mm:ss) biciminde dondurur.
     */
    public static String simdikiZamanDamgasi() {
        return LocalDateTime.now().format(TARIH_SAAT_FORMATI);
    }

    /**
     * Girilen metni LocalDate nesnesine cevirir (yyyy-MM-dd veya dd.MM.yyyy destekler).
     */
    public static LocalDate metindenTarihCoz(String metin) throws DateTimeParseException {
        if (metin == null || metin.trim().isEmpty()) {
            return LocalDate.now();
        }
        String temiz = metin.trim();
        if (temiz.contains(".")) {
            return LocalDate.parse(temiz, GORUNUM_TARIH_FORMATI);
        }
        return LocalDate.parse(temiz, TARIH_FORMATI);
    }

    /**
     * Tarihin belirtilen [baslangic, bitis] araliginda olup olmadigini kontrol eder
     * (isBefore ve isAfter kullanimi).
     */
    public static boolean tarihAraligindaMi(LocalDate hedef, LocalDate baslangic, LocalDate bitis) {
        if (hedef == null) {
            return false;
        }
        boolean baslangictanOnce = baslangic != null && hedef.isBefore(baslangic);
        boolean bitistenSonra = bitis != null && hedef.isAfter(bitis);
        return !baslangictanOnce && !bitistenSonra;
    }

    /**
     * Verilen tarihe gun ekler veya cikarir (negatif deger gun cikarir).
     */
    public static LocalDate gunEkleVeyaCikar(LocalDate tarih, int gunSayisi) {
        LocalDate temel = tarih != null ? tarih : LocalDate.now();
        return gunSayisi >= 0 ? temel.plusDays(gunSayisi) : temel.minusDays(Math.abs(gunSayisi));
    }

    /**
     * IBAN metnini guvenli gosterim icin maskeler (substring, replace, startsWith,
     * toUpperCase, length, charAt kullanimi).
     */
    public static String ibanMaskele(String hamIban) {
        if (hamIban == null || hamIban.trim().isEmpty()) {
            return "IBAN_YOK";
        }
        String temiz = hamIban.trim().replace(" ", "").toUpperCase(Locale.ROOT);
        if (temiz.length() < 8) {
            return temiz;
        }
        String bas = temiz.substring(0, 4);
        String son = temiz.substring(temiz.length() - 4);
        String onEk = temiz.startsWith("TR") ? "" : "TR-";
        return onEk + bas + " **** **** " + son;
    }

    /**
     * Dosya adinin beklenen uzantiyla bitip bitmedigini ve icerik konumunu inceler
     * (endsWith, toLowerCase, indexOf, lastIndexOf, contains kullanimi).
     */
    public static String dosyaAdiDuzenle(String dosyaAdi, String beklenenUzanti) {
        if (dosyaAdi == null || dosyaAdi.trim().isEmpty()) {
            return "rapor" + beklenenUzanti;
        }
        String temiz = dosyaAdi.trim().replace(" ", "_").toLowerCase(Locale.ROOT);
        int slashKonum = Math.max(temiz.lastIndexOf('/'), temiz.lastIndexOf('\\'));
        if (slashKonum != -1) {
            temiz = temiz.substring(slashKonum + 1);
        }
        String uzanti = beklenenUzanti.toLowerCase(Locale.ROOT);
        int noktaKonum = temiz.indexOf('.');
        if (noktaKonum == -1 || !temiz.endsWith(uzanti)) {
            temiz = temiz.contains(".") ? temiz.substring(0, temiz.lastIndexOf('.')) + uzanti : temiz + uzanti;
        }
        if (temiz.equals(uzanti) || temiz.startsWith("..")) {
            return "rapor" + uzanti;
        }
        return temiz;
    }

    /**
     * Parasal tutari okunabilir bicimde formatlar.
     */
    public static String paraFormatla(double tutar, char paraBirimi) {
        String simge = Character.toUpperCase(paraBirimi) == 'T' ? "TL" : String.valueOf(paraBirimi);
        return String.format("%,.2f %s", tutar, simge);
    }

    /**
     * Metnin ilk harfini buyuk, kalanini kucuk hale getirir (charAt, substring, toLowerCase).
     */
    public static String basHarfBuyut(String metin) {
        if (metin == null || metin.trim().isEmpty()) {
            return "";
        }
        String temiz = metin.trim();
        char ilk = Character.toUpperCase(temiz.charAt(0));
        return ilk + temiz.substring(1).toLowerCase(Locale.ROOT);
    }

    /**
     * Iki metnin esitligini guvenli bicimde kontrol eder (equalsIgnoreCase).
     */
    public static boolean metinlerEsitMi(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.trim().equalsIgnoreCase(b.trim());
    }
}