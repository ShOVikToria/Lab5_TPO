package All_tasks_simulation;

public class WatcherTask implements Runnable {
    private final QueuingSystem system;

    public WatcherTask(QueuingSystem system) {
        this.system = system;
    }

    @Override
    public void run() {
        System.out.println("--- ПОЧАТОК ДИНАМІЧНОГО СПОСТЕРЕЖЕННЯ ---");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                system.recordQueueLength();

                System.out.printf("[СТАН] В черзі зараз: %d | Ймовірність відмови: %.2f\n",
                        system.getCurrentQueueSize(),
                        system.getRejectionProbability());

                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("--- СПОСТЕРЕЖЕННЯ ЗАВЕРШЕНО ---\n");
                break;
            }
        }
    }
}