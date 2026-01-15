import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

/**
 * Demonstrates: Generics, Thread Pool, Exception Handling, Multi-threading
 * Generic type T allows flexible task processing for any book type
 */
public class TaskProcessor<T> {
    private final ThreadPoolExecutor executor;
    private final List<Future<?>> futures = new ArrayList<>();
    private final int poolSize;

    public TaskProcessor(int poolSize) {
        this.poolSize = poolSize;
        this.executor = new ThreadPoolExecutor(
                poolSize, poolSize,
                60, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                r -> {
                    Thread t = new Thread(r);
                    t.setName("TaskProcessor-" + t.getId());
                    t.setDaemon(false);
                    return t;
                }
        );
    }

    /**
     * Generics Example: T can be Book, EBook, PhysicalBook, etc.
     */
    public void submitTask(T item, TaskCallback<T> callback) throws ProcessingException {
        if (item == null || callback == null) {
            throw new ProcessingException("Item and callback cannot be null");
        }

        Future<?> future = executor.submit(() -> {
            try {
                Thread.currentThread().setName("TaskProcessor-" + item.getClass().getSimpleName());
                callback.process(item);
            } catch (Exception e) {
                System.err.println("ProcessingException: Task failed for item: " + item + " - " + e.getMessage());
            }
        });
        
        futures.add(future);
    }

    /**
     * Generic interface for processing items
     */
    public interface TaskCallback<T> {
        void process(T item) throws Exception;
    }

    public void awaitCompletion(long timeoutSeconds) throws ProcessingException {
        try {
            if (!executor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                throw new ProcessingException("Executor did not terminate in time");
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            throw new ProcessingException("Awaiting completion was interrupted", e);
        }
    }

    public void shutdown() throws ProcessingException {
        try {
            executor.shutdown();
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            throw new ProcessingException("Shutdown interrupted", e);
        }
    }

    public int getQueueSize() {
        return executor.getQueue().size();
    }

    public int getActiveCount() {
        return executor.getActiveCount();
    }

    public int getCompletedTaskCount() {
        return (int) executor.getCompletedTaskCount();
    }
}
