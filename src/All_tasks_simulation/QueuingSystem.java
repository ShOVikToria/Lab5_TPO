package All_tasks_simulation;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.List;

public class QueuingSystem {
    private final BlockingQueue<Client> queue;
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger rejectedCount = new AtomicInteger(0);
    private final CountDownLatch latch;

    // ДОДАНО: Список для збереження замірів довжини черги Спостерігачем
    private final List<Integer> queueLengthSamples = new CopyOnWriteArrayList<>();

    public QueuingSystem(int queueCapacity, int totalClients) {
        this.queue = new ArrayBlockingQueue<>(queueCapacity);
        this.latch = new CountDownLatch(totalClients);
    }

    public boolean addClient(Client client) {
        if (queue.offer(client)) {
            return true;
        } else {
            rejectedCount.incrementAndGet();
            latch.countDown();
            return false;
        }
    }

    public Client getClient() throws InterruptedException {
        return queue.poll(100, TimeUnit.MILLISECONDS);
    }

    public void incrementProcessed() {
        processedCount.incrementAndGet();
        latch.countDown();
    }

    public void awaitCompletion() throws InterruptedException {
        latch.await();
    }

    public double getRejectionProbability() {
        int total = processedCount.get() + rejectedCount.get();
        if (total == 0) return 0.0;
        return (double) rejectedCount.get() / total;
    }

    public void recordQueueLength() {
        queueLengthSamples.add(queue.size());
    }

    // ОНОВЛЕНО: Тепер середнє рахується не математично, а за замірами Спостерігача (як просила викладачка)
    public double getAverageQueueLength() {
        if (queueLengthSamples.isEmpty()) return 0.0;
        return queueLengthSamples.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    public int getCurrentQueueSize() {
        return queue.size();
    }
}