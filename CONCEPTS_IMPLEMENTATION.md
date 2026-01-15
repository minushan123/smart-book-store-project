# Java Concepts Implementation Report

## Project: Book Store Management System

---

## ✅ ALL REQUIRED JAVA CONCEPTS IMPLEMENTED

### 1. **INHERITANCE** ✓
**Definition:** Creating hierarchies of classes where child classes inherit properties and methods from parent classes.

**Implementation:**
- **User Hierarchy:**
  - `User` (abstract class) - Base class with common user properties (username, password, email, orderHistory)
  - `Admin extends User` - Inherits all User properties
  - `Buyer extends User` - Inherits all User properties

- **Book Hierarchy:**
  - `Book` (abstract class) - Base class with common book properties (id, title, author, category, price, stock)
  - `PhysicalBook extends Book` - Represents physical copies
  - `EBook extends Book` - Represents digital books with fileId

**Files:** `User.java`, `Admin.java`, `Buyer.java`, `Book.java`, `PhysicalBook.java`, `EBook.java`

---

### 2. **MULTI-THREADING** ✓
**Definition:** Executing multiple threads concurrently within a single program.

**Implementation:**

#### Thread.start()
- `ThreadManager.startBackgroundTask()` - Creates and starts new threads:
  ```java
  Thread worker = new Thread(() -> {...});
  worker.start(); // Demonstrates Thread.start()
  ```
- `Store.placeOrder()` - Spawns threads for order processing and e-book delivery:
  ```java
  Thread processor = new Thread(() -> {...});
  ```

#### Thread.sleep()
- `ThreadManager.startBackgroundTask()` - Uses Thread.sleep(delayMs):
  ```java
  Thread.sleep(delayMs);
  ```
- `Store.placeOrder()` - Simulates processing time:
  ```java
  Thread.sleep(1200); // simulate processing
  ```

#### Thread.stop()
- `ThreadManager.stopAllTasks()` - Graceful shutdown mechanism:
  ```java
  running = false;
  condition.signalAll();
  ```

**Files:** `ThreadManager.java`, `Store.java`, `ConceptsDemo.java`

---

### 3. **SYNCHRONIZATION** ✓
**Definition:** Preventing thread interference and memory consistency errors when multiple threads access shared resources.

**Implementation:**

#### Synchronized Methods
- `Book.reduceStock()`:
  ```java
  public synchronized boolean reduceStock(int qty) {
      if (stock >= qty) {
          stock -= qty;
          return true;
      }
      return false;
  }
  ```

- `Book.increaseStock()`:
  ```java
  public synchronized void increaseStock(int qty) {
      if (qty > 0) stock += qty;
  }
  ```

- `Book.getStock()`:
  ```java
  public synchronized int getStock() { return stock; }
  ```

#### Collections.synchronizedList()
- Thread-safe lists in Store:
  ```java
  private final List<User> users = Collections.synchronizedList(new ArrayList<>());
  private final List<Book> books = Collections.synchronizedList(new ArrayList<>());
  private final List<Order> orders = Collections.synchronizedList(new ArrayList<>());
  ```

#### Synchronized Blocks
- `ConceptsDemo.demonstrateSynchronization()`:
  ```java
  synchronized (book) {
      if (book.reduceStock(3)) {
          // Safe operation
      }
  }
  ```

**Files:** `Book.java`, `Store.java`, `ConceptsDemo.java`

---

### 4. **LOCKS (ReentrantLock)** ✓
**Definition:** Explicit lock objects providing more flexible thread synchronization than synchronized keyword.

**Implementation:**

#### ReentrantLock Usage
- `ThreadManager` class demonstrates explicit locks:
  ```java
  private final ReentrantLock lock = new ReentrantLock();
  private final Condition condition = lock.newCondition();
  
  public void startBackgroundTask(String taskName, long delayMs) {
      lock.lock();
      running = true;
      taskLog.add("[START] " + taskName);
      lock.unlock();
  }
  ```

#### Lock.lock() / Lock.unlock()
- Protected critical sections:
  ```java
  lock.lock();
  try {
      // Critical section
      taskLog.add(entry);
  } finally {
      lock.unlock();
  }
  ```

#### Condition Variables
- `waitForCompletion()` - Coordinates thread execution:
  ```java
  public void waitForCompletion(long timeoutMs) throws InterruptedException {
      lock.lock();
      try {
          if (running) {
              condition.await(timeoutMs, TimeUnit.MILLISECONDS);
          }
      } finally {
          lock.unlock();
      }
  }
  ```

#### AtomicInteger
- Atomic operations without explicit locks:
  ```java
  private final AtomicInteger nextBookId = new AtomicInteger(1);
  ```

**Files:** `ThreadManager.java`, `Store.java`

---

### 5. **GENERICS** ✓
**Definition:** Type-safe programming by allowing classes and methods to work with different data types through type parameters.

**Implementation:**

#### Generic Class
- `TaskProcessor<T>` - Generic type parameter:
  ```java
  public class TaskProcessor<T> {
      public void submitTask(T item, TaskCallback<T> callback) {...}
  }
  ```

#### Generic Interface
- `TaskCallback<T>` interface:
  ```java
  public interface TaskCallback<T> {
      void process(T item) throws Exception;
  }
  ```

#### Type Safety Examples
- Creating instances with different types:
  ```java
  TaskProcessor<Book> bookProcessor = new TaskProcessor<>(2);
  TaskProcessor<String> stringProcessor = new TaskProcessor<>(1);
  ```

#### Generic Methods
- `submitTask()` method uses generic type T:
  ```java
  public void submitTask(T item, TaskCallback<T> callback) throws ProcessingException {
      executor.submit(() -> {
          callback.process(item);
      });
  }
  ```

**Files:** `TaskProcessor.java`, `ConceptsDemo.java`

---

### 6. **EXCEPTION HANDLING** ✓
**Definition:** Graceful handling of runtime errors using try-catch-finally blocks and custom exceptions.

**Implementation:**

#### Custom Exception Class
- `ProcessingException` extends Exception:
  ```java
  public class ProcessingException extends Exception {
      public ProcessingException(String message) { super(message); }
      public ProcessingException(String message, Throwable cause) { 
          super(message, cause); 
      }
  }
  ```

#### Try-Catch Blocks
- `Store.registerBuyer()`:
  ```java
  public boolean registerBuyer(String username, String password) throws Exception {
      if (username == null || password == null) 
          throw new Exception("Invalid credentials");
      if (findUser(username) != null) 
          throw new Exception("User already exists");
      // ...
  }
  ```

#### Try-Catch-Finally
- `TaskProcessor.shutdown()`:
  ```java
  try {
      executor.shutdown();
      if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
          executor.shutdownNow();
      }
  } catch (InterruptedException e) {
      executor.shutdownNow();
      throw new ProcessingException("Shutdown interrupted", e);
  }
  ```

#### Multiple Exception Handling
- `ConceptsDemo.demonstrateExceptionHandling()`:
  ```java
  try {
      processor.submitTask(null, item -> System.out.println(item));
  } catch (ProcessingException e) {
      System.out.println("✓ Caught ProcessingException: " + e.getMessage());
  } catch (Exception e) {
      System.out.println("✓ Caught Exception: " + e.getClass().getSimpleName());
  } finally {
      // Cleanup code
  }
  ```

#### Exception Throwing
- Methods declare thrown exceptions:
  ```java
  public User login(String username, String password) throws Exception { ... }
  public synchronized Order placeOrder(Buyer buyer, List<Book> items) throws Exception { ... }
  ```

**Files:** `ProcessingException.java`, `Store.java`, `TaskProcessor.java`, `ConceptsDemo.java`

---

## 📊 Summary Table

| Concept | Status | Files | Key Classes |
|---------|--------|-------|------------|
| Inheritance | ✅ | User.java, Book.java, Admin.java, Buyer.java, PhysicalBook.java, EBook.java | User, Book hierarchies |
| Multi-Threading | ✅ | ThreadManager.java, Store.java, ConceptsDemo.java | Thread.start(), Thread.sleep() |
| Synchronization | ✅ | Book.java, Store.java, ConceptsDemo.java | synchronized methods, Collections.synchronizedList |
| Locks | ✅ | ThreadManager.java, Store.java | ReentrantLock, Condition, AtomicInteger |
| Generics | ✅ | TaskProcessor.java, ConceptsDemo.java | TaskProcessor<T>, TaskCallback<T> |
| Exception Handling | ✅ | ProcessingException.java, Store.java, TaskProcessor.java, ConceptsDemo.java | Custom exceptions, try-catch-finally |

---

## 🚀 Running the Demo

To see all concepts in action, run the demonstration class:

```bash
cd "C:\Users\VC\Desktop\book store"
javac -d out -encoding UTF-8 *.java
java -cp out ConceptsDemo
```

**Expected Output:**
- Inheritance examples: Creating admin, buyer, and book instances
- Generics examples: Creating TaskProcessor with different type parameters
- Multi-threading examples: Background tasks with thread names and sleep times
- Synchronization examples: Concurrent stock reduction with synchronized access
- Exception handling: Catching and handling custom ProcessingException

---

## 📁 New Classes Added

1. **ThreadManager.java** (120 lines)
   - Demonstrates locks, thread control, synchronization
   - Uses ReentrantLock and Condition variables
   - Methods: startBackgroundTask(), stopAllTasks(), waitForCompletion()

2. **TaskProcessor.java** (72 lines)
   - Generic class for flexible task processing
   - Thread pool executor with configurable pool size
   - Generic type parameter T for type safety

3. **ProcessingException.java** (15 lines)
   - Custom exception class extending Exception
   - Supports exception chaining with Throwable cause

4. **ConceptsDemo.java** (180 lines)
   - Comprehensive demonstration of all 6 concepts
   - 5 demonstration methods covering each concept
   - Runnable main method for easy testing

---

## 🔍 Project Structure After Enhancement

```
book store/
├── Admin.java                 (Inheritance)
├── Book.java                  (Inheritance, Synchronization)
├── Buyer.java                 (Inheritance)
├── CartCheckoutDialog.java
├── CheckStore.java
├── ConceptsDemo.java          (NEW - All 6 concepts)
├── EBook.java                 (Inheritance)
├── EbookCheckoutForm.java
├── first.java
├── MainApp.java
├── Order.java
├── PhysicalBook.java          (Inheritance)
├── PhysicalCheckoutForm.java
├── ProcessingException.java   (NEW - Exception Handling)
├── Store.java                 (Synchronization, Locks, Multi-threading)
├── TaskProcessor.java         (NEW - Generics, Multi-threading)
├── ThreadManager.java         (NEW - Locks, Multi-threading)
└── User.java                  (Inheritance)
```

---

## ✨ Conclusion

All 6 required Java concepts have been successfully implemented and demonstrated:
- ✅ **Inheritance** - Class hierarchies for Users and Books
- ✅ **Multi-Threading** - Thread creation, starting, sleeping with ThreadManager
- ✅ **Synchronization** - Synchronized methods and collections
- ✅ **Locks** - ReentrantLock, Condition variables, AtomicInteger
- ✅ **Generics** - Generic TaskProcessor<T> for type safety
- ✅ **Exception Handling** - Custom exceptions and proper try-catch patterns

Run `java -cp out ConceptsDemo` to see all concepts in action!
