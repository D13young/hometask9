package task2;

import java.io.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class MainTask2 {
    private static final int NUMBER_COUNT = 1000;
    private static String inputFile;
    private static final String PRIMES_FILE = "primes.txt";
    private static final String FACTORIALS_FILE = "factorials.txt";

    private static CountDownLatch latch = new CountDownLatch(1);
    private static AtomicInteger primeCount = new AtomicInteger(0);
    private static AtomicInteger factorialCount = new AtomicInteger(0);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к файлу: ");
        inputFile = scanner.nextLine();
        scanner.close();

        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(3);

        executor.submit(() -> fillFile());

        executor.submit(() -> findPrimes());

        executor.submit(() -> calculateFactorials());

        executor.shutdown();
        try {
            executor.awaitTermination(60, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();
        
        System.out.println("\nСтатистика:");
        System.out.println("Чисел в файле: " + NUMBER_COUNT);
        System.out.println("Найдено простых чисел: " + primeCount.get());
        System.out.println("Вычислено факториалов: " + factorialCount.get());
        System.out.println("Простые числа записаны в: " + PRIMES_FILE);
        System.out.println("Факториалы записаны в: " + FACTORIALS_FILE);
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
    }

    private static void fillFile() {
        Random rand = new Random();
        try (PrintWriter writer = new PrintWriter(new FileWriter(inputFile))) {
            for (int i = 0; i < NUMBER_COUNT; i++) {
                writer.println(rand.nextInt(21));  
            }
            latch.countDown();
            System.out.println("Файл заполнен: " + NUMBER_COUNT + " чисел.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void findPrimes() {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        List<Integer> primes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             PrintWriter writer = new PrintWriter(new FileWriter(PRIMES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int num = Integer.parseInt(line.trim());
                if (num > 1 && isPrime(num)) {
                    primes.add(num);
                    writer.println(num);
                }
            }
            primeCount.set(primes.size());
            System.out.println("Найдено простых чисел: " + primes.size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void calculateFactorials() {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             PrintWriter writer = new PrintWriter(new FileWriter(FACTORIALS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int num = Integer.parseInt(line.trim());
                long factorial = factorial(num);
                writer.println(num + "! = " + factorial);
                factorialCount.incrementAndGet();
            }
            System.out.println("Факториалы вычислены для всех чисел.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean isPrime(int n) {
        if (n <= 1) return false;
        if (n <= 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (int i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) return false;
        }
        return true;
    }

    private static long factorial(int n) {
        if (n <= 1) return 1;
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
}
