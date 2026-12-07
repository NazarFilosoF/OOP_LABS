package org;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HotelEtlPipeline {
    private static final Logger log = LoggerFactory.getLogger(HotelEtlPipeline.class);

    private final HotelDao hotelDao;
    private final HotelTransformService transformService;

    public HotelEtlPipeline(HotelDao hotelDao, HotelTransformService transformService) {
        this.hotelDao = hotelDao;
        this.transformService = transformService;
    }

    public EtlResult run(String sourcePath, String sourceFormat) {
        long start = System.currentTimeMillis();
        log.info("Начало ETL-пайплайна");
        log.info("Источник: {}, формат: {}", sourcePath, sourceFormat);

        int extracted = 0;
        int transformed = 0;
        int loaded = 0;

        String dlqFile = "hotel_errors.csv";
        DeadLetterQueue dlq = new DeadLetterQueue(dlqFile, sourcePath);

        try {
            // === EXTRACT ===
            log.info("--- EXTRACT ---");
            DataSourceReader reader = switch (sourceFormat.toUpperCase()) {
                case "CSV" -> new CsvHotelReader();
                case "JSON" -> new JsonHotelReader();
                default -> throw new IllegalArgumentException("Неизвестный формат: " + sourceFormat);
            };
            List<Hotel> raw = reader.read(sourcePath, dlq);
            extracted = raw.size();
            log.info("Извлечено: {} записей", extracted);

            // === TRANSFORM ===
            log.info("--- TRANSFORM ---");
            log.info("Нормализация адресов: {} записей", raw.size());
            for (Hotel h : raw) {
                h.setAddress(transformService.normalizeAddress(h.getAddress()));
            }
            log.info("Нормализовано: {} записей", raw.size());

            List<Hotel> filtered = transformService.filter(raw, dlq);
            transformService.enrich(filtered);
            transformed = filtered.size();
            log.info("Преобразовано: {} записей", transformed);

            // === LOAD ===
            log.info("--- LOAD ---");
            loaded = hotelDao.upsertAll(filtered);
            log.info("Загружено: {} записей", loaded);

        } catch (Exception e) {
            log.error("Критическая ошибка ETL: {}", e.getMessage(), e);
        }

        // === DLQ ===
        log.info("--- DLQ ---");
        log.warn("DLQ сохранён в файл: {}", dlqFile);

        long duration = System.currentTimeMillis() - start;

        // === Результат ===
        log.info("=== Результат ETL ===");
        log.info("Извлечено: {}", extracted);
        log.info("Преобразовано: {}", transformed);
        log.info("Загружено: {}", loaded);
        log.info("Время: {} мс", duration);

        int errors = Math.max(0, extracted - loaded) + countDlqErrors(dlqFile);

        return new EtlResult(extracted, transformed, loaded, errors, duration);
    }

    private int countDlqErrors(String dlqFile) {
        try (var lines = java.nio.file.Files.lines(java.nio.file.Path.of(dlqFile))) {
            return (int) Math.max(0, lines.count() - 1); // минус заголовок
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Печатает статистику по категориям отелей.
     */
    public static void printClassStats(List<Hotel> hotels) {
        Map<String, Integer> stats = new TreeMap<>();
        for (Hotel h : hotels) {
            stats.merge(h.getHotelClass(), 1, Integer::sum);
        }
        log.info("Статистика по классам:");
        stats.forEach((cls, cnt) -> log.info("  {}: {}", cls, cnt));
    }
}