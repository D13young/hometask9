package task4;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;


public class MainTask4 {
    private static String dirPath;
    private static String searchWord;
    private static final String BANNED_WORDS_FILE = "src/task4/banned_words.txt";
    private static final String MERGED_FILE = "merged.txt";
    private static final String CENSORED_FILE = "censored.txt";

    private static CountDownLatch latch = new CountDownLatch(1);
    private static AtomicInteger foundFiles = new AtomicInteger(0);
    private static AtomicInteger censoredWords = new AtomicInteger(0);
    private static Set<String> bannedWords = new HashSet<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к директории: ");
        dirPath = scanner.nextLine();
        System.out.print("Введите слово для поиска: ");
        searchWord = scanner.nextLine();
        scanner.close();

        loadBannedWords();

        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> searchAndMergeFiles());

        executor.submit(() -> censorContent());

        executor.shutdown();
        try {
            executor.awaitTermination(60, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();
        
        System.out.println("\nСтатистика:");
        System.out.println("Найдено файлов с словом '" + searchWord + "': " + foundFiles.get());
        System.out.println("Вырезано запрещенных слов: " + censoredWords.get());
        System.out.println("Объединенный файл: " + MERGED_FILE);
        System.out.println("Очищенный файл: " + CENSORED_FILE);
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
    }

    private static void loadBannedWords() {
        try (BufferedReader reader = new BufferedReader(new FileReader(BANNED_WORDS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                bannedWords.add(line.trim().toLowerCase());
            }
            System.out.println("Загружено запрещенных слов: " + bannedWords.size());
        } catch (IOException e) {
            System.err.println("Не удалось загрузить список запрещенных слов.");
        }
    }

    private static void searchAndMergeFiles() {
        try {
            List<String> results = new ArrayList<>();
            Files.walk(Paths.get(dirPath))
                .filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".txt"))
                .forEach(filePath -> {
                    try (BufferedReader reader = new BufferedReader(new FileReader(filePath.toFile()))) {
                        String line;
                        boolean found = false;
                        while ((line = reader.readLine()) != null) {
                            if (line.toLowerCase().contains(searchWord.toLowerCase())) {
                                found = true;
                                break;
                            }
                        }
                        if (found) {
                            foundFiles.incrementAndGet();
                            results.add("=== " + filePath.getFileName() + " ===");
                            reader.close();
                            try (BufferedReader reader2 = new BufferedReader(new FileReader(filePath.toFile()))) {
                                String contentLine;
                                while ((contentLine = reader2.readLine()) != null) {
                                    results.add(contentLine);
                                }
                            }
                            System.out.println("Найден файл: " + filePath.getFileName());
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });

            try (PrintWriter writer = new PrintWriter(new FileWriter(MERGED_FILE))) {
                for (String line : results) {
                    writer.println(line);
                }
            }
            latch.countDown();
            System.out.println("Поиск завершен, объединено в " + MERGED_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void censorContent() {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(MERGED_FILE));
             PrintWriter writer = new PrintWriter(new FileWriter(CENSORED_FILE))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                StringBuilder processedLine = new StringBuilder();
                String[] words = line.split("\\s+");
                for (int i = 0; i < words.length; i++) {
                    String word = words[i].trim().toLowerCase();
                    if (bannedWords.contains(word)) {
                        censoredWords.incrementAndGet();
                        processedLine.append("***");
                    } else {
                        processedLine.append(words[i]);
                    }
                    if (i < words.length - 1) {
                        processedLine.append(" ");
                    }
                }
                writer.println(processedLine.toString());
            }
            System.out.println("Цензура завершена: " + CENSORED_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
