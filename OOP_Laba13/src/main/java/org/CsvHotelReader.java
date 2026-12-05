package org;

import com.opencsv.CSVReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CsvHotelReader implements DataSourceReader {
    @Override
    public List<Hotel> read(String filePath) throws Exception {
        List<Hotel> hotels = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] header = reader.readNext(); // пропускаем заголовок
            if (header == null) return hotels;

            String[] line;
            int lineNum = 2;
            while ((line = reader.readNext()) != null) {
                try {
                    String ratingStr = line[6].trim().replace(",", "."); // Меняем запятую на точку
                    Double rating = Double.parseDouble(ratingStr);
                    Hotel h = new Hotel(
                            Long.parseLong(line[0].trim()),
                            line[1].trim(),
                            line[2].trim(),
                            line[3].trim(),
                            Integer.parseInt(line[4].trim()),
                            Integer.parseInt(line[5].trim()),
                            rating
                    );
                    hotels.add(h);
                } catch (Exception e) {
                    System.err.printf("  [CSV] Ошибка в строке %d: %s%n", lineNum, e.getMessage());
                }
                lineNum++;
            }
        }
        return hotels;
    }
}
