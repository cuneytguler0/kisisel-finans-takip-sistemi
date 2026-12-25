package service;

import model.FinansalIslem;
import java.util.Comparator;

/**
 * Finansal islemleri farkli olcutlere gore siralamak icin ic siniflar (inner class)
 * ve anonim siniflar iceren Comparator yardimci sinifi.
 */
public class IslemKarsilastirici {

    /**
     * Tutara gore artan siralama yapan statik ic sinif (inner class).
     */
    public static class TutarArtanKarsilastirici implements Comparator<FinansalIslem> {
        @Override
        public int compare(FinansalIslem o1, FinansalIslem o2) {
            int tutarFarki = Double.compare(o1.getTutar(), o2.getTutar());
            return tutarFarki != 0 ? tutarFarki : Long.compare(o1.getIslemId(), o2.getIslemId());
        }
    }

    /**
     * Tutara gore azalan siralama yapan statik ic sinif (inner class).
     */
    public static class TutarAzalanKarsilastirici implements Comparator<FinansalIslem> {
        @Override
        public int compare(FinansalIslem o1, FinansalIslem o2) {
            int tutarFarki = Double.compare(o2.getTutar(), o1.getTutar());
            return tutarFarki != 0 ? tutarFarki : Long.compare(o1.getIslemId(), o2.getIslemId());
        }
    }

    /**
     * Tarihe gore yeniden eskiye siralayan anonim sinif (anonymous class) ornegi.
     */
    public static Comparator<FinansalIslem> tariheGoreAzalan() {
        return new Comparator<FinansalIslem>() {
            @Override
            public int compare(FinansalIslem o1, FinansalIslem o2) {
                int tarihFarki = o2.getTarih().compareTo(o1.getTarih());
                return tarihFarki != 0 ? tarihFarki : Long.compare(o2.getIslemId(), o1.getIslemId());
            }
        };
    }

    /**
     * Kategori adina gore alfabetik siralayan Lambda tabanli Comparator (Bonus: Lambda).
     */
    public static Comparator<FinansalIslem> kategoriyeGoreArtan() {
        return (o1, o2) -> {
            int katFarki = o1.getKategori().getGorunenAd()
                    .compareToIgnoreCase(o2.getKategori().getGorunenAd());
            return katFarki != 0 ? katFarki : Double.compare(o2.getTutar(), o1.getTutar());
        };
    }
}