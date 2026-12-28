package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OzRecord {
    static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private final String name;
    private final String zel;
    private final String tipSnar;
    int rashodPodano;
    int rashodFact;
    private LocalDateTime lastUpdated; // время последней записи

    public OzRecord(String name, String zel, String tipSnar, int rashodPodano, int rashodFact, LocalDateTime lastUpdated) {
        this.name = name;
        this.zel = zel;
        this.tipSnar = tipSnar;
        this.rashodPodano = rashodPodano;
        this.rashodFact = rashodFact;
        this.lastUpdated = lastUpdated;
    }

    // Ключ для поиска совпадений Магазин+Продавец+Товар
    public static String key(String name, String zel, String tipSnar) {
        return name.toLowerCase() + "|" + zel.toLowerCase() + "|" + tipSnar.toLowerCase();
    }

    public String key() {
        return key(name, zel, tipSnar);
    }

    // Суммирование при совпадении ключа
    public void add(int soldPodano, int remaininFactich, LocalDateTime when) {
        this.rashodPodano += soldPodano;
        this.rashodFact += remaininFactich;
        this.lastUpdated = when;
    }

    public int getRashodPodano() {
        return rashodPodano;
    }

    public int getRashodFact() {
        return rashodFact;
    }

    public String getName() {
        return name;
    }

    public String getZel() {
        return zel;
    }

    public String getTipSnar() {
        return tipSnar;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public String getLastUpdatedFormatted() {
        return lastUpdated == null ? "" : lastUpdated.format(FMT);
    }
}
