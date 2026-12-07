package org;

import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CsvHotelReader implements DataSourceReader {
    private static final Logger log = LoggerFactory.getLogger(CsvHotelReader.class);

    @Override
    public List<Hotel> read(String filePath, DeadLetterQueue dlq) throws Exception {
        log.info("Парсинг CSV-файла: {}", filePath);
        List<Hotel> hotels = new ArrayList<>();
        int errorCount = 0;

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] header = reader.readNext(); // заголовок
            if (header == null) return hotels;

            String[] line;
            int lineNum = 2;
            while ((line = reader.readNext()) != null) {
                String rawLine = String.join(",", line);
                try {
                    if (line.length < 8) {
                        throw new IllegalArgumentException("Ожидалось 8 колонок, получено " + line.length);
                    }
                    // Формат: id, name, city, address, stars, rooms_count, rating, hotel_code
                    long id = Long.parseLong(line[0].trim());
                    String name = line[1].trim();
                    String city = line[2].trim();
                    String address = line[3].trim();
                    int stars = Integer.parseInt(line[4].trim());
                    int rooms = Integer.parseInt(line[5].trim());
                    // Заменяем запятую на точку для рейтинга
                    double rating = Double.parseDouble(line[6].trim().replace(",", "."));
                    String code = line[7].trim();

                    hotels.add(new Hotel(id, name, city, address, stars, rooms, rating, code));
                } catch (Exception e) {
                    errorCount++;
                    log.warn("Ошибка в строке {}: {}", lineNum, e.getMessage());
                    dlq.add(rawLine, e.getMessage());
                }
                lineNum++;
            }
        }

        log.info("CSV-парсинг завершён: {} отелей, ошибок: {}", hotels.size(), errorCount);
        return hotels;
    }
}