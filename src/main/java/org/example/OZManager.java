package org.example;

import java.time.LocalDateTime;

public class OZManager {
    private String text;

    private OzRecord oz;

    public OZManager(String text) {
        this.text = text;
    }

    public OzRecord getOZ(String text) {
        String[] mas = text.trim().split("\\s+");
        Integer[] masRash = getRashod(mas[4]);
        return new OzRecord(mas[1], mas[2], mas[3], masRash[0], masRash[1], LocalDateTime.now());
    }

    public Integer[] getRashod(String str) {
        String[] mas = str.split("[/\\\\]");
        return new Integer[]{Integer.valueOf(mas[0]), Integer.valueOf(mas[1])};
    }
}
