package org;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HotelDao {

    // ============================================================
    // 1. ПЕРЕНОС ОТЕЛЕЙ С ПРОВЕРКОЙ КОНФЛИКТА
    // ============================================================
    public boolean transferHotels(String fromCity, String toCity) {
        System.out.println("=== Переназначение отелей ===");

        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false); // Старт транзакции

            // 1. Проверяем, есть ли конфликты по hotel_code
            // (отели, которые мы хотим перенести, и отели, которые уже есть в toCity)
            String checkSql = """
                    SELECT COUNT(*) FROM hotels h1
                    WHERE h1.city = ?
                      AND EXISTS (
                          SELECT 1 FROM hotels h2
                          WHERE h2.city = ?
                            AND h2.hotel_code = h1.hotel_code
                      )
                    """;
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, fromCity);
                ps.setString(2, toCity);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.err.printf("ОШИБКА: Конфликт по hotel_code. В городе '%s' уже есть такие отели. Транзакция отменена.%n", toCity);
                        conn.rollback();
                        return false;
                    }
                }
            }

            // 2. Выполняем обновление
            String updateSql = "UPDATE hotels SET city = ? WHERE city = ?";
            int updatedCount;
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, toCity);
                ps.setString(2, fromCity);
                updatedCount = ps.executeUpdate();
            }

            conn.commit(); // Фиксация транзакции
            System.out.printf("Переназначено отелей: %d%n", updatedCount);
            System.out.println("Транзакция выполнена успешно");
            return true;

        } catch (SQLException e) {
            System.err.println("Ошибка транзакции: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
    // ============================================================
    // 2. ПАКЕТНАЯ ВСТАВКА
    // ============================================================
    public void batchInsert(List<Hotel> hotels) {
        String sql = """
                INSERT INTO hotels (name, city, stars, rooms_count, rating, hotel_code)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DbConnection.getConnection()) {
            conn.setAutoCommit(false); // Одна транзакция для всех

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Hotel h : hotels) {
                    ps.setString(1, h.getName());
                    ps.setString(2, h.getCity());
                    ps.setInt(3, h.getStars());
                    ps.setInt(4, h.getRoomsCount());
                    ps.setDouble(5, h.getRating());
                    ps.setString(6, h.getHotelCode());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка batchInsert: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Построчная вставка (для сравнения)
    public void singleInsert(List<Hotel> hotels) {
        String sql = """
                INSERT INTO hotels (name, city, stars, rooms_count, rating, hotel_code)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Hotel h : hotels) {
                    ps.setString(1, h.getName());
                    ps.setString(2, h.getCity());
                    ps.setInt(3, h.getStars());
                    ps.setInt(4, h.getRoomsCount());
                    ps.setDouble(5, h.getRating());
                    ps.setString(6, h.getHotelCode());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // ============================================================
    // 3. UPSERT (ON CONFLICT)
    // ============================================================
    public void saveOrUpdate(Hotel hotel) {
        String sql = """
                INSERT INTO hotels (name, city, stars, rooms_count, rating, hotel_code)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (hotel_code) DO UPDATE SET
                    name = EXCLUDED.name,
                    city = EXCLUDED.city,
                    stars = EXCLUDED.stars,
                    rooms_count = EXCLUDED.rooms_count,
                    rating = EXCLUDED.rating
                """;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hotel.getName());
            ps.setString(2, hotel.getCity());
            ps.setInt(3, hotel.getStars());
            ps.setInt(4, hotel.getRoomsCount());
            ps.setDouble(5, hotel.getRating());
            ps.setString(6, hotel.getHotelCode());
            ps.executeUpdate();

            System.out.printf("Отель с кодом '%s' обработан (UPSERT)%n", hotel.getHotelCode());
        } catch (SQLException e) {
            System.err.println("Ошибка saveOrUpdate: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // ============================================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ============================================================
    public void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS hotels (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    city VARCHAR(255) NOT NULL,
                    stars INTEGER NOT NULL CHECK (stars BETWEEN 1 AND 5),
                    rooms_count INTEGER NOT NULL,
                    rating NUMERIC(2,1) NOT NULL CHECK (rating BETWEEN 1.0 AND 5.0),
                    hotel_code VARCHAR(20) UNIQUE NOT NULL
                )
                """;
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void clearTable() {
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            // Удаляем все данные и сбрасываем счетчик ID
            stmt.execute("TRUNCATE TABLE hotels RESTART IDENTITY CASCADE");
            System.out.println("База данных успешно очищена (TRUNCATE)");
        } catch (SQLException e) {
            System.err.println("ОШИБКА ОЧИСТКИ: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public long countInCity(String city) {
        String sql = "SELECT COUNT(*) FROM hotels WHERE city = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, city);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}