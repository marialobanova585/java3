import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionLog {
    private final List<String> records = new ArrayList<>();

    public synchronized void add(String message) {
        records.add(LocalDateTime.now() + " | " + Thread.currentThread().getName() + " | " + message);
    }

    public synchronized int size() {
        return records.size();
    }

    public synchronized void saveToFile(String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            for (String record : records) {
                writer.println(record);
            }
        } catch (IOException e) {
            System.out.println("Ошибка записи журнала: " + e.getMessage());
        }
    }

    public synchronized void printLast(int count) {
        int start = Math.max(0, records.size() - count);
        for (int i = start; i < records.size(); i++) {
            System.out.println(records.get(i));
        }
    }
}