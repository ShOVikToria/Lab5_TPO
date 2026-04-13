package task1_simulation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Task3Main {
    public static void main(String[] args) throws InterruptedException {
        int numChannels = 2;       // Ті, хто обслуговує
        int queueCapacity = 3;     // Черга
        int totalClients = 1000;

        QueuingSystem system = new QueuingSystem(queueCapacity, totalClients);

        // Пул потоків: Канали + Генератор + 1 СПОСТЕРІГАЧ
        ExecutorService executor = Executors.newFixedThreadPool(numChannels + 2);

        // 1. Запускаємо Спостерігача
        executor.execute(new WatcherTask(system));

        // 2. Запускаємо тих, хто обслуговує
        for (int i = 0; i < numChannels; i++) {
            executor.execute(new ChannelTask(system));
        }

        // 3. Запускаємо генератор тих, кого обслуговують
        executor.execute(new GeneratorTask(system, totalClients));

        // Даємо системі попрацювати 3.5 секунди
        Thread.sleep(35000);

        // Зупиняємо всі процеси
        executor.shutdownNow();
        executor.awaitTermination(1, TimeUnit.SECONDS);

        System.out.println("=== РЕЗУЛЬТАТИ ІМІТАЦІЇ ===");
        System.out.printf("Середня довжина черги: %.2f\n", system.getAverageQueueLength());
        System.out.printf("Ймовірність відмови: %.2f\n", system.getRejectionProbability());
    }
}