package org;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DeadLetterQueue {
    private static final Logger log = LoggerFactory.getLogger(DeadLetterQueue.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String filePath;
    private final String source;

    public DeadLetterQueue(String filePath, String source) {
        this.filePath = filePath;
        this.source = source;
        initFile();
    }

    private void initFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            writer.write("timestamp,source,line,error_message");
            writer.newLine();
        } catch (IOException e) {
            log.error("Не удалось инициализировать DLQ-файл: {}", e.getMessage());
        }
    }

    public synchronized void add(String line, String errorMessage) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String safeLine = line.replace("\"", "\"\"").replace("\n", " ").replace("\r", "");
        String safeMsg = errorMessage.replace("\"", "\"\"").replace("\n", " ").replace("\r", "");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(String.format("%s,\"%s\",\"%s\",\"%s\"",
                    timestamp, source, safeLine, safeMsg));
            writer.newLine();
        } catch (IOException e) {
            log.error("Ошибка записи в DLQ: {}", e.getMessage());
        }
    }

    public void addAll(List<String> lines, List<String> errors) {
        for (int i = 0; i < lines.size(); i++) {
            add(lines.get(i), errors.get(i));
        }
    }
}