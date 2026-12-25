package util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Scanner ile klavyeden guvenli veri okuyan ve ANSI renkli konsol ciktilari
 * sunan yardimci sinif (Bonus: Renkli konsol ciktilari).
 */
public class GirdiYardimcisi {
    public static final String RESET = "\u001B[0m";
    public static final String KIRMIZI = "\u001B[31m";
    public static final String YESIL = "\u001B[32m";
    public static final String SARI = "\u001B[33m";
    public static final String MAVI = "\u001B[34m";
    public static final String CAMGOBEGI = "\u001B[36m";
    public static final String KALIN = "\u001B[1m";

    private final Scanner scanner;

    public GirdiYardimcisi(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Belirtilen aralikta tam sayi okur; hatali giriste InputMismatchException yakalar.
     */
    public int tamSayiOku(String mesaj, int min, int max) {
        while (true) {
            System.out.print(CAMGOBEGI + mesaj + RESET);
            try {
                int deger = scanner.nextInt();
                String kalan = scanner.nextLine().trim(); // Satir sonu tamponunu temizle
                if (!kalan.isEmpty()) {
                    hataYaz("Hatali giris! Lutfen yalnizca tek bir tam sayi giriniz.");
                    continue;
                }
                if (deger < min || deger > max) {
                    uyariYaz("Lutfen " + min + " ile " + max + " arasinda bir sayi giriniz.");
                    continue;
                }
                return deger;
            } catch (InputMismatchException e) {
                scanner.nextLine(); // Hatali girdiyi temizle
                hataYaz("Hatali giris! Sayi beklenirken gecersiz karakter girildi.");
            }
        }
    }

    /**
     * Ondalikli sayi okur; virgul veya nokta girisini kabul eder ve NumberFormatException yakalar.
     */
    public double ondalikliSayiOku(String mesaj, double min, double max) {
        while (true) {
            System.out.print(CAMGOBEGI + mesaj + RESET);
            String satir = scanner.nextLine().trim().replace(',', '.');
            try {
                Double deger = Double.parseDouble(satir);
                if (deger.isNaN() || deger.isInfinite()) {
                    hataYaz("Gecersiz sayisal deger! Lutfen sonlu bir sayi giriniz.");
                    continue;
                }
                if (deger < min || deger > max) {
                    uyariYaz(String.format("Deger %.2f ile %.2f arasinda olmalidir.", min, max));
                    continue;
                }
                return deger;
            } catch (NumberFormatException e) {
                hataYaz("Hatali sayi bicimi! Ornek: 1250.50");
            }
        }
    }

    /**
     * Bos olmayan metin okur.
     */
    public String metinOku(String mesaj) {
        while (true) {
            System.out.print(CAMGOBEGI + mesaj + RESET);
            String girdi = scanner.nextLine().trim();
            if (!girdi.isEmpty()) {
                return girdi;
            }
            uyariYaz("Bu alan bos birakilamaz.");
        }
    }

    /**
     * Bos birakilabilir metin okur (bos birakilirsa varsayilan degeri dondurur).
     */
    public String opsiyonelMetinOku(String mesaj, String varsayilan) {
        System.out.print(CAMGOBEGI + mesaj + RESET);
        String girdi = scanner.nextLine().trim();
        return girdi.isEmpty() ? varsayilan : girdi;
    }

    /**
     * Kullanicidan tarih okur; bos birakilirsa bugunun tarihini dondurur.
     */
    public LocalDate tarihOku(String mesaj) {
        while (true) {
            System.out.print(CAMGOBEGI + mesaj + " (yyyy-MM-dd, bos=bugun): " + RESET);
            String girdi = scanner.nextLine().trim();
            if (girdi.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return FormatVeTarihYardimcisi.metindenTarihCoz(girdi);
            } catch (DateTimeParseException e) {
                hataYaz("Gecersiz tarih bicimi! Ornek: 2026-12-25");
            }
        }
    }

    /**
     * Evet/Hayir onayi okur (Wrapper Boolean kullanimi).
     */
    public boolean onayOku(String mesaj) {
        while (true) {
            System.out.print(CAMGOBEGI + mesaj + " (E/H): " + RESET);
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("E") || cevap.equalsIgnoreCase("EVET")) {
                return Boolean.TRUE;
            }
            if (cevap.equalsIgnoreCase("H") || cevap.equalsIgnoreCase("HAYIR")) {
                return Boolean.FALSE;
            }
            uyariYaz("Lutfen E (Evet) veya H (Hayir) giriniz.");
        }
    }

    public static void basariYaz(String mesaj) {
        System.out.println(YESIL + "[BASARILI] " + mesaj + RESET);
    }

    public static void bilgiYaz(String mesaj) {
        System.out.println(MAVI + "[BILGI] " + mesaj + RESET);
    }

    public static void uyariYaz(String mesaj) {
        System.out.println(SARI + "[UYARI] " + mesaj + RESET);
    }

    public static void hataYaz(String mesaj) {
        System.out.println(KIRMIZI + "[HATA] " + mesaj + RESET);
    }

    public static void baslikYaz(String baslik) {
        System.out.println("\n" + KALIN + MAVI + "==========================================");
        System.out.println("  " + baslik);
        System.out.println("==========================================" + RESET);
    }
}