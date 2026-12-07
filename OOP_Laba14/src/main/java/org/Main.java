package org;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        // 1. Генерируем CSV на 550 записей (в т.ч. 20 битых)
        String csvPath = "hotels_etl.csv";
        generateCsv(csvPath, 550);

        HotelDao dao = new HotelDao();
        dao.createTableIfNotExists();

        HotelTransformService transform = new HotelTransformService();
        HotelEtlPipeline pipeline = new HotelEtlPipeline(dao, transform);

        // 2. Первый запуск
        log.info("=== Запуск ETL-пайплайна (Первый раз) ===");
        EtlResult result1 = pipeline.run(csvPath, "CSV");
        printResult(result1);

        // 3. Второй запуск (проверка идемпотентности)
        log.info("\n=== Проверка идемпотентности (Второй запуск) ===");
        EtlResult result2 = pipeline.run(csvPath, "CSV");
        printResult(result2);

        // Проверка: количество загруженных должно совпадать
        if (result1.loaded() == result2.loaded()) {
            log.info("Идемпотентность: OK");
        } else {
            log.error("Идемпотентность: FAILED (было {}, стало {})",
                    result1.loaded(), result2.loaded());
        }
    }

    private static void printResult(EtlResult r) {
        log.info("=== Результат ETL ===");
        log.info("Извлечено: {}", r.extracted());
        log.info("Преобразовано: {}", r.transformed());
        log.info("Загружено: {}", r.loaded());
        log.info("Ошибок: {}", r.errors());
        log.info("Время: {} мс", r.durationMs());
    }

    private static void generateCsv(String path, int count) throws IOException {
        try (FileWriter fw = new FileWriter(path)) {
            fw.write("id,name,city,address,stars,rooms_count,rating,hotel_code\n");
            Random rnd = new Random(42);
            String[] cities = {"Москва", "Санкт-Петербург", "Казань", "Сочи", "Екатеринбург"};
            String[] streets = {"Ленина", "Гагарина", "Пушкина", "Советская"};

            for (int i = 1; i <= count; i++) {
                // Каждая 20-я запись — битая
                if (i % 20 == 0) {
                    // битая: звёзды вне диапазона и/или комнат 0
                    fw.write(String.format("%d,\"Broken Hotel %d\",\"Москва\",\"ул. %s, д. %d\",%d,%d,%.1f,%s%n",
                            i, i, streets[rnd.nextInt(streets.length)], rnd.nextInt(100),
                            rnd.nextInt(7), 0, 4.5, "BROKEN-" + i));
                } else {
                    fw.write(String.format("%d,\"Hotel %d\",\"%s\",\"ул. %s, д. %d, кв. %d\",%d,%d,%.1f,%s%n",
                            i, i,
                            cities[rnd.nextInt(cities.length)],
                            streets[rnd.nextInt(streets.length)],
                            rnd.nextInt(200) + 1,
                            rnd.nextInt(300) + 1,
                            1 + rnd.nextInt(5),
                            rnd.nextInt(300) + 10,
                            1.0 + rnd.nextDouble() * 4.0,
                            "H-" + i));
                }
            }
        }
    }
}