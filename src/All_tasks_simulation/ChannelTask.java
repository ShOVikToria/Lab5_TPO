package All_tasks_simulation;

import java.util.Random;

public class ChannelTask implements Runnable {
    private final QueuingSystem system;
    private final Random random = new Random();

    public ChannelTask(QueuingSystem system) {
        this.system = system;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Client client = system.getClient();
                if (client != null) {
                    double delay = 65.0 + 15.0 * random.nextGaussian();
                    delay = Math.max(1.0, delay);

                    Thread.sleep((long) delay);
                    system.incrementProcessed();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}