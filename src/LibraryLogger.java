package librarymonitor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LibraryLogger {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public void logBatch(String level, String... messages) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        for (String msg : messages) {
            System.out.printf("[%s] [%s] %s%n", timestamp, level.toUpperCase(), msg);
        }
    }

    public static void printLine(Object obj) {
        System.out.println(obj);
    }
}