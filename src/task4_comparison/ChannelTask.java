package task4_comparison;

import java.util.Random;

public class ChannelTask implements Runnable {
    private final QueuingSystem system;
    private final boolean useExponential;
    private final Random random = new Random();

    public ChannelTask(QueuingSystem system, boolean useExponential) {
        this.system = system;
        this.useExponential = useExponential;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Client client = system.getClient();
                if (client != null) {
                    long delay;
                    if (useExponential) {
                        // Ідеальний експоненціальний час (M/M/n/m)
                        delay = (long) (-65.0 * Math.log(1.0 - random.nextDouble()));
                    } else {
                        // За методичкою: Нормальний розподіл
                        delay = (long) (65.0 + 15.0 * random.nextGaussian());
                    }
                    Thread.sleep(Math.max(1, delay));
                    system.incrementProcessed();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}