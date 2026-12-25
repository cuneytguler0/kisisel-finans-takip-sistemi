package thread;

import model.Raporlanabilir;
import service.FinansYoneticisi;
import util.FormatVeTarihYardimcisi;

import java.io.IOException;
import java.util.List;

/**
 * Verileri belirli araliklarla arka planda otomatik yedekleyen Thread alt sinifi.
 * Hem Thread sinifindan kalitim alir hem de Raporlanabilir arayuzunu implemente eder.
 */
public class OtomatikYedeklemeThread extends Thread implements Raporlanabilir {
    private final FinansYoneticisi yonetici;
    private final List<String> ortakServisLoglari;
    private final long aralikMilisaniye;
    private volatile boolean calisiyor;
    private volatile int basariliYedekSayisi;

    public OtomatikYedeklemeThread(FinansYoneticisi yonetici,
                                   List<String> ortakServisLoglari,
                                   long aralikMilisaniye) {
        super("OtomatikYedeklemeThread");
        this.yonetici = yonetici;
        this.ortakServisLoglari = ortakServisLoglari;
        this.aralikMilisaniye = aralikMilisaniye;
        this.calisiyor = true;
        this.basariliYedekSayisi = 0;
    }

    @Override
    public void run() {
        logEkle("Otomatik yedekleme servisi baslatildi (Periyot: " + (aralikMilisaniye / 1000) + " sn).");
        while (calisiyor) {
            try {
                Thread.sleep(aralikMilisaniye);
                if (!calisiyor) {
                    break;
                }
                yonetici.arkaPlanYedekAl();
                basariliYedekSayisi++;
                logEkle("Otomatik yedek alindi (#" + basariliYedekSayisi
                        + ") -> data/yedek_hesaplar.csv & data/yedek_islemler.csv");
            } catch (InterruptedException e) {
                // Thread durdurulurken uyku kesildiginde guvenli cikis yapilir
                Thread.currentThread().interrupt();
                logEkle("Otomatik yedekleme thread'i kesinti sinyali ile durduruldu.");
                break;
            } catch (IOException e) {
                logEkle("Otomatik yedekleme hatasi: " + e.getMessage());
            }
        }
    }

    /**
     * Ortak log listesine birden fazla thread ayni anda yazarken veri tutarliligini korur.
     */
    private void logEkle(String mesaj) {
        synchronized (ortakServisLoglari) {
            ortakServisLoglari.add("[" + FormatVeTarihYardimcisi.simdikiZamanDamgasi()
                    + "] [YEDEKLEME] " + mesaj);
        }
    }

    public void servisiDurdur() {
        this.calisiyor = false;
        this.interrupt();
    }

    public boolean isCalisiyor() {
        return calisiyor && isAlive();
    }

    public int getBasariliYedekSayisi() {
        return basariliYedekSayisi;
    }

    @Override
    public String raporOlustur() {
        return String.format(
                "Servis: %s | Durum: %s | Periyot: %d sn | Toplam Yedek: %d | Son Yedek: %s",
                getName(), isCalisiyor() ? "Aktif" : "Durduruldu",
                aralikMilisaniye / 1000, basariliYedekSayisi, yonetici.getSonYedekZamani()
        );
    }

    @Override
    public String ozetGetir() {
        return getName() + " [" + (isCalisiyor() ? "Aktif" : "Pasif") + "] - Yedek: " + basariliYedekSayisi;
    }

    @Override
    public String csvFormatinaDonustur() {
        return "SERVIS_YEDEK;" + isCalisiyor() + ";" + basariliYedekSayisi + ";" + (aralikMilisaniye / 1000);
    }
}