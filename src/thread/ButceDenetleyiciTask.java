package thread;

import service.FinansYoneticisi;
import util.FormatVeTarihYardimcisi;

import java.util.List;

/**
 * Arka planda kategori butce limitlerini periyodik olarak tarayan
 * Runnable arayuzu implementasyonu.
 */
public class ButceDenetleyiciTask implements Runnable {
    private final FinansYoneticisi yonetici;
    private final List<String> ortakServisLoglari;
    private final long aralikMilisaniye;
    private volatile boolean calisiyor;
    private volatile int kontrolSayisi;

    public ButceDenetleyiciTask(FinansYoneticisi yonetici,
                                List<String> ortakServisLoglari,
                                long aralikMilisaniye) {
        this.yonetici = yonetici;
        this.ortakServisLoglari = ortakServisLoglari;
        this.aralikMilisaniye = aralikMilisaniye;
        this.calisiyor = true;
        this.kontrolSayisi = 0;
    }

    @Override
    public void run() {
        logEkle("Butce denetim servisi baslatildi (Periyot: " + (aralikMilisaniye / 1000) + " sn).");
        while (calisiyor) {
            try {
                Thread.sleep(aralikMilisaniye);
                if (!calisiyor) {
                    break;
                }
                List<String> uyarilar = yonetici.butceAsimUyarilariniKontrolEt();
                kontrolSayisi++;
                if (uyarilar.isEmpty()) {
                    logEkle("Denetim #" + kontrolSayisi + ": Tum kategoriler limit dahilinde.");
                } else {
                    for (String uyari : uyarilar) {
                        logEkle("Denetim #" + kontrolSayisi + " UYARI -> " + uyari);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logEkle("Butce denetim gorevi kesinti sinyali ile durduruldu.");
                break;
            }
        }
    }

    /**
     * Ortak log listesine synchronized blok icinde guvenli ekleme yapar.
     */
    private void logEkle(String mesaj) {
        synchronized (ortakServisLoglari) {
            ortakServisLoglari.add("[" + FormatVeTarihYardimcisi.simdikiZamanDamgasi()
                    + "] [DENETIM] " + mesaj);
        }
    }

    public void goreviDurdur() {
        this.calisiyor = false;
    }

    public int getKontrolSayisi() {
        return kontrolSayisi;
    }
}