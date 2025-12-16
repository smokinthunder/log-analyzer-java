import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class LogAnalyzer {

    // 1. COLLECTIONS: Storing error counts (ErrorType -> Count)
    // We use ConcurrentHashMap because multiple threads will write to it at once.
    private static final Map<String, Integer> errorCounts = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("--- Starting Log Analyzer (Java Core / Multithreading) ---");

        // Create a dummy log file first so the code has something to read
        String filename = "server_logs.txt";
        createDummyLogFile(filename);

        // 2. MULTITHREADING: Using a Thread Pool to process tasks
        // This simulates processing data in parallel (faster than one by one)
        ExecutorService executor = Executors.newFixedThreadPool(4);

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            // 3. FILE I/O: Reading the file line by line
            while ((line = reader.readLine()) != null) {
                final String logLine = line;
                
                // Submit a task to the thread pool for every line
                executor.submit(() -> processLogLine(logLine));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Shut down threads and wait for them to finish
        executor.shutdown();
        try {
            // Wait up to 5 seconds for all tasks to complete
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("Timed out waiting for tasks.");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Print the Final Report
        System.out.println("\n--- Analysis Report ---");
        // Iterating over the Collection to print results
        for (Map.Entry<String, Integer> entry : errorCounts.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        
        System.out.println("--- End of Processing ---");
    }

    // The Logic run by the threads
    private static void processLogLine(String line) {
        // Simulate some "heavy" processing work
        try { Thread.sleep(10); } catch (InterruptedException e) {}

        if (line.contains("ERROR")) {
            // Update the map safely
            errorCounts.merge("TOTAL ERRORS", 1, Integer::sum);
            
            if (line.contains("Database")) {
                errorCounts.merge("DB_CONNECTION_FAIL", 1, Integer::sum);
            } else if (line.contains("Timeout")) {
                errorCounts.merge("TIMEOUT_ERRORS", 1, Integer::sum);
            }
        }
    }

    // Helper to generate a file for us to read (Mock Data)
    private static void createDummyLogFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("2025-01-01 10:00:00 [INFO] User logged in\n");
            writer.write("2025-01-01 10:00:01 [ERROR] Database connection lost\n");
            writer.write("2025-01-01 10:00:02 [INFO] Data saved\n");
            writer.write("2025-01-01 10:00:03 [ERROR] Request Timeout\n");
            writer.write("2025-01-01 10:00:04 [ERROR] Database connection lost\n");
            System.out.println("Generated dummy log file: " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}