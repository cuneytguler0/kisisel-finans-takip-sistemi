# Kişisel Finans, Varlık ve Bütçe Yönetim Sistemi

**BMT-209 Nesne Yönelimli Programlama Dönem Projesi**

- **Grup:** Mehmet Cüneyt Güler (25181617007) – Yiğit Kaya (25181616025)
- **Şube:** 2. Şube
- **Dönem:** 2026–2027 Güz

## Kullanılan Teknolojiler ve Sürümler

- **Java SDK:** OpenJDK 27 (Java 17+ uyumlu)
- **IDE:** IntelliJ IDEA
- **Ek Kütüphane:** OpenJFX (`org.openjfx:javafx-controls:23.0.1` — Bonus Grafik Modülü)
- **Sürüm Kontrolü:** Git / GitHub

## Proje Klasör Yapısı

```text
├── src/
│   ├── app/        # Main (8 maddeli konsol menüsü), GrafikRaporEkrani (JavaFX)
│   ├── model/      # Hesap -> BankaHesabi -> VadesizHesap / KrediKartiHesabi,
│   │               # NakitKasa, FinansalIslem -> Gelir / Gider -> SabitGider,
│   │               # Raporlanabilir, Filtrelenebilir, IslemTipi, Kategori
│   ├── service/    # FinansYoneticisi (Singleton), FinansDeposu<T> (Generic),
│   │               # IslemKarsilastirici, PaketIciYardimci (package-private)
│   ├── thread/     # OtomatikYedeklemeThread (extends Thread),
│   │               # ButceDenetleyiciTask (implements Runnable)
│   ├── util/       # DosyaYoneticisi, FormatVeTarihYardimcisi, GirdiYardimcisi
│   └── exception/  # YetersizBakiyeException (checked), GecersizIslemException (unchecked)
├── data/           # hesaplar.csv, islemler.csv (çalışma anında yedek_islemler.csv)
├── README.md
└── README.txt
```

## IntelliJ IDEA Üzerinden Çalıştırma

1. Projeyi IntelliJ IDEA ile açın (**JDK 17+ / OpenJDK 27** seçili olmalıdır).
2. JavaFX kütüphanesini ekleyin:
   - `File` -> `Project Structure` -> `Libraries` -> `+` -> `From Maven...`
   - `org.openjfx:javafx-controls:23.0.1` yazıp **Transitive dependencies** işaretliyken onaylayın.
3. **Run/Debug Configurations** penceresinden `app.Main` için bir **Application** yapılandırması oluşturun ve **VM Options** alanına aşağıdaki parametreleri ekleyin (OpenJDK 24+ uyarılarını susturmak için):
   ```text
   --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow
   ```
   *(Opsiyonel olarak indirilen `javafx-*.jar` dosyalarını `--module-path` ile verip `--add-modules javafx.controls` ekleyebilirsiniz.)*
4. `app.Main` sınıfını çalıştırın.

## Veri Dosyaları ve Kalıcılık

- Program açılışta `data/hesaplar.csv` ve `data/islemler.csv` dosyalarını otomatik olarak okur; dosyalar mevcut değilse örnek veriler üretilir.
- Yapılan her ekleme, silme, güncelleme ve güvenli çıkış (`0`) sırasında veriler dosyaya kaydedilir.
- 6\. menüden arka plan servisleri başlatıldığında `data/yedek_hesaplar.csv` ve `data/yedek_islemler.csv` dosyaları belirlenen periyotta ayrı thread üzerinden güncellenir.
