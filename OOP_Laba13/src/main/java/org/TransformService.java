package org;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransformService {

    // ============================================================
    // НОРМАЛИЗАЦИЯ АДРЕСА
    // ============================================================
    private static final Pattern ADDRESS_PATTERN = Pattern.compile(
            "(?:ул\\.?\\s*)?([А-Яа-яЁёA-Za-z\\-]+)\\s*[, ]\\s*(?:д\\.?\\s*)?(\\d+)\\s*(?:[, ]\\s*(?:кв\\.?\\s*)?(\\d+))?"
    );

    /**
     * Приводит адрес к формату: "ул. Название, д. N, кв. M".
     */
    public String normalizeAddress(String raw) {
        if (raw == null || raw.isBlank()) return "";

        Matcher m = ADDRESS_PATTERN.matcher(raw.trim());
        if (m.find()) {
            String street = capitalize(m.group(1));
            String house = m.group(2);
            String flat = m.group(3);
            if (flat != null) {
                return String.format("ул. %s, д. %s, кв. %s", street, house, flat);
            } else {
                return String.format("ул. %s, д. %s", street, house);
            }
        }
        return raw.trim(); // если не распознали — оставляем как есть
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    // ============================================================
    // ФИЛЬТРАЦИЯ
    // ============================================================
    public List<Hotel> filterHotels(List<Hotel> hotels, int[] stats) {
        List<Hotel> result = new ArrayList<>();
        int excludedStars = 0;
        int excludedRooms = 0;

        for (Hotel h : hotels) {
            if (h.getStars() < 1 || h.getStars() > 5) {
                excludedStars++;
                continue;
            }
            if (h.getRoomsCount() <= 0) {
                excludedRooms++;
                continue;
            }
            result.add(h);
        }

        stats[0] = excludedStars;
        stats[1] = excludedRooms;
        return result;
    }

    // ============================================================
    // ОБОГАЩЕНИЕ: КЛАСС ОТЕЛЯ
    // ============================================================
    public void enrichHotelClass(Hotel h) {
        String cls = switch (h.getStars()) {
            case 5 -> "Люкс";
            case 4 -> "Бизнес";
            case 3 -> "Комфорт";
            case 2 -> "Эконом";
            case 1 -> "Хостел";
            default -> "Неизвестно";
        };
        h.setHotelClass(cls);
    }
}
