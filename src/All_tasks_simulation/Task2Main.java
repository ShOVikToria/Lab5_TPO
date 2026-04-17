package All_tasks_simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Task2Main {
    public static void main(String[] args) throws Exception {
        int numRuns = 100;         // Скільки разів паралельно запускати модель
        int numChannels = 2;       // Ті, хто обслуговує
        int queueCapacity = 3;     // Черга
        int totalClients = 100;    // Ті, кого обслуговують, в кожному прогоні

        System.out.println("Запуск " + numRuns + " паралельних прогонів моделі...");
        long startTime = System.currentTimeMillis();

        // Головний пул потоків, який керуватиме всіма запусками
        ExecutorService mainExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        // Список для зберігання майбутніх результатів (Future)
        List<Future<double[]>> results = new ArrayList<>();

        // Відправляємо задачі в пул
        for (int i = 0; i < numRuns; i++) {
            SimulationTask task = new SimulationTask(numChannels, queueCapacity, totalClients);
            results.add(mainExecutor.submit(task));
        }

        double totalQueueLen = 0;
        double totalRejection = 0;

        // Збираємо результати з кожного прогону
        for (Future<double[]> res : results) {
            double[] stats = res.get(); // Чекаємо на результат кожного конкретного прогону
            totalQueueLen += stats[0];
            totalRejection += stats[1];
        }

        mainExecutor.shutdown();

        // Рахуємо середнє арифметичне
        double finalAvgQueueLen = totalQueueLen / numRuns;
        double finalAvgRejection = totalRejection / numRuns;
        long endTime = System.currentTimeMillis();

        System.out.println("\n=== СТАТИСТИЧНО ЗНАЧУЩІ РЕЗУЛЬТАТИ (" + numRuns + " прогонів) ===");
        System.out.printf("Середня довжина черги: %.2f\n", finalAvgQueueLen);
        System.out.printf("Ймовірність відмови: %.2f\n", finalAvgRejection);
        System.out.println("Час виконання: " + (endTime - startTime) / 1000.0 + " сек.");
    }
}