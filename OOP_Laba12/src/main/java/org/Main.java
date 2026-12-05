package org;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        HotelDao dao = new HotelDao();
        dao.createTable();
        dao.clearTable();

        // ============================================================
        // 1. Тест transferHotels
        // ============================================================
        System.out.println("=== Подготовка данных для transferHotels ===");
        List<Hotel> initial = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            initial.add(new Hotel(0, "Moscow Hotel " + i, "Москва", 4, 100, 4.2, "MOW-" + i));
        }
        for (int i = 1; i <= 10; i++) {
            initial.add(new Hotel(0, "SPB Hotel " + i, "Санкт-Петербург", 4, 100, 4.2, "SPB-" + i));
        }
        dao.batchInsert(initial);
        dao.saveOrUpdate(new Hotel(0, "Conflict Hotel", "Санкт-Петербург", 5, 200, 4.8, "MOW-1"));

        System.out.println("Начальное состояние:");
        System.out.println("Москва: " + dao.countInCity("Москва"));
        System.out.println("Санкт-Петербург: " + dao.countInCity("Санкт-Петербург"));
        System.out.println();

        // Провоцируем конфликт
        System.out.println("--- Попытка переноса (ожидается откат из-за конфликта) ---");
        dao.transferHotels("Москва", "Санкт-Петербург");
        System.out.println("После отката:");
        System.out.println("Москва: " + dao.countInCity("Москва"));
        System.out.println("Санкт-Петербург: " + dao.countInCity("Санкт-Петербург"));
        System.out.println();

        // Убираем конфликт и пробуем снова
        System.out.println("--- Удаление конфликта и повторный перенос ---");
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM hotels WHERE city = 'Санкт-Петербург' AND hotel_code = 'MOW-1'")) {
            ps.executeUpdate();
        } catch (Exception e) { throw new RuntimeException(e); }

        dao.transferHotels("Москва", "Санкт-Петербург");
        System.out.println("После успешного переноса:");
        System.out.println("Москва: " + dao.countInCity("Москва"));
        System.out.println("Санкт-Петербург: " + dao.countInCity("Санкт-Петербург"));
        System.out.println();


        // ============================================================
        // 2. Пакетная вставка vs Построчная
        // ============================================================
        System.out.println("=== Пакетная вставка (6000 записей) ===");
        dao.clearTable();
        List<Hotel> batchData = generateHotels(6000);

        long t1 = System.currentTimeMillis();
        dao.singleInsert(batchData);
        long singleTime = System.currentTimeMillis() - t1;
        System.out.println("Построчная вставка: 6000 записей за " + singleTime + " мс");

        dao.clearTable();

        long t2 = System.currentTimeMillis();
        dao.batchInsert(batchData);
        long batchTime = System.currentTimeMillis() - t2;
        System.out.println("Пакетная вставка: 6000 записей за " + batchTime + " мс");

        double batchSpeedup = singleTime / (double) Math.max(batchTime, 1);
        System.out.printf("Ускорение: %.2fx%n%n", batchSpeedup);


        // ============================================================
        // 3. UPSERT
        // ============================================================
        System.out.println("=== UPSERT ===");
        dao.clearTable();
        // Вставим одну книгу для теста обновления
        Hotel existing = new Hotel(0, "Old Name", "Москва", 3, 50, 3.5, "UPS-1");
        dao.saveOrUpdate(existing);

        // Теперь пробуем обновить её (тот же hotel_code)
        Hotel updated = new Hotel(0, "New Name", "Сочи", 5, 200, 4.9, "UPS-1");
        dao.saveOrUpdate(updated);

        // И вставить новую
        Hotel fresh = new Hotel(0, "Fresh Hotel", "Казань", 4, 80, 4.1, "UPS-2");
        dao.saveOrUpdate(fresh);
        System.out.println();


        // ============================================================
        // 4. Сравнение с пулом и без пула (100 запросов)
        // ============================================================
        System.out.println("=== Сравнение производительности (100 запросов) ===");

        // БЕЗ ПУЛА
        long noPoolStart = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM hotels");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rs.getInt(1);
            } catch (Exception e) { throw new RuntimeException(e); }
        }
        long noPoolTime = System.currentTimeMillis() - noPoolStart;
        System.out.println("Без пула: " + noPoolTime + " мс");

        // С ПУЛОМ (HikariCP)
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/postgres");
        config.setUsername("postgres");
        config.setPassword("pass");
        config.setMaximumPoolSize(10);
        DataSource ds = new HikariDataSource(config);

        long poolStart = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            try (Connection conn = ds.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM hotels");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rs.getInt(1);
            } catch (Exception e) { throw new RuntimeException(e); }
        }
        long poolTime = System.currentTimeMillis() - poolStart;
        System.out.println("С пулом (HikariCP): " + poolTime + " мс");

        double poolSpeedup = noPoolTime / (double) Math.max(poolTime, 1);
        System.out.printf("Ускорение: %.2fx%n", poolSpeedup);

        ((HikariDataSource) ds).close();
    }

    private static List<Hotel> generateHotels(int count) {
        String[] cities = {"Москва", "Санкт-Петербург", "Казань", "Сочи", "Екатеринбург"};
        Random rnd = new Random(42);
        List<Hotel> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(new Hotel(0,
                    "Hotel " + i,
                    cities[rnd.nextInt(cities.length)],
                    1 + rnd.nextInt(5),
                    20 + rnd.nextInt(500),
                    1.0 + rnd.nextDouble() * 4.0,
                    "CODE-" + i));
        }
        return list;
    }
}