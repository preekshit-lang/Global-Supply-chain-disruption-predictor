package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class auditlogger {
    private static final String LOG_FILE = "data/system_audit.log";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static synchronized void log(String category, String details) {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String ts = LocalDateTime.now().format(FMT);
        String entry = "[" + ts + "] [" + category.toUpperCase() + "] " + details;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            writer.write(entry);
            writer.newLine();
        } catch (IOException e) {
            // Keep CLI flow uninterrupted if log write fails
        }
    }

    public static synchronized List<String> readRecentEntries(int limit) {
        ArrayList<String> all = new ArrayList<>();
        File file = new File(LOG_FILE);
        if (!file.exists()) return all;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                all.add(line);
            }
        } catch (IOException e) {
            return all;
        }

        int start = Math.max(0, all.size() - limit);
        return all.subList(start, all.size());
    }
}
