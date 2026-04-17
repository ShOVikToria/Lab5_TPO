package task4_comparison;

import java.util.Random;

public class GeneratorTask implements Runnable {
    private final QueuingSystem system;
    private final int totalClientsToGenerate;
    private final boolean useExponential;
    private final Random random = new Random();

    public GeneratorTask(QueuingSystem system, int totalClients, boolean useExponential) {
        this.system = system;
        this.totalClientsToGenerate = totalClients;
        this.useExponential = useExponential;
    }

    @Override
    public void run() {
        for (int i = 1; i <= totalClientsToGenerate; i++) {
            try {
                if (useExponential) {
                    // Ідеальний експоненціальний час (M/M/n/m)
                    long delay = (long) (-30.0 * Math.log(1.0 - random.nextDouble()));
                    Thread.sleep(Math.max(1, delay));
                } else {
                    // За методичкою: Рівномірний розподіл (від 10 до 50 мс)
                    Thread.sleep(random.nextInt(40) + 10);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            system.addClient(new Client(i));
        }
    }
}