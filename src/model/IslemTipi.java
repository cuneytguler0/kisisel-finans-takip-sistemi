package model;

/**
 * Finansal islemlerin yonunu (gelir veya gider) temsil eden Enum yapisi.
 */
public enum IslemTipi {
    GELIR("Gelir", '+'),
    GIDER("Gider", '-');

    private final String gorunenAd;
    private final char isaret;

    IslemTipi(String gorunenAd, char isaret) {
        this.gorunenAd = gorunenAd;
        this.isaret = isaret;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    public char getIsaret() {
        return isaret;
    }
}