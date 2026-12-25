BMT-209 NESNE YÖNELİMLİ PROGRAMLAMA DÖNEM PROJESİ
Proje Adı : Kişisel Finans, Varlık ve Bütçe Yönetim Sistemi
Grup      : Mehmet Cüneyt Güler (25181617007) - Yiğit Kaya (25181616025)
Şube      : 2. Şube
Dönem     : 2026-2027 Güz

1. YOUTUBE SUNUM VİDEOSU:

Video Bağlantısı:


2. KULLANILAN TEKNOLOJİLER VE SÜRÜMLER:

- Java SDK         : OpenJDK 27 (Java 17+ uyumludur)
- IDE              : IntelliJ IDEA
- Ek Kütüphane     : OpenJFX (JavaFX Controls 23.0.1 - Bonus Grafik Modülü)
- Sürüm Kontrolü   : Git / GitHub (Bonus)


3. PROJE KLASÖR YAPISI:

- src/app/         : Main (8 maddeli konsol menüsü), GrafikRaporEkrani (JavaFX)
- src/model/       : Hesap -> BankaHesabi -> VadesizHesap / KrediKartiHesabi,
                     NakitKasa, FinansalIslem -> Gelir / Gider -> SabitGider,
                     Raporlanabilir, Filtrelenebilir, IslemTipi, Kategori
- src/service/     : FinansYoneticisi (Singleton), FinansDeposu<T> (Generic),
                     IslemKarsilastirici, PaketIciYardimci (package-private)
- src/thread/      : OtomatikYedeklemeThread (extends Thread),
                     ButceDenetleyiciTask (implements Runnable)
- src/util/        : DosyaYoneticisi, FormatVeTarihYardimcisi, GirdiYardimcisi
- src/exception/   : YetersizBakiyeException (checked), GecersizIslemException (unchecked)
- data/            : hesaplar.csv, islemler.csv, yedek_islemler.csv (göreli yollar)


4. INTELLIJ IDEA ÜZERİNDEN ÇALIŞTIRMA ADIMLARI

1. Projeyi IntelliJ IDEA ile açın (JDK 17+ / OpenJDK 27 seçili olmalıdır).
2. JavaFX kütüphanesini ekleyin:
   File -> Project Structure -> Libraries -> (+) -> From Maven...
   "org.openjfx:javafx-controls:23.0.1" yazıp Transitive dependencies
   işaretliyken OK ile ekleyin.
3. Run/Debug Configurations penceresinden "app.Main" için bir Application
   yapılandırması oluşturun ve VM Options alanına aşağıdaki parametreleri
   ekleyin (OpenJDK 24+ uyarılarını susturmak için):
   --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow
   (Opsiyonel olarak indirilen javafx-*.jar dosyalarını --module-path ile
   verip --add-modules javafx.controls ekleyebilirsiniz.)
4. app.Main sınıfını çalıştırın.


5. KOMUT SATIRINDAN (CLI) DERLEME VE ÇALIŞTIRMA:

Komut satırından çalıştırmak için JavaFX SDK "lib" klasörü yolunu
JAVAFX_LIB değişkenine atayın (ör: C:\javafx-sdk-23\lib).

Windows (PowerShell / CMD):
  mkdir out
  javac -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls -d out src\exception\*.java src\model\*.java src\util\*.java src\service\*.java src\thread\*.java src\app\*.java
  java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls --enable-native-access=javafx.graphics,ALL-UNNAMED --sun-misc-unsafe-memory-access=allow -cp out app.Main

Linux / macOS:
  mkdir -p out
  javac -encoding UTF-8 --module-path "$JAVAFX_LIB" --add-modules javafx.controls -d out src/exception/*.java src/model/*.java src/util/*.java src/service/*.java src/thread/*.java src/app/*.java
  java --module-path "$JAVAFX_LIB" --add-modules javafx.controls --enable-native-access=javafx.graphics,ALL-UNNAMED --sun-misc-unsafe-memory-access=allow -cp out app.Main


6. VERİ DOSYALARI VE KALICILIK:

- Program açılışta "data/hesaplar.csv" ve "data/islemler.csv" dosyalarını
  otomatik olarak okur. Dosyalar mevcut değilse örnek veriler üretilir.
- Yapılan her ekleme/silme/güncelleme ve güvenli çıkış (0) sırasında
  veriler dosyaya kaydedilir.
- 6. menüden arka plan servisleri başlatıldığında "data/yedek_islemler.csv"
  dosyası belirlenen periyotta ayrı thread üzerinden güncellenir.
