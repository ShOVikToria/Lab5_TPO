package task4_comparison;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Task4CompareMain {
    public static void main(String[] args) throws Exception {
        int numRuns = 100;
        int numChannels = 2;
        int queueCapacity = 5;
        int totalClients = 1000;

        double t_in = 30;
        double t_serv = 65;

        // --- 1. ТЕОРІЯ (Формули Ерланга) ---
        double lambda = 1.0 / t_in;
        double mu = 1.0 / t_serv;
        double rho = lambda / mu;

        double sum1 = 0;
        for (int k = 0; k <= numChannels; k++) sum1 += Math.pow(rho, k) / factorial(k);
        double sum2 = 0;
        for (int i = 1; i <= queueCapacity; i++) sum2 += Math.pow(rho / numChannels, i);
        double p0 = 1.0 / (sum1 + (Math.pow(rho, numChannels) / factorial(numChannels)) * sum2);

        double expectedRejection = (Math.pow(rho, numChannels + queueCapacity) /
                (factorial(numChannels) * Math.pow(numChannels, queueCapacity))) * p0;

        double expectedQueue = 0;
        for (int i = 1; i <= queueCapacity; i++) {
            expectedQueue += i * (Math.pow(rho, numChannels + i) /
                    (factorial(numChannels) * Math.pow(numChannels, i))) * p0;
        }

        System.out.println("=== 1. ТЕОРЕТИЧНІ ОЦІНКИ (Формули Ерланга для M/M/n/m) ===");
        System.out.printf("Черга: %.4f | Відмови: %.4f\n\n", expectedQueue, expectedRejection);

        // --- 2. ПРАКТИКА ЗА МЕТОДИЧКОЮ (Рівномірний / Нормальний час) ---
        System.out.println("=== 2. ІМІТАЦІЯ ЗА ВКАЗІВКАМИ МЕТОДИЧКИ (G/G/n/m) ===");
        double[] statsMethodical = runSimulations(numRuns, numChannels, queueCapacity, totalClients, false);
        System.out.printf("Черга: %.4f | Відмови: %.4f\n", statsMethodical[0], statsMethodical[1]);
        System.out.printf("Похибка черги: %.2f%% | Похибка відмов: %.2f%%\n\n",
                Math.abs(expectedQueue - statsMethodical[0]) / expectedQueue * 100,
                Math.abs(expectedRejection - statsMethodical[1]) / expectedRejection * 100);

        // --- 3. ПРАКТИКА ІДЕАЛЬНА (Експоненціальний час) ---
        System.out.println("=== 3. ІМІТАЦІЯ ДЛЯ ПЕРЕВІРКИ АЛГОРИТМУ (Експоненціальний час, M/M/n/m) ===");
        double[] statsIdeal = runSimulations(numRuns, numChannels, queueCapacity, totalClients, true);
        System.out.printf("Черга: %.4f | Відмови: %.4f\n", statsIdeal[0], statsIdeal[1]);
        System.out.printf("Похибка черги: %.2f%% | Похибка відмов: %.2f%%\n\n",
                Math.abs(expectedQueue - statsIdeal[0]) / expectedQueue * 100,
                Math.abs(expectedRejection - statsIdeal[1]) / expectedRejection * 100);
    }

    private static double[] runSimulations(int numRuns, int channels, int queue, int clients, boolean useExp) throws Exception {
        ExecutorService mainExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        List<Future<double[]>> results = new ArrayList<>();

        for (int i = 0; i < numRuns; i++) {
            results.add(mainExecutor.submit(new SimulationTask(channels, queue, clients, useExp)));
        }

        double totalQ = 0, totalR = 0;
        for (Future<double[]> res : results) {
            double[] stats = res.get();
            totalQ += stats[0];
            totalR += stats[1];
        }
        mainExecutor.shutdown();
        return new double[] { totalQ / numRuns, totalR / numRuns };
    }

    private static long factorial(int number) {
        long result = 1;
        for (int factor = 2; factor <= number; factor++) result *= factor;
        return result;
    }
}