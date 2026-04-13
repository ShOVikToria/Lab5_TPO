package task1_simulation;

public class WatcherTask implements Runnable {
    private final QueuingSystem system;

    public WatcherTask(QueuingSystem system) {
        this.system = system;
    }

    @Override
    public void run() {
        System.out.println("--- ПОЧАТОК ДИНАМІЧНОГО СПОСТЕРЕЖЕННЯ ---");

        // Працюємо, поки систему не вимкнуть
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // Виводимо поточний стан системи
                System.out.printf("[СТАН] В черзі зараз: %d | Середня черга: %.2f | Ймовірність відмови: %.2f\n",
                        system.getCurrentQueueSize(),
                        system.getAverageQueueLength(),
                        system.getRejectionProbability());

                // Спостерігач "засинає" на 500 мілісекунд, щоб не спамити в консоль занадто швидко
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("--- СПОСТЕРЕЖЕННЯ ЗАВЕРШЕНО ---\n");
                break;
            }
        }
    }
}