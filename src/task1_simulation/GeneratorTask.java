package task1_simulation;

import java.util.Random;

public class GeneratorTask implements Runnable {
    private final QueuingSystem system;
    private final int totalClientsToGenerate;
    private final Random random = new Random();

    public GeneratorTask(QueuingSystem system, int totalClients) {
        this.system = system;
        this.totalClientsToGenerate = totalClients;
    }

    @Override
    public void run() {
        for (int i = 1; i <= totalClientsToGenerate; i++) {
            try {
                // Імітуємо час до приходу наступного клієнта (наприклад, 10-50 мс)
                // Генеруємо експоненціальний час (середнє = 29.5)
                long delay = (long) (-29.5 * Math.log(1.0 - random.nextDouble()));
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            Client client = new Client(i);
            system.addClient(client);
        }
    }
}