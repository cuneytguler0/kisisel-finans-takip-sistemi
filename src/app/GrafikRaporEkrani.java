package app;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.FinansYoneticisi;
import util.FormatVeTarihYardimcisi;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * Harcama dagilimini PieChart ve aylik harcamalari BarChart ile gorsellestiren
 * JavaFX grafik raporu ekrani (Bonus Modulu)
 */
public class GrafikRaporEkrani {
    private static volatile boolean fxBaslatildi = false;
    private static Stage aktifPencere = null;

    private static final String KOYU_TEMA_CSS =
            ".chart-title { -fx-text-fill: #f1f5f9; -fx-font-size: 15px; -fx-font-weight: bold; }\n"
                    + ".chart-pie-label { -fx-fill: #f1f5f9; -fx-font-size: 12px; -fx-font-weight: bold; }\n"
                    + ".chart-pie-label-line { -fx-stroke: #94a3b8; -fx-fill: #94a3b8; }\n"
                    + ".chart-legend { -fx-background-color: #181a20; -fx-background-radius: 6; -fx-padding: 6 12 6 12; }\n"
                    + ".chart-legend-item { -fx-text-fill: #e2e8f0; -fx-font-size: 12px; }\n"
                    + ".axis { -fx-tick-label-fill: #cbd5e1; }\n"
                    + ".axis-label { -fx-text-fill: #e2e8f0; -fx-font-size: 12px; -fx-font-weight: bold; }\n"
                    + ".axis-tick-mark, .axis-minor-tick-mark { -fx-stroke: #64748b; }\n"
                    + ".chart-plot-background { -fx-background-color: #181a20; }\n"
                    + ".chart-vertical-grid-lines, .chart-horizontal-grid-lines { -fx-stroke: #334155; }\n"
                    + ".default-color0.chart-bar { -fx-bar-fill: #38bdf8; }\n";

    /**
     * JavaFX grafik penceresini guvenli sekilde baslatir veya yeni verilerle tekrar acar.
     */
    public static void goster(FinansYoneticisi yonetici) {
        if (!fxBaslatildi) {
            try {
                Platform.setImplicitExit(false);
                Platform.startup(() -> pencereyiAc(yonetici));
                fxBaslatildi = true;
            } catch (IllegalStateException e) {
                fxBaslatildi = true;
                Platform.runLater(() -> pencereyiAc(yonetici));
            }
        } else {
            Platform.runLater(() -> pencereyiAc(yonetici));
        }
    }

    /**
     * Konsol uygulamasindan cikilirken JavaFX motorunu temiz sekilde kapatir.
     */
    public static void kapat() {
        if (fxBaslatildi) {
            Platform.exit();
            fxBaslatildi = false;
            aktifPencere = null;
        }
    }

    private static void pencereyiAc(FinansYoneticisi yonetici) {
        if (aktifPencere != null && aktifPencere.isShowing()) {
            aktifPencere.close();
        }
        Stage stage = new Stage();
        aktifPencere = stage;
        stage.setTitle("Kisisel Finans - Grafiksel Harcama Raporu (JavaFX)");

        BorderPane kok = new BorderPane();
        kok.setPadding(new Insets(18));
        kok.setStyle("-fx-background-color: #181a20;");

        // --- Ust Ozet Paneli ---
        Label baslik = new Label("Kisisel Finans ve Butce Analiz Paneli");
        baslik.setStyle("-fx-text-fill: #f0f4f8; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label altBaslik = new Label("Guncelleme: " + FormatVeTarihYardimcisi.simdikiZamanDamgasi());
        altBaslik.setStyle("-fx-text-fill: #9aa5b1; -fx-font-size: 12px;");

        HBox kartlar = new HBox(14,
                ozetKartiOlustur("Toplam Net Varlik",
                        FormatVeTarihYardimcisi.paraFormatla(yonetici.toplamNetVarlikHesapla(), 'T'), "#38bdf8"),
                ozetKartiOlustur("Toplam Gelir",
                        FormatVeTarihYardimcisi.paraFormatla(yonetici.toplamGelirHesapla(), 'T'), "#4ade80"),
                ozetKartiOlustur("Toplam Gider",
                        FormatVeTarihYardimcisi.paraFormatla(yonetici.toplamGiderHesapla(), 'T'), "#f87171")
        );
        kartlar.setAlignment(Pos.CENTER);

        VBox ustAlan = new VBox(8, baslik, altBaslik, kartlar);
        ustAlan.setAlignment(Pos.CENTER);
        ustAlan.setPadding(new Insets(0, 0, 14, 0));
        kok.setTop(ustAlan);

        // --- Sol Grafik: Kategori Pasta Grafigi (PieChart) ---
        ObservableList<PieChart.Data> pastaVerisi = FXCollections.observableArrayList();
        Map<String, Double> kategoriToplamlari = yonetici.kategoriToplamlariniHesapla();
        if (kategoriToplamlari.isEmpty()) {
            pastaVerisi.add(new PieChart.Data("Gider Kaydi Yok", 1.0));
        } else {
            for (Map.Entry<String, Double> giris : kategoriToplamlari.entrySet()) {
                if (giris.getValue() > 0) {
                    String etiket = String.format("%s (%.0f TL)", giris.getKey(), giris.getValue());
                    pastaVerisi.add(new PieChart.Data(etiket, giris.getValue()));
                }
            }
        }
        PieChart pieChart = new PieChart(pastaVerisi);
        pieChart.setTitle("Kategoriye Gore Harcama Dagilimi");
        pieChart.setLegendVisible(true);
        pieChart.setLabelsVisible(true);
        pieChart.setStyle("-fx-background-color: #22252e; -fx-background-radius: 10;");

        // --- Sag Grafik: Aylik Harcama Cubuk Grafigi (BarChart) ---
        CategoryAxis xEkseni = new CategoryAxis();
        xEkseni.setLabel("Aylar");
        NumberAxis yEkseni = new NumberAxis();
        yEkseni.setLabel("Tutar (TL)");

        BarChart<String, Number> barChart = new BarChart<>(xEkseni, yEkseni);
        barChart.setTitle("Aylik Toplam Harcama Grafigi (" + yonetici.getAktifMatrisYili() + ")");
        barChart.setLegendVisible(false);
        barChart.setStyle("-fx-background-color: #22252e; -fx-background-radius: 10;");

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        seri.setName("Aylik Harcama");
        double[] aylikToplamlar = yonetici.aylikToplamHarcamalariGetir();
        for (int ay = 0; ay < FinansYoneticisi.AY_ADLARI.length; ay++) {
            String kisaAy = FinansYoneticisi.AY_ADLARI[ay].substring(0, 3);
            seri.getData().add(new XYChart.Data<>(kisaAy, aylikToplamlar[ay]));
        }
        barChart.getData().add(seri);

        HBox grafikAlani = new HBox(16, pieChart, barChart);
        HBox.setHgrow(pieChart, Priority.ALWAYS);
        HBox.setHgrow(barChart, Priority.ALWAYS);
        kok.setCenter(grafikAlani);

        // --- Alt Panel: Kapat Butonu ---
        Button kapatButonu = new Button("Pencereyi Kapat ve Konsola Don");
        kapatButonu.setStyle(
                "-fx-background-color: #3b82f6; -fx-text-fill: white; "
                        + "-fx-font-weight: bold; -fx-padding: 8 20 8 20; -fx-background-radius: 6;"
        );
        kapatButonu.setOnAction(e -> stage.close());

        HBox altAlan = new HBox(kapatButonu);
        altAlan.setAlignment(Pos.CENTER_RIGHT);
        altAlan.setPadding(new Insets(14, 0, 0, 0));
        kok.setBottom(altAlan);

        Scene sahne = new Scene(kok, 1080, 620);
        String base64Css = Base64.getEncoder().encodeToString(KOYU_TEMA_CSS.getBytes(StandardCharsets.UTF_8));
        sahne.getStylesheets().add("data:text/css;base64," + base64Css);

        stage.setScene(sahne);
        stage.show();
        stage.toFront();
    }

    private static VBox ozetKartiOlustur(String etiketMetni, String degerMetni, String vurguRengi) {
        Label etiket = new Label(etiketMetni);
        etiket.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");

        Label deger = new Label(degerMetni);
        deger.setStyle("-fx-text-fill: " + vurguRengi + "; -fx-font-size: 18px; -fx-font-weight: bold;");

        VBox kart = new VBox(4, etiket, deger);
        kart.setAlignment(Pos.CENTER);
        kart.setPadding(new Insets(10, 22, 10, 22));
        kart.setStyle("-fx-background-color: #22252e; -fx-background-radius: 8;");
        return kart;
    }
}
