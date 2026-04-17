package All_tasks_simulation;

public class MonitorTask implements Runnable {
    private final QueuingSystem system;

    public MonitorTask(QueuingSystem system) {
        this.system = system;
    }

    @Override
    public void run() {
        // Працює, поки систему не зупинять
        while (!Thread.currentThread().isInterrupted()) {
            system.recordQueueLength(); // Записуємо поточну чергу
            try {
                Thread.sleep(10); // Робимо замір кожні 10 мс
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}