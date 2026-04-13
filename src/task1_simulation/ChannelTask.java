package task1_simulation;

import java.util.Random;

public class ChannelTask implements Runnable {
    private final QueuingSystem system;
    private final Random random = new Random();

    public ChannelTask(QueuingSystem system) {
        this.system = system;
    }

    @Override
    public void run() {
        // Працюємо, поки нас не зупинять
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Client client = system.getClient();
                if (client != null) {
                    // Імітуємо час обслуговування клієнта (наприклад, 30-100 мс)
                    // Генеруємо експоненціальний час (середнє = 64.5)
                    long delay = (long) (-64.5 * Math.log(1.0 - random.nextDouble()));
                    Thread.sleep(delay);
                    system.incrementProcessed();
                }
            } catch (InterruptedException e) {
                // Якщо пулу потоків сказали shutdownNow(), виходимо
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}