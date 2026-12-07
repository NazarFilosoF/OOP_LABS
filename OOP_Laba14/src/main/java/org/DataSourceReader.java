package org;
import java.util.List;

public interface DataSourceReader {
    List<Hotel> read(String filePath, DeadLetterQueue dlq) throws Exception;
}