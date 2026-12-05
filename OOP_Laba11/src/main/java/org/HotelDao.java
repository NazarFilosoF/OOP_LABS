package org;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HotelDao {

    /** Создание таблицы (если не существует). */
    public void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS hotels (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    city VARCHAR(255) NOT NULL,
                    stars INTEGER NOT NULL CHECK (stars BETWEEN 1 AND 5),
                    rooms_count INTEGER NOT NULL,
                    rating NUMERIC(2,1) NOT NULL CHECK (rating BETWEEN 1.0 AND 5.0),
                    phone VARCHAR(20)
                )
                """;
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Таблица hotels создана");
        } catch (SQLException e) {
            System.err.println("Ошибка создания таблицы: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Вставка одного отеля. */
    public Hotel save(Hotel hotel) {
        String sql = """
                INSERT INTO hotels (name, city, stars, rooms_count, rating, phone)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hotel.getName());
            ps.setString(2, hotel.getCity());
            ps.setInt(3, hotel.getStars());
            ps.setInt(4, hotel.getRoomsCount());
            ps.setDouble(5, hotel.getRating());
            ps.setString(6, hotel.getPhone());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    hotel.setId(rs.getLong("id"));
                    System.out.printf("Отель сохранён: id=%d, name='%s'%n",
                            hotel.getId(), hotel.getName());
                }
            }
            return hotel;
        } catch (SQLException e) {
            System.err.println("Ошибка save: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Поиск по ID. */
    public Hotel findById(long id) {
        String sql = "SELECT * FROM hotels WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            System.err.println("Ошибка findById: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Все отели. */
    public List<Hotel> findAll() {
        String sql = "SELECT * FROM hotels ORDER BY id";
        List<Hotel> result = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            System.err.println("Ошибка findAll: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Поиск по городу. */
    public List<Hotel> findByCity(String city) {
        String sql = "SELECT * FROM hotels WHERE city = ? ORDER BY id";
        List<Hotel> result = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, city);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            System.err.println("Ошибка findByCity: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Обновление рейтинга. */
    public void updateRating(long id, double rating) {
        String sql = "UPDATE hotels SET rating = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, rating);
            ps.setLong(2, id);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                System.out.printf("Рейтинг отеля с id=%d обновлён на %.1f%n", id, rating);
            } else {
                System.out.printf("Отель с id=%d не найден%n", id);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка updateRating: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Удаление по ID. */
    public void deleteById(long id) {
        String sql = "DELETE FROM hotels WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            if (deleted > 0) {
                System.out.printf("Отель с id=%d удалён%n", id);
            } else {
                System.out.printf("Отель с id=%d не найден%n", id);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка deleteById: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Пакетная вставка. */
    public void batchInsert(List<Hotel> hotels) {
        String sql = """
                INSERT INTO hotels (name, city, stars, rooms_count, rating, phone)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            for (int i = 0; i < hotels.size(); i++) {
                Hotel h = hotels.get(i);
                ps.setString(1, h.getName());
                ps.setString(2, h.getCity());
                ps.setInt(3, h.getStars());
                ps.setInt(4, h.getRoomsCount());
                ps.setDouble(5, h.getRating());
                ps.setString(6, h.getPhone());
                ps.addBatch();

                if ((i + 1) % 500 == 0) {
                    ps.executeBatch();
                }
            }
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            System.err.println("Ошибка batchInsert: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /** Маппинг строки ResultSet → Hotel. */
    private Hotel mapRow(ResultSet rs) throws SQLException {
        return new Hotel(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("city"),
                rs.getInt("stars"),
                rs.getInt("rooms_count"),
                rs.getDouble("rating"),
                rs.getString("phone")
        );
    }
}