package All_tasks_simulation;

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
                Thread.sleep(random.nextInt(40) + 10); // Рівномірний розподіл (від 10 до 50 мс)
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            system.addClient(new Client(i));
        }
    }
}