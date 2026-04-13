package task1_simulation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Task1Main {
    public static void main(String[] args) throws InterruptedException {
        // Параметри Системи масового обслуговування (СМО)
        int numChannels = 2;           // Кількість тих, хто обслуговує
        int queueCapacity = 5;         // Максимальна кількість тих, кого обслуговують, в черзі
        int totalClients = 100000;     // Скільки всього тих, кого обслуговують, прийде

        QueuingSystem system = new QueuingSystem(queueCapacity, totalClients);

        // Пул потоків: 1 потік для генератора + N потоків для каналів
        ExecutorService executor = Executors.newFixedThreadPool(numChannels + 1);

        System.out.println("Запуск моделювання...");

        // 1. Запускаємо потоки-канали (консьюмери)
        for (int i = 0; i < numChannels; i++) {
            executor.execute(new ChannelTask(system));
        }

        // 2. Запускаємо потік-генератор (продюсер)
        executor.execute(new GeneratorTask(system, totalClients));

        // Даємо генератору час на створення всіх заявок (наприклад, 5 секунди)
        Thread.sleep(5000);

        // Зупиняємо всі канали
        executor.shutdownNow();
        executor.awaitTermination(1, TimeUnit.SECONDS);

        // Виводимо показники
        System.out.println("\n=== РЕЗУЛЬТАТИ ІМІТАЦІЇ ===");
        System.out.printf("Середня довжина черги: %.2f\n", system.getAverageQueueLength());
        System.out.printf("Ймовірність відмови: %.2f\n", system.getRejectionProbability());
    }
}