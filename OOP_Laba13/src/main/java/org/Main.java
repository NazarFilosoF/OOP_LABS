package org;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Main {
    public static void main(String[] args) {
        try {
            // === Генерация тестовых файлов ===
            TestDataGenerator.generateCsv("hotels.csv", 60);
            TestDataGenerator.generateJson("hotels.json", 40);

            // ============================================================
            // EXTRACT
            // ============================================================
            System.out.println("=== EXTRACT ===");

            DataSourceReader csvReader = new CsvHotelReader();
            List<Hotel> allHotels = new ArrayList<>();

            System.out.println("Чтение файла: hotels.csv");
            List<Hotel> fromCsv = csvReader.read("hotels.csv");
            System.out.println("Прочитано: " + fromCsv.size() + " записей\n");
            allHotels.addAll(fromCsv);

            DataSourceReader jsonReader = new JsonHotelReader();
            System.out.println("Чтение файла: hotels.json");
            List<Hotel> fromJson = jsonReader.read("hotels.json");
            System.out.println("Прочитано: " + fromJson.size() + " записей\n");
            allHotels.addAll(fromJson);

            // ============================================================
            // TRANSFORM
            // ============================================================
            System.out.println("=== TRANSFORM ===");
            TransformService transform = new TransformService();

            // 1. Нормализация адресов
            System.out.println("Нормализация адресов:");
            int shown = 0;
            for (Hotel h : allHotels) {
                String original = h.getAddress();
                String normalized = transform.normalizeAddress(original);
                h.setAddress(normalized);
                if (shown < 3) {
                    System.out.printf("  \"%s\" → \"%s\"%n", original, normalized);
                    shown++;
                }
            }
            System.out.println();

            // 2. Фильтрация
            System.out.println("Фильтрация:");
            int[] stats = new int[2];
            List<Hotel> filtered = transform.filterHotels(allHotels, stats);
            System.out.println("  Исключено: " + stats[0] + " отелей (некорректные звёзды)");
            System.out.println("  Исключено: " + stats[1] + " отелей (комнат <= 0)");
            System.out.println();

            // 3. Обогащение
            System.out.println("Обогащение классами:");
            shown = 0;
            for (Hotel h : filtered) {
                transform.enrichHotelClass(h);
                if (shown < 3) {
                    System.out.printf("  \"%s\" (%d★) → \"%s\"%n",
                            h.getName(), h.getStars(), h.getHotelClass());
                    shown++;
                }
            }
            System.out.println();

            // ============================================================
            // LOAD (вывод результата)
            // ============================================================
            System.out.println("Результат: " + filtered.size() + " отелей");

            Map<String, Integer> classStats = new TreeMap<>();
            for (Hotel h : filtered) {
                classStats.merge(h.getHotelClass(), 1, Integer::sum);
            }

            System.out.println("Статистика по классам:");
            classStats.forEach((cls, count) ->
                    System.out.printf("  %s: %d%n", cls, count));

        } catch (Exception e) {
            System.err.println("Критическая ошибка ETL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}