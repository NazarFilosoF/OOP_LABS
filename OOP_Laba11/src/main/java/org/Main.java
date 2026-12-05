package org;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        HotelDao dao = new HotelDao();

        // === Создание таблицы ===
        System.out.println("=== Создание таблицы ===");
        dao.createTable();
        System.out.println();

        // === Вставка 10 отелей ===
        System.out.println("=== Вставка отелей ===");
        List<Hotel> sample = List.of(
                new Hotel(0, "Grand Hotel", "Москва", 5, 250, 4.7, "+7-495-111-22-33"),
                new Hotel(0, "Royal Inn", "Санкт-Петербург", 4, 120, 4.3, "+7-812-222-33-44"),
                new Hotel(0, "Park Resort", "Сочи", 5, 300, 4.8, "+7-862-333-44-55"),
                new Hotel(0, "Sunset Lodge", "Казань", 3, 80, 3.9, "+7-843-444-55-66"),
                new Hotel(0, "Golden Plaza", "Москва", 4, 150, 4.1, "+7-495-555-66-77"),
                new Hotel(0, "Crystal Suites", "Екатеринбург", 4, 110, 4.2, "+7-343-666-77-88"),
                new Hotel(0, "Azure Palace", "Москва", 5, 200, 4.6, "+7-495-777-88-99"),
                new Hotel(0, "Emerald Inn", "Новосибирск", 3, 90, 3.8, "+7-383-888-99-00"),
                new Hotel(0, "Diamond Resort", "Сочи", 5, 280, 4.9, "+7-862-999-00-11"),
                new Hotel(0, "Silver Lodge", "Калининград", 4, 100, 4.4, "+7-401-000-11-22")
        );
        sample.forEach(dao::save);
        System.out.println("10 отелей сохранено");
        System.out.println();

        // === Поиск по ID ===
        System.out.println("=== Поиск по ID ===");
        Hotel byId = dao.findById(1);
        System.out.println("Найден отель: " + byId);
        System.out.println();

        // === Поиск по городу ===
        System.out.println("=== Поиск по городу ===");
        List<Hotel> moscow = dao.findByCity("Москва");
        System.out.println("Найдено " + moscow.size() + " отеля в городе 'Москва'");
        moscow.forEach(h -> System.out.println("  " + h.getName() + " (" + h.getStars() + "★)"));
        System.out.println();

        // === Обновление рейтинга ===
        System.out.println("=== Обновление рейтинга ===");
        Hotel before = dao.findById(1);
        double oldRating = before.getRating();
        dao.updateRating(1, 4.9);
        System.out.printf("Рейтинг отеля id=1: %.1f → 4.9%n", oldRating);
        System.out.println();

        // === Удаление по ID ===
        System.out.println("=== Удаление по ID ===");
        dao.deleteById(2);
        System.out.println();

        // === Все отели ===
        System.out.println("=== Все отели ===");
        List<Hotel> all = dao.findAll();
        System.out.println("Всего отелей: " + all.size());
        int i = 1;
        for (Hotel h : all) {
            System.out.printf("%d. %s (%s, %d★, рейтинг %.1f)%n",
                    i++, h.getName(), h.getCity(), h.getStars(), h.getRating());
        }
        System.out.println();

        // === Пакетная вставка 1000 отелей ===
        System.out.println("=== Пакетная вставка 1000 отелей ===");
        List<Hotel> batch = generateHotels(1000);
        long t0 = System.currentTimeMillis();
        dao.batchInsert(batch);
        long t1 = System.currentTimeMillis();
        System.out.println("Вставлено 1000 отелей за " + (t1 - t0) + " мс");
    }

    private static List<Hotel> generateHotels(int count) {
        String[] cities = {"Москва", "Санкт-Петербург", "Казань", "Сочи", "Екатеринбург"};
        String[] prefixes = {"Grand", "Royal", "Park", "Golden", "Silver"};
        Random rnd = new Random(42);
        List<Hotel> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String name = prefixes[rnd.nextInt(prefixes.length)] + " Hotel " + (i + 1);
            String city = cities[rnd.nextInt(cities.length)];
            int stars = 1 + rnd.nextInt(5);
            int rooms = 20 + rnd.nextInt(500);
            double rating = 1.0 + rnd.nextDouble() * 4.0;
            String phone = String.format("+7-%03d-%03d-%02d-%02d",
                    rnd.nextInt(1000), rnd.nextInt(1000), rnd.nextInt(100), rnd.nextInt(100));
            list.add(new Hotel(0, name, city, stars, rooms, rating, phone));
        }
        return list;
    }
}