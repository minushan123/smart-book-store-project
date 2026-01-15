import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Condition;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates: Locks, Thread Control (start/stop/sleep), Synchronization
 */
public class ThreadManager {
    private static final long serialVersionUID = 1L;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();
    private volatile boolean running = false;
    private final List<String> taskLog = new ArrayList<>();

    public void startBackgroundTask(String taskName, long delayMs) {
        Thread worker = new Thread(() -> {
            try {
                lock.lock();
                running = true;
                taskLog.add("[START] " + taskName);
                lock.unlock();

                System.out.println("[" + taskName + "] Starting task...");
                
                // Demonstrate Thread.sleep()
                Thread.sleep(delayMs);
                
                lock.lock();
                taskLog.add("[PROGRESS] " + taskName + " processed");
                lock.unlock();
                
                System.out.println("[" + taskName + "] Completed after " + delayMs + "ms");
                
                lock.lock();
                taskLog.add("[END] " + taskName);
                running = false;
                condition.signalAll();
                lock.unlock();
                
            } catch (InterruptedException e) {
                lock.lock();
                taskLog.add("[INTERRUPTED] " + taskName);
                running = false;
                lock.unlock();
                Thread.currentThread().interrupt();
            }
        }, taskName);
        
        worker.setName(taskName);
        worker.start(); // Demonstrate Thread.start()
    }

    public void stopAllTasks() {
        lock.lock();
        try {
            running = false;
            condition.signalAll();
            taskLog.add("[STOP] All tasks signaled to stop");
        } finally {
            lock.unlock();
        }
    }

    public void waitForCompletion(long timeoutMs) throws InterruptedException {
        lock.lock();
        try {
            if (running) {
                System.out.println("Waiting for task completion...");
                condition.await(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS);
            }
        } finally {
            lock.unlock();
        }
    }

    public List<String> getTaskLog() {
        lock.lock();
        try {
            return new ArrayList<>(taskLog);
        } finally {
            lock.unlock();
        }
    }

    public boolean isRunning() {
        lock.lock();
        try {
            return running;
        } finally {
            lock.unlock();
        }
    }
}
