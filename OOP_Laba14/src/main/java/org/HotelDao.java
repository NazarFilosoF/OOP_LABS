package org;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.List;

public class HotelDao {
    private static final Logger log = LoggerFactory.getLogger(HotelDao.class);

    private static final String UPSERT_SQL = """
            INSERT INTO hotels (name, city, address, stars, rooms_count, rating, hotel_code)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (hotel_code) DO UPDATE SET
                name = EXCLUDED.name,
                city = EXCLUDED.city,
                address = EXCLUDED.address,
                stars = EXCLUDED.stars,
                rooms_count = EXCLUDED.rooms_count,
                rating = EXCLUDED.rating
            """;

    public void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS hotels (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    city VARCHAR(255) NOT NULL,
                    address VARCHAR(500),
                    stars INTEGER NOT NULL CHECK (stars BETWEEN 1 AND 5),
                    rooms_count INTEGER NOT NULL,
                    rating NUMERIC(2,1) NOT NULL CHECK (rating BETWEEN 1.0 AND 5.0),
                    hotel_code VARCHAR(50) UNIQUE NOT NULL
                )
                """;
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Таблица hotels проверена/создана");
        } catch (SQLException e) {
            log.error("Ошибка создания таблицы: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public int upsertAll(List<Hotel> hotels) {
        if (hotels.isEmpty()) return 0;

        int loaded = 0;
        try (Connection conn = DbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPSERT_SQL)) {
                for (Hotel h : hotels) {
                    ps.setString(1, h.getName());
                    ps.setString(2, h.getCity());
                    ps.setString(3, h.getAddress());
                    ps.setInt(4, h.getStars());
                    ps.setInt(5, h.getRoomsCount());
                    ps.setDouble(6, h.getRating());
                    ps.setString(7, h.getHotelCode());
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                conn.commit();
                loaded = results.length;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            log.error("Ошибка UPSERT: {}", e.getMessage());
            throw new RuntimeException(e);
        }
        log.info("UPSERT: {} записей", loaded);
        return loaded;
    }
}