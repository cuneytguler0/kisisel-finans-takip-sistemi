package service;

import model.Kategori;
import java.time.LocalDate;

/**
 * Yalnizca service paketi icindeki siniflar tarafindan kullanilmak uzere
 * paket ici (package-private / varsayilan) erisim duzeyiyle tanimlanmis yardimci sinif.
 */
class PaketIciYardimci {
    static final int AY_SAYISI = 12;
    static final int HAFTA_SAYISI = 4;

    /**
     * Verilen tarihin ay icindeki hafta indeksini (0-3) hesaplar.
     */
    static int haftaIndeksiBul(LocalDate tarih) {
        if (tarih == null) {
            return 0;
        }
        int gun = tarih.getDayOfMonth();
        int indeks = (gun - 1) / 7;
        return indeks >= HAFTA_SAYISI ? HAFTA_SAYISI - 1 : indeks;
    }

    /**
     * Bir kategorinin aylik butce limitine gore yuzdesel kullanim oranini hesaplar.
     */
    static double butceKullanimYuzdesi(Kategori kategori, double toplamHarcama) {
        if (kategori == null || kategori.getVarsayilanAylikLimit() <= 0) {
            return 0.0;
        }
        return (toplamHarcama / kategori.getVarsayilanAylikLimit()) * 100.0;
    }

    /**
     * 2 boyutlu harcama matrisindeki tum degerleri sifirlar.
     */
    static void matrisiSifirla(double[][] matris) {
        for (int ay = 0; ay < matris.length; ay++) {
            for (int hafta = 0; hafta < matris[ay].length; hafta++) {
                matris[ay][hafta] = 0.0;
            }
        }
    }
}