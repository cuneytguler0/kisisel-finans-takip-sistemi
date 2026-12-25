package model;

import java.time.LocalDate;
import java.util.List;

/**
 * Kategori, tarih araligi ve tutar limitine gore filtreleme yapan arayuz.
 */
public interface Filtrelenebilir {
    List<FinansalIslem> kategoriyeGoreFiltrele(String kategori);
    List<FinansalIslem> tariheGoreFiltrele(LocalDate baslangic, LocalDate bitis);
    List<FinansalIslem> limiteGoreFiltrele(double minTutar, double maxTutar);
}