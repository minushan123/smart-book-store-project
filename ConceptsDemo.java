import java.util.ArrayList;
import java.util.List;

/**
 * ConceptsDemo: Comprehensive demonstration of all required Java concepts
 * - Inheritance
 * - Multi-Threading (start, stop, sleep)
 * - Synchronization
 * - Locks (ReentrantLock)
 * - Generics
 * - Exception Handling
 */
public class ConceptsDemo {
    
    public static void demonstrateAllConcepts() {
        System.out.println("\n=== JAVA CONCEPTS DEMONSTRATION ===\n");
        
        // 1. INHERITANCE - Book hierarchy
        demonstrateInheritance();
        
        // 2. GENERICS - Generic TaskProcessor
        demonstrateGenerics();
        
        // 3. MULTI-THREADING & LOCKS - ThreadManager
        demonstrateThreadingAndLocks();
        
        // 4. SYNCHRONIZATION - Synchronized methods
        demonstrateSynchronization();
        
        // 5. EXCEPTION HANDLING - Custom exceptions
        demonstrateExceptionHandling();
    }

    /**
     * 1. INHERITANCE: User → Admin/Buyer, Book → PhysicalBook/EBook
     */
    private static void demonstrateInheritance() {
        System.out.println("1. INHERITANCE");
        System.out.println("   Abstract Classes:");
        System.out.println("   - User (abstract) → Admin, Buyer");
        System.out.println("   - Book (abstract) → PhysicalBook, EBook");
        
        Admin admin = new Admin("admin_user", "pass123");
        Buyer buyer = new Buyer("buyer_user", "pass456");
        
        Book physicalBook = new PhysicalBook(1, "Java Basics", "John Doe", "Programming", 29.99, 5);
        Book eBook = new EBook(2, "Digital Design", "Jane Smith", "Design", 19.99, 100, "file_001.pdf");
        
        System.out.println("   Created: " + admin.getClass().getSimpleName() + " - " + admin.getUsername());
        System.out.println("   Created: " + buyer.getClass().getSimpleName() + " - " + buyer.getUsername());
        System.out.println("   Created: " + physicalBook.getClass().getSimpleName());
        System.out.println("   Created: " + eBook.getClass().getSimpleName());
        System.out.println();
    }

    /**
     * 2. GENERICS: TaskProcessor<T>
     */
    private static void demonstrateGenerics() {
        System.out.println("2. GENERICS");
        System.out.println("   TaskProcessor<T> - Generic type parameter for flexible processing");
        
        try {
            // Generic with Book type
            TaskProcessor<Book> bookProcessor = new TaskProcessor<>(2);
            System.out.println("   Created TaskProcessor<Book> with pool size 2");
            
            // Generic with String type
            TaskProcessor<String> stringProcessor = new TaskProcessor<>(1);
            System.out.println("   Created TaskProcessor<String> with pool size 1");
            
            System.out.println("   ✓ Generics allow type-safe collections and methods");
            
            bookProcessor.shutdown();
            stringProcessor.shutdown();
        } catch (ProcessingException e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
        System.out.println();
    }

    /**
     * 3. MULTI-THREADING & LOCKS: ThreadManager with ReentrantLock
     */
    private static void demonstrateThreadingAndLocks() {
        System.out.println("3. MULTI-THREADING & LOCKS (ReentrantLock + Condition)");
        ThreadManager manager = new ThreadManager();
        
        System.out.println("   Thread.start() - Starting background tasks:");
        manager.startBackgroundTask("OrderProcessor", 1000);
        manager.startBackgroundTask("EmailService", 1500);
        manager.startBackgroundTask("ReportGenerator", 800);
        
        System.out.println("   Thread.sleep() - Simulated with task delays above");
        System.out.println("   ReentrantLock - Protecting shared task log");
        
        try {
            manager.waitForCompletion(5000);
        } catch (InterruptedException e) {
            System.out.println("   Wait interrupted: " + e.getMessage());
        }
        
        System.out.println("   Task Log (protected by lock):");
        for (String log : manager.getTaskLog()) {
            System.out.println("     " + log);
        }
        System.out.println();
    }

    /**
     * 4. SYNCHRONIZATION: Using synchronized methods and blocks
     */
    private static void demonstrateSynchronization() {
        System.out.println("4. SYNCHRONIZATION");
        System.out.println("   Book methods use 'synchronized' keyword:");
        System.out.println("   - reduceStock(int qty)");
        System.out.println("   - increaseStock(int qty)");
        System.out.println("   - getStock()");
        
        Book book = new PhysicalBook(100, "Concurrency", "Author", "Tech", 49.99, 10);
        System.out.println("   Created book with stock = " + book.getStock());
        
        // Simulate concurrent access
        Thread t1 = new Thread(() -> {
            synchronized (book) {
                if (book.reduceStock(3)) {
                    System.out.println("   [Thread-1] Reduced stock by 3. New stock: " + book.getStock());
                }
            }
        });
        
        Thread t2 = new Thread(() -> {
            synchronized (book) {
                if (book.reduceStock(2)) {
                    System.out.println("   [Thread-2] Reduced stock by 2. New stock: " + book.getStock());
                }
            }
        });
        
        t1.start();
        t2.start();
        
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            System.out.println("   Join interrupted: " + e.getMessage());
        }
        
        System.out.println("   Final stock: " + book.getStock());
        System.out.println();
    }

    /**
     * 5. EXCEPTION HANDLING: Custom exceptions with try-catch
     */
    private static void demonstrateExceptionHandling() {
        System.out.println("5. EXCEPTION HANDLING");
        System.out.println("   Custom Exception: ProcessingException");
        
        TaskProcessor<String> processor = null;
        try {
            processor = new TaskProcessor<>(1);
            
            // Demonstrating exception throwing
            System.out.println("   Testing null input handling:");
            processor.submitTask(null, item -> System.out.println(item));
            
        } catch (ProcessingException e) {
            System.out.println("   ✓ Caught ProcessingException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("   ✓ Caught Exception: " + e.getClass().getSimpleName());
        } finally {
            try {
                if (processor != null) processor.shutdown();
                System.out.println("   ✓ Cleanup performed in finally block");
            } catch (ProcessingException e) {
                System.out.println("   Error during shutdown: " + e.getMessage());
            }
        }
        
        System.out.println("\n   Exception Handling Examples in Codebase:");
        System.out.println("   - Store.login() throws Exception");
        System.out.println("   - Store.registerBuyer() throws Exception");
        System.out.println("   - Store.placeOrder() throws Exception");
        System.out.println();
    }

    public static void main(String[] args) {
        demonstrateAllConcepts();
        System.out.println("=== DEMO COMPLETE ===\n");
    }
}
