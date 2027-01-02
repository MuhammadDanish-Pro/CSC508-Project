package io;

import ds.HistoryStack;
import ds.JobQueue;
import model.PrintJob;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Saves and loads records in data/records.txt
// Line format: SECTION|jobId|studentName|fileName|pages|status
// SECTION is QUEUE or HISTORY
public class FileManager {
    private static final Path FILE = Paths.get("data", "records.txt");
    private static final String QUEUE = "QUEUE";
    private static final String HISTORY = "HISTORY";

    public static void loadJobs(JobQueue queue) {
        queue.clear();
        // File order is front to rear
        for (PrintJob job : readSection(QUEUE)) {
            queue.enqueue(job);
        }
    }

    public static void loadHistory(HistoryStack stack) {
        stack.clear();
        // File order is top to bottom, so push from the bottom up
        List<PrintJob> jobs = readSection(HISTORY);
        for (int i = jobs.size() - 1; i >= 0; i--) {
            stack.push(jobs.get(i));
        }
    }

    public static void saveJobs(JobQueue queue) {
        writeSection(QUEUE, queue.toList());
    }

    public static void saveHistory(HistoryStack stack) {
        writeSection(HISTORY, stack.toList());
    }

    private static List<String> readLines() throws IOException {
        if (!Files.exists(FILE)) {
            return new ArrayList<>();
        }
        return Files.readAllLines(FILE, StandardCharsets.UTF_8);
    }

    private static List<PrintJob> readSection(String section) {
        List<PrintJob> jobs = new ArrayList<>();
        try {
            for (String line : readLines()) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length != 6 || !parts[0].equals(section)) {
                    continue;
                }
                try {
                    int pages = Integer.parseInt(parts[4].trim());
                    jobs.add(new PrintJob(parts[1], parts[2], parts[3], pages, parts[5]));
                } catch (NumberFormatException e) {
                    System.err.println("Skipped bad line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load records: " + e.getMessage());
        }
        return jobs;
    }

    // Replaces one section and keeps the other section unchanged
    private static void writeSection(String section, List<Object> items) {
        try {
            List<String> lines = new ArrayList<>();
            for (String line : readLines()) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (!line.startsWith(section + "|")) {
                    lines.add(line);
                }
            }
            for (Object item : items) {
                if (!(item instanceof PrintJob)) {
                    continue;
                }
                PrintJob job = (PrintJob) item;
                lines.add(String.join("|",
                        section,
                        clean(job.getJobId()),
                        clean(job.getStudentName()),
                        clean(job.getFileName()),
                        String.valueOf(job.getPages()),
                        clean(job.getStatus())));
            }
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not save records: " + e.getMessage());
        }
    }

    // "|" separates the fields, so it cannot appear inside one
    private static String clean(String text) {
        return text == null ? "" : text.replace('|', '/');
    }
}
