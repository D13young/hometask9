package task3;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class MainTask3 {
    private static AtomicInteger copiedFiles = new AtomicInteger(0);
    private static AtomicInteger copiedDirs = new AtomicInteger(0);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к исходной директории: ");
        Path sourceDir = Paths.get(scanner.nextLine());
        System.out.print("Введите путь к целевой директории: ");
        Path targetDir = Paths.get(scanner.nextLine());
        scanner.close();

        if (!Files.exists(sourceDir)) {
            System.out.println("Исходная директория не существует!");
            return;
        }

        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> copyDirectory(sourceDir, targetDir));
        executor.shutdown();

        try {
            executor.awaitTermination(60, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();
        
        System.out.println("\nСтатистика копирования:");
        System.out.println("Скопировано файлов: " + copiedFiles.get());
        System.out.println("Скопировано директорий: " + copiedDirs.get());
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
    }

    private static void copyDirectory(Path source, Path target) {
        try {
            Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                    Path targetDir = target.resolve(source.relativize(dir));
                    if (!Files.exists(targetDir)) {
                        Files.createDirectory(targetDir);
                        copiedDirs.incrementAndGet();
                        System.out.println("Создана директория: " + targetDir);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Path targetFile = target.resolve(source.relativize(file));
                    Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                    copiedFiles.incrementAndGet();
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    System.err.println("Не удалось скопировать: " + file);
                    return FileVisitResult.CONTINUE;
                }
            });
            System.out.println("Копирование завершено.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
