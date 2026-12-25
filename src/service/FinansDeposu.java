package service;

import model.FinansalIslem;
import model.Raporlanabilir;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * FinansalIslem ve alt siniflarini saklayan sinirli tur parametreli Generic depo sinifi.
 *
 * @param <T> FinansalIslem sinifindan tureyen islem turu
 */
public class FinansDeposu<T extends FinansalIslem> {
    private final List<T> kayitlar;

    public FinansDeposu() {
        this.kayitlar = new ArrayList<>();
    }

    public synchronized void ekle(T kayit) {
        if (kayit != null) {
            kayitlar.add(kayit);
        }
    }

    public synchronized boolean sil(T kayit) {
        return kayitlar.remove(kayit);
    }

    public synchronized boolean idIleSil(long islemId) {
        for (int i = 0; i < kayitlar.size(); i++) {
            if (kayitlar.get(i).getIslemId() == islemId) {
                kayitlar.remove(i);
                return true;
            }
        }
        return false;
    }

    public synchronized boolean guncelle(int indeks, T yeniKayit) {
        if (indeks < 0 || indeks >= kayitlar.size() || yeniKayit == null) {
            return false;
        }
        kayitlar.set(indeks, yeniKayit);
        return true;
    }

    public synchronized T idIleBul(long islemId) {
        for (T kayit : kayitlar) {
            if (kayit.getIslemId() == islemId) {
                return kayit;
            }
        }
        return null;
    }

    public synchronized int indeksBul(T kayit) {
        return kayitlar.indexOf(kayit);
    }

    public synchronized boolean icermekteMi(T kayit) {
        return kayitlar.contains(kayit);
    }

    public synchronized List<T> tumunuGetir() {
        return new ArrayList<>(kayitlar);
    }

    public synchronized void temizle() {
        kayitlar.clear();
    }

    public synchronized int boyut() {
        return kayitlar.size();
    }

    /**
     * Generic metot #1: Raporlanabilir nesne listesinden rapor metinleri listesi uretir.
     */
    public static <E extends Raporlanabilir> List<String> raporMetinleriUret(List<E> liste) {
        List<String> raporlar = new ArrayList<>();
        if (liste == null) {
            return raporlar;
        }
        for (E eleman : liste) {
            raporlar.add(eleman.raporOlustur());
        }
        return raporlar;
    }

    /**
     * Generic metot #2: Herhangi bir listeden son N elemani dondurur.
     */
    public static <E> List<E> sonKayitlariGetir(List<E> liste, int adet) {
        if (liste == null || liste.isEmpty() || adet <= 0) {
            return Collections.emptyList();
        }
        int baslangic = Math.max(0, liste.size() - adet);
        return new ArrayList<>(liste.subList(baslangic, liste.size()));
    }

    /**
     * Upper-bounded wildcard (? extends Number) ile sayisal listelerin toplamini hesaplar.
     */
    public static double sayilariTopla(List<? extends Number> sayilar) {
        double toplam = 0.0;
        if (sayilar == null) {
            return toplam;
        }
        for (Number sayi : sayilar) {
            if (sayi != null) {
                toplam += sayi.doubleValue();
            }
        }
        return toplam;
    }

    /**
     * Unbounded wildcard (?) ile herhangi bir listenin eleman sayisini dondurur.
     */
    public static int listeElemanSayisi(List<?> liste) {
        return liste == null ? 0 : liste.size();
    }
}