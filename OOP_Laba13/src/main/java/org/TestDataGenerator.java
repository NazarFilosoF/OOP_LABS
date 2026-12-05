package org;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TestDataGenerator {

    public static void generateCsv(String path, int count) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"id", "name", "city", "address", "stars", "rooms_count", "rating"});
            Random rnd = new Random(1);
            String[] cities = {"Москва", "Санкт-Петербург", "Казань", "Сочи"};
            for (int i = 1; i <= count; i++) {
                writer.writeNext(new String[]{
                        String.valueOf(i),
                        "Hotel CSV " + i,
                        cities[rnd.nextInt(cities.length)],
                        generateMessyAddress(rnd),
                        String.valueOf(1 + rnd.nextInt(5)), // иногда некорректный
                        String.valueOf(-2 + rnd.nextInt(300)), // иногда <= 0
                        String.format("%.1f", 1.0 + rnd.nextDouble() * 4.0)
                });
            }
        }
    }

    public static void generateJson(String path, int count) throws IOException {
        List<Hotel> hotels = new ArrayList<>();
        Random rnd = new Random(2);
        String[] cities = {"Москва", "Санкт-Петербург", "Казань", "Сочи"};
        for (int i = 1001; i <= 1000 + count; i++) {
            hotels.add(new Hotel(i, "Hotel JSON " + i, cities[rnd.nextInt(cities.length)],
                    generateMessyAddress(rnd),
                    1 + rnd.nextInt(5),
                    10 + rnd.nextInt(200),
                    1.0 + rnd.nextDouble() * 4.0));
        }
        new ObjectMapper().writeValue(new java.io.File(path), hotels);
    }

    /** Генерирует "грязный" адрес в одном из форматов. */
    private static String generateMessyAddress(Random rnd) {
        String street = "Ленина";
        int house = 1 + rnd.nextInt(100);
        int flat = 1 + rnd.nextInt(200);
        switch (rnd.nextInt(4)) {
            case 0: return "ул. " + street + ", д. " + house + ", кв. " + flat; // уже чистый
            case 1: return street + " " + house + " " + flat;                    // без префиксов
            case 2: return "ул." + street + " д." + house;                       // без квартиры
            default: return "  " + street + ",   д." + house + " , кв. " + flat + "  "; // с пробелами
        }
    }
}