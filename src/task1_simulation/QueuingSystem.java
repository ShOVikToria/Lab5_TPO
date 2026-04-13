package task1_simulation;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class QueuingSystem {
    private final BlockingQueue<Client> queue;
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger rejectedCount = new AtomicInteger(0);
    private final AtomicInteger totalQueueLength = new AtomicInteger(0);
    private final AtomicInteger sampleCount = new AtomicInteger(0);

    // Лічильник для очікування завершення ВСІХ клієнтів
    private final CountDownLatch latch;

    public QueuingSystem(int queueCapacity, int totalClients) {
        this.queue = new ArrayBlockingQueue<>(queueCapacity);
        this.latch = new CountDownLatch(totalClients);
    }

    public boolean addClient(Client client) {
        totalQueueLength.addAndGet(queue.size());
        sampleCount.incrementAndGet();

        if (queue.offer(client)) {
            return true;
        } else {
            rejectedCount.incrementAndGet();
            latch.countDown(); // Клієнт отримав відмову, зменшуємо лічильник
            return false;
        }
    }

    public Client getClient() throws InterruptedException {
        return queue.poll(100, TimeUnit.MILLISECONDS);
    }

    public void incrementProcessed() {
        processedCount.incrementAndGet();
        latch.countDown(); // Клієнт успішно оброблений, зменшуємо лічильник
    }

    public void awaitCompletion() throws InterruptedException {
        latch.await();
    }

    public double getRejectionProbability() {
        int total = processedCount.get() + rejectedCount.get();
        if (total == 0) return 0.0;
        return (double) rejectedCount.get() / total;
    }

    public double getAverageQueueLength() {
        if (sampleCount.get() == 0) return 0.0;
        return (double) totalQueueLength.get() / sampleCount.get();
    }

    // Той самий метод для Спостерігача (Завдання 3), який я випадково загубив!
    public int getCurrentQueueSize() {
        return queue.size();
    }
}