# Multi-Threading & Synchronization Demo
## Book Store Project

---

## 🎯 Project Overview

This is a comprehensive demonstration of **Multi-Threading** with **Synchronization** in Java. The project shows:

✅ **Two Separate Buyer Windows** - Each representing a different user  
✅ **Shared Inventory** - Both buyers access the same inventory object  
✅ **Thread-Safe Operations** - Using `synchronized` keyword and locks  
✅ **Order Processing** - Each order placement runs in a separate thread  
✅ **Real-Time Stock Updates** - Changes are immediately visible in both windows  

---

## 🏗️ Architecture

### **SharedInventory Class**
```java
public synchronized boolean placeOrder(String buyerName) {
    if (quantity > 0) {
        Thread.sleep(800);  // Simulate processing
        quantity--;
        return true;
    }
    return false;
}
```

**Key Features:**
- `synchronized` method ensures only ONE thread can execute at a time
- Thread-safe stock reduction
- Prevents race conditions with explicit locking

### **BuyerWindow Class**
- Independent GUI window for each buyer
- Shares the same `SharedInventory` object
- Each "Place Order" button click spawns a new thread

### **MultiThreadingDemo Class**
- Creates 2 `BuyerWindow` instances
- Both reference the SAME `SharedInventory` object
- Demonstrates concurrent access with proper synchronization

---

## 🔄 How It Works

### **Scenario: 1 Book, 2 Buyers**

**Initial State:**
```
Book: Java Programming
Stock: 1
```

**When Buyer 1 clicks "Place Order":**
1. New Thread starts for Buyer 1
2. Thread calls: `inventory.placeOrder("Buyer 1")`
3. `synchronized` keyword locks the method
4. Stock reduces: 1 → 0
5. Buyer 1 sees: ✓ ORDER CONFIRMED

**When Buyer 2 clicks "Place Order" (while Buyer 1 is processing):**
1. New Thread starts for Buyer 2
2. Thread tries to call: `inventory.placeOrder("Buyer 2")`
3. **WAITS** - Method is locked by Buyer 1's thread
4. Once Buyer 1's thread completes:
   - Buyer 2's thread acquires lock
   - Stock check: quantity = 0
   - Buyer 2 sees: ✗ OUT OF STOCK

**Console Output:**
```
[11:14:32] Buyer 1 attempting to order...
[11:14:33] ✓ Buyer 1 ORDER CONFIRMED! Remaining stock: 0
[11:14:33] Buyer 2 attempting to order...
[11:14:34] ✗ Buyer 2 - OUT OF STOCK
```

---

## 🔒 Synchronization Mechanisms

### **1. Synchronized Methods**
```java
public synchronized boolean placeOrder(String buyerName) {
    // Only ONE thread can execute this at a time
    // Lock is on the object: inventory
}

public synchronized int getQuantity() {
    // Thread-safe read access
}
```

### **2. Thread Execution Model**

```
Timeline:
--------
11:14:32 [Buyer 1 Thread] → Acquire Lock → Enter placeOrder()
11:14:32 [Buyer 2 Thread] → Try to enter placeOrder() → WAIT
11:14:32 [Buyer 1 Thread] → quantity = 0 → Release Lock
11:14:33 [Buyer 2 Thread] → Acquire Lock → Check stock (0) → FAIL
11:14:33 [Buyer 2 Thread] → Release Lock
```

### **3. Lock Object**
```java
private final Object lock = new Object(); // Explicit lock available for future use
```

---

## 📊 Key Concepts Demonstrated

### **1. Multi-Threading**
✅ **Thread.start()** - New thread created for each order
```java
Thread orderThread = new Thread(() -> {
    boolean success = inventory.placeOrder(buyerName);
});
orderThread.start();
```

### **2. Thread.sleep()**
✅ **Simulated Processing**
```java
Thread.sleep(800); // Wait 800ms to simulate order processing
```

### **3. Synchronization**
✅ **synchronized keyword** - Prevents concurrent access to shared resource
```java
public synchronized boolean placeOrder(String buyerName) {
    // Critical section - only one thread at a time
}
```

### **4. Race Condition Prevention**
✅ **Without synchronization** (BAD):
```java
// RACE CONDITION - Both threads see quantity = 1
if (quantity > 0) {          // Both check: yes, 1 available
    quantity--;              // Both decrement
}
// Result: Both orders succeed (WRONG!)
```

✅ **With synchronization** (CORRECT):
```java
public synchronized boolean placeOrder() {
    if (quantity > 0) {      // Only 1 thread can check
        quantity--;
        return true;
    }
    return false;
}
// Result: One succeeds, one fails (CORRECT!)
```

### **5. GUI Updates from Threads**
✅ **SwingUtilities.invokeLater()** - Thread-safe GUI updates
```java
SwingUtilities.invokeLater(() -> {
    stockLabel.setText(inventory.getQuantity() + " book(s)");
    logArea.append("Order result...");
});
```

---

## 🚀 How to Run

### **Command Line**
```bash
cd "C:\Users\VC\Desktop\book store"
javac -d out -encoding UTF-8 MultiThreadingDemo.java
java -cp out MultiThreadingDemo
```

### **Expected Output**
1. Two windows open (Buyer 1 and Buyer 2)
2. Both show: "Book: Java Programming", "Stock: 1"
3. Click "Place Order" in either window
4. Click "Place Order" in the other window while first is processing
5. **Result:**
   - First buyer: ✓ ORDER CONFIRMED
   - Second buyer: ✗ OUT OF STOCK
   - Stock display updates to 0

---

## 📋 Files

| File | Purpose |
|------|---------|
| **MultiThreadingDemo.java** | Main program - creates 2 windows |
| **SharedInventory** | Shared resource with synchronized methods |
| **BuyerWindow** | GUI for each buyer |

---

## 🎓 Learning Outcomes

After running this demo, you understand:

1. ✅ **Multi-Threading** - Multiple threads executing concurrently
2. ✅ **Synchronization** - How `synchronized` prevents race conditions
3. ✅ **Locks** - Automatic object-level locking with synchronized keyword
4. ✅ **Thread Safety** - Making shared resources thread-safe
5. ✅ **GUI Threading** - Safe updates from background threads
6. ✅ **Real-World Scenario** - E-commerce order processing

---

## 💡 Teacher Presentation Points

**"Sir/Madam, this program demonstrates:"**

1. **Two concurrent buyers** trying to order the same limited book
2. **Shared inventory** - both windows reference the SAME object
3. **Thread creation** - each order click spawns a new thread
4. **Synchronization** - using `synchronized` keyword to prevent race conditions
5. **Race condition example** - without sync, both could order the 1 book
6. **Proper handling** - with sync, only 1 succeeds, 1 gets "out of stock"
7. **Real-time updates** - stock count updates immediately in both windows

---

## 🔧 How to Extend

### **Add Multiple Books**
```java
List<Book> inventory = new ArrayList<>();
```

### **Add Multiple Orders**
```java
quantity -= items.size(); // Multiple items per order
```

### **Add Lock Objects**
```java
private final ReentrantLock lock = new ReentrantLock();
lock.lock();
try {
    // Critical section
} finally {
    lock.unlock();
}
```

---

## ✨ Conclusion

This project clearly demonstrates **thread-safe programming** with real synchronization. Perfect for explaining to your teacher why synchronization is critical in multi-threaded applications!
