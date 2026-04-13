package task1_simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Task4Main {
    public static void main(String[] args) throws Exception {
        // --- 1. ПАРАМЕТРИ СИСТЕМИ ---
        int numRuns = 100;         // Кількість прогонів симуляції
        int numChannels = 2;       // Кількість тих, хто обслуговує (n)
        int queueCapacity = 5;     // Максимальна черга (m)
        int totalClients = 1000;   // Клієнтів в одному прогоні

        double t_in = 30;
        double t_serv = 65;

        System.out.println("=== 1. РОЗРАХУНОК ТЕОРЕТИЧНИХ ОЦІНОК (Формули Ерланга) ===");
        double lambda = 1.0 / t_in;   // інтенсивність надходження
        double mu = 1.0 / t_serv;     // інтенсивність обслуговування
        double rho = lambda / mu;     // навантаження на систему

        // Математика для P0 (ймовірність простою)
        double sum1 = 0;
        for (int k = 0; k <= numChannels; k++) sum1 += Math.pow(rho, k) / factorial(k);
        double sum2 = 0;
        for (int i = 1; i <= queueCapacity; i++) sum2 += Math.pow(rho / numChannels, i);
        double p0 = 1.0 / (sum1 + (Math.pow(rho, numChannels) / factorial(numChannels)) * sum2);

        // Теоретичні відмови та черга
        double expectedRejection = (Math.pow(rho, numChannels + queueCapacity) /
                (factorial(numChannels) * Math.pow(numChannels, queueCapacity))) * p0;

        double expectedQueue = 0;
        for (int i = 1; i <= queueCapacity; i++) {
            expectedQueue += i * (Math.pow(rho, numChannels + i) /
                    (factorial(numChannels) * Math.pow(numChannels, i))) * p0;
        }

        System.out.printf("Теоретична черга: %.4f\n", expectedQueue);
        System.out.printf("Теоретична відмова: %.4f\n\n", expectedRejection);

        // --- 2. ЗАПУСК БАГАТОПОТОЧНОЇ ІМІТАЦІЇ ---
        System.out.println("=== 2. ПРАКТИЧНА ІМІТАЦІЯ (" + numRuns + " прогонів) ===");
        ExecutorService mainExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        List<Future<double[]>> results = new ArrayList<>();

        for (int i = 0; i < numRuns; i++) {
            results.add(mainExecutor.submit(new SimulationTask(numChannels, queueCapacity, totalClients)));
        }

        double totalQueueLen = 0;
        double totalRejection = 0;

        for (Future<double[]> res : results) {
            double[] stats = res.get();
            totalQueueLen += stats[0];
            totalRejection += stats[1];
        }
        mainExecutor.shutdown();

        double practicalQueue = totalQueueLen / numRuns;
        double practicalRejection = totalRejection / numRuns;

        System.out.printf("Практична середня черга: %.4f\n", practicalQueue);
        System.out.printf("Практична ймовірність відмови: %.4f\n\n", practicalRejection);

        // --- 3. ПОРІВНЯННЯ ---
        System.out.println("=== 3. ПОРІВНЯННЯ РЕЗУЛЬТАТІВ ===");
        System.out.printf("Похибка довжини черги: %.2f%%\n",
                Math.abs(expectedQueue - practicalQueue) / expectedQueue * 100);
        System.out.printf("Похибка ймовірності відмови: %.2f%%\n",
                Math.abs(expectedRejection - practicalRejection) / expectedRejection * 100);
    }

    // Допоміжний метод для факторіала
    private static long factorial(int number) {
        long result = 1;
        for (int factor = 2; factor <= number; factor++) result *= factor;
        return result;
    }
}