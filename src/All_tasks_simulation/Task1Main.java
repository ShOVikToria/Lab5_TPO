package All_tasks_simulation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Task1Main {
    public static void main(String[] args) throws InterruptedException {
        // Параметри Системи масового обслуговування (СМО)
        int numChannels = 2;           // Кількість тих, хто обслуговує (касирів)
        int queueCapacity = 5;         // Максимальна кількість місць в черзі
        int totalClients = 1000;       // Скільки всього прийде клієнтів (за методичкою >= 1000)

        QueuingSystem system = new QueuingSystem(queueCapacity, totalClients);

        // Пул потоків: канали + генератор + монітор
        ExecutorService executor = Executors.newFixedThreadPool(numChannels + 2);

        System.out.println("Запуск моделювання...");

        // 1. Запускаємо потоки-канали (консьюмери)
        for (int i = 0; i < numChannels; i++) {
            executor.execute(new ChannelTask(system));
        }

        // 2. Запускаємо потік-генератор (продюсер)
        executor.execute(new GeneratorTask(system, totalClients));

        // 3. Запускаємо потік-монітор (тихий спостерігач) — ОСЬ ЦЬОГО НЕ ВИСТАЧАЛО!
        executor.execute(new MonitorTask(system));

        // ЗАМІСТЬ Thread.sleep(5000) використовуємо наш лічильник.
        // Головний потік буде чекати тут, поки не обробляться або не отримають відмову всі 1000 клієнтів.
        system.awaitCompletion();

        // Жорстко зупиняємо всі потоки (канали і монітор), бо робота завершена
        executor.shutdownNow();

        // Виводимо показники
        System.out.println("\n=== РЕЗУЛЬТАТИ ІМІТАЦІЇ ===");
        System.out.printf("Середня довжина черги: %.2f\n", system.getAverageQueueLength());
        System.out.printf("Ймовірність відмови: %.2f\n", system.getRejectionProbability());
    }
}