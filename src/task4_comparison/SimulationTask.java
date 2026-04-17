package task4_comparison;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SimulationTask implements Callable<double[]> {
    private final int numChannels;
    private final int queueCapacity;
    private final int totalClients;
    private final boolean useExponential;

    public SimulationTask(int numChannels, int queueCapacity, int totalClients, boolean useExponential) {
        this.numChannels = numChannels;
        this.queueCapacity = queueCapacity;
        this.totalClients = totalClients;
        this.useExponential = useExponential;
    }

    @Override
    public double[] call() throws Exception {
        QueuingSystem system = new QueuingSystem(queueCapacity, totalClients);
        ExecutorService executor = Executors.newFixedThreadPool(numChannels + 2);

        for (int i = 0; i < numChannels; i++) {
            executor.execute(new ChannelTask(system, useExponential));
        }
        executor.execute(new GeneratorTask(system, totalClients, useExponential));
        executor.execute(new MonitorTask(system));

        system.awaitCompletion();
        executor.shutdownNow();

        return new double[] { system.getAverageQueueLength(), system.getRejectionProbability() };
    }
}