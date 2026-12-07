package org;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class JsonHotelReader implements DataSourceReader {
    private static final Logger log = LoggerFactory.getLogger(JsonHotelReader.class);

    @Override
    public List<Hotel> read(String filePath, DeadLetterQueue dlq) throws Exception {
        log.info("Парсинг JSON-файла: {}", filePath);
        ObjectMapper mapper = new ObjectMapper();
        List<Hotel> hotels = mapper.readValue(new File(filePath), new TypeReference<List<Hotel>>() {});
        log.info("JSON-парсинг завершён: {} отелей", hotels.size());
        return hotels;
    }
}