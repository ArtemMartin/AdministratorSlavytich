package org.example;

import java.time.LocalDateTime;

public class OzParser {

    /** Возвращает запись или null, если сообщение не по формату */
    public static OzRecord parse(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        if (!trimmed.startsWith("ОЗ:")) return null;

        // Берём всё после "ОЗ:" и режем по пробелам (любое количество подряд)
        String body = trimmed.substring(trimmed.indexOf(':') + 1).trim();
        String[] parts = body.split("\\s+");
        if (parts.length != 4) return null;

        // Последняя часть: Продано\Остаток — режем по слэшу
        String[] amounts = parts[3].split("[/\\\\]");
        if (amounts.length != 2) return null;

        try {
            return new OzRecord(parts[0], parts[1], parts[2],
                    Integer.parseInt(amounts[0]), Integer.parseInt(amounts[1]), LocalDateTime.now());
        } catch (NumberFormatException e) {
            return null; // «Продано» или «Остаток» не число
        }
    }
}

