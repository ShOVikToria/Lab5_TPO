package task1_simulation;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SimulationTask implements Callable<double[]> {
    private final int numChannels;
    private final int queueCapacity;
    private final int totalClients;

    public SimulationTask(int numChannels, int queueCapacity, int totalClients) {
        this.numChannels = numChannels;
        this.queueCapacity = queueCapacity;
        this.totalClients = totalClients;
    }

    @Override
    public double[] call() throws Exception {
        // Передаємо totalClients у систему
        QueuingSystem system = new QueuingSystem(queueCapacity, totalClients);
        ExecutorService executor = Executors.newFixedThreadPool(numChannels + 1);

        for (int i = 0; i < numChannels; i++) {
            executor.execute(new ChannelTask(system));
        }
        executor.execute(new GeneratorTask(system, totalClients));

        // ЗАМІСТЬ Thread.sleep() - чекаємо, поки всі клієнти пройдуть!
        system.awaitCompletion();

        executor.shutdownNow();

        return new double[] { system.getAverageQueueLength(), system.getRejectionProbability() };
    }
}