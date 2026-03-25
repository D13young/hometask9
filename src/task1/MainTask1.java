package task1;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainTask1 {
    private static final int ARRAY_SIZE = 1000;
    private static int[] array = new int[ARRAY_SIZE];

    private static CountDownLatch latch = new CountDownLatch(1);
    private static long sum = 0;
    private static double average = 0;

    public static void main(String[] args) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(3);

        executor.submit(() -> {
            Random rand = new Random();
            for (int i = 0; i < ARRAY_SIZE; i++) {
                array[i] = rand.nextInt(1001);
            }
            latch.countDown();
            System.out.println("Массив заполнен.");
        });

        executor.submit(() -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            long localSum = 0;
            for (int num : array) {
                localSum += num;
            }
            sum = localSum;
            System.out.println("Сумма рассчитана: " + sum);
        });

        executor.submit(() -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            long localSum = 0;
            for (int num : array) {
                localSum += num;
            }
            average = (double) localSum / ARRAY_SIZE;
            System.out.println("Среднее рассчитано: " + average);
        });

        executor.shutdown();
        while (!executor.awaitTermination(1, java.util.concurrent.TimeUnit.SECONDS)) {}

        long endTime = System.currentTimeMillis();
        System.out.println("\nРезультаты:");
        System.out.println("Размер массива: " + ARRAY_SIZE);
        System.out.println("Сумма: " + sum);
        System.out.println("Среднее: " + String.format("%.2f", average));
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");

        Thread.currentThread().interrupt();
    }
}
