package org;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HotelTransformService {
    private static final Logger log = LoggerFactory.getLogger(HotelTransformService.class);

    private static final Pattern ADDRESS_PATTERN = Pattern.compile(
            "(?:ул\\.?\\s*)?([А-Яа-яЁёA-Za-z\\-]+)\\s*[, ]\\s*(?:д\\.?\\s*)?(\\d+)\\s*(?:[, ]\\s*(?:кв\\.?\\s*)?(\\d+))?"
    );

    public String normalizeAddress(String raw) {
        if (raw == null || raw.isBlank()) return "";
        Matcher m = ADDRESS_PATTERN.matcher(raw.trim());
        if (m.find()) {
            String street = m.group(1).substring(0, 1).toUpperCase() + m.group(1).substring(1).toLowerCase();
            String house = m.group(2);
            String flat = m.group(3);
            if (flat != null) return String.format("ул. %s, д. %s, кв. %s", street, house, flat);
            return String.format("ул. %s, д. %s", street, house);
        }
        return raw.trim();
    }

    public List<Hotel> filter(List<Hotel> hotels, DeadLetterQueue dlq) {
        log.info("Фильтрация: {} записей", hotels.size());
        List<Hotel> result = new ArrayList<>();
        int excluded = 0;

        for (Hotel h : hotels) {
            if (h.getStars() < 1 || h.getStars() > 5) {
                excluded++;
                dlq.add(h.getHotelCode(), "Некорректные звёзды: " + h.getStars());
                continue;
            }
            if (h.getRoomsCount() <= 0) {
                excluded++;
                dlq.add(h.getHotelCode(), "Комнат <= 0: " + h.getRoomsCount());
                continue;
            }
            result.add(h);
        }
        if (excluded > 0) {
            log.warn("Исключено: {} отелей", excluded);
        }
        log.info("Осталось: {} записей", result.size());
        return result;
    }

    public void enrich(List<Hotel> hotels) {
        log.info("Обогащение классами: {} записей", hotels.size());
        for (Hotel h : hotels) {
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
        log.info("Обогащено: {} записей", hotels.size());
    }
}
