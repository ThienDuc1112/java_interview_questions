# 10 Câu hỏi Java Concurrency nâng cao

Các câu hỏi Java Concurrency nâng cao, theo dạng phỏng vấn Senior Java Developer. Nội dung tập trung vào thread safety, Java Memory Model, synchronization, lock, atomic và concurrency bug thực tế.

---

## 1. `volatile` có đảm bảo thread safety không? Tại sao?

### Câu hỏi

Đoạn code sau có thread-safe không? Nếu không, tại sao?

```java
class Counter {
    private volatile int count = 0;

    public void increment() {
        count++;
    }
}
```

Nếu có 10 thread, mỗi thread gọi `increment()` 1000 lần, kết quả có luôn là 10.000 không?

### Trả lời

Không. `volatile` đảm bảo **visibility** và một số ordering guarantees, nhưng không đảm bảo tính atomic cho thao tác `count++`.

`count++` thực chất gồm 3 bước:

```java
int temp = count;  // Read
temp = temp + 1;   // Modify
count = temp;      // Write
```

Hai thread có thể cùng đọc giá trị 5, cùng tăng lên 6, rồi ghi 6. Một lần increment bị mất.

Ví dụ:

| Thread A        | Thread B        |
| --------------- | --------------- |
| Read count = 5  |                 |
|                 | Read count = 5  |
| Write count = 6 |                 |
|                 | Write count = 6 |

Kết quả cuối cùng là 6 thay vì 7.

### Cách sửa

Sử dụng `AtomicInteger`:

```java
private final AtomicInteger count = new AtomicInteger();

public void increment() {
    count.incrementAndGet();
}
```

Hoặc sử dụng `synchronized`.

---

## 2. Khác nhau giữa `synchronized` và `ReentrantLock`?

### Câu hỏi

Tại sao Java đã có `synchronized` nhưng vẫn cần `ReentrantLock`?

### Trả lời

Cả hai đều cung cấp mutual exclusion và khả năng visibility thông qua happens-before.

| Feature            | `synchronized`      | `ReentrantLock`         |
| ------------------ | ------------------- | ----------------------- |
| Lock/unlock        | Tự động             | Thủ công                |
| Reentrant          | Có                  | Có                      |
| Try lock           | Không               | Có                      |
| Timeout            | Không               | Có                      |
| Interruptible lock | Hạn chế             | Có                      |
| Fairness           | Không cấu hình được | Có thể cấu hình         |
| Condition          | `wait/notify`       | `Condition`             |
| Lock leak risk     | Thấp                | Cao hơn nếu quên unlock |

### Ví dụ

```java
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class JobScheduler {

    private final Queue<String> queue = new ArrayDeque<>();

    private final int capacity;

    // Fair lock
    private final ReentrantLock lock = new ReentrantLock(true);

    // Hai condition khác nhau
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public JobScheduler(int capacity) {
        this.capacity = capacity;
    }

    // Producer: Submit job với timeout
    public boolean submit(String job, long timeout, TimeUnit unit)
            throws InterruptedException {

        long timeoutNanos = unit.toNanos(timeout);
        long startTime = System.nanoTime();

        // 1. Chờ acquire lock, có timeout và interruptible
        if (!lock.tryLock(timeout, unit)) {
            System.out.println("Cannot acquire lock: " + job);
            return false;
        }

        try {
            // 2. Reentrant: gọi method cũng acquire cùng lock
            if (!hasCapacity()) {
                long remaining = timeoutNanos
                        - (System.nanoTime() - startTime);

                // 3. Chờ queue có capacity
                while (queue.size() >= capacity) {

                    if (remaining <= 0) {
                        System.out.println("Queue full: " + job);
                        return false;
                    }

                    remaining = notFull.awaitNanos(remaining);
                }
            }

            // 4. Thêm job
            queue.offer(job);

            System.out.println(
                    Thread.currentThread().getName()
                    + " submitted: " + job
            );

            // 5. Báo cho consumer rằng queue không còn rỗng
            notEmpty.signal();

            return true;

        } finally {
            lock.unlock();
        }
    }

    // Consumer: Lấy job, interruptible
    public String take() throws InterruptedException {

        // Có thể interrupt thread khi đang chờ acquire lock
        lock.lockInterruptibly();

        try {
            while (queue.isEmpty()) {

                // Queue rỗng -> release lock và chờ
                notEmpty.await();
            }

            String job = queue.poll();

            // Queue vừa có chỗ trống -> báo producer
            notFull.signal();

            System.out.println(
                    Thread.currentThread().getName()
                    + " consumed: " + job
            );

            return job;

        } finally {
            lock.unlock();
        }
    }

    // Method này cũng acquire lock
    private boolean hasCapacity() {

        lock.lock();

        try {
            return queue.size() < capacity;
        } finally {
            lock.unlock();
        }
    }

    public int size() {

        lock.lock();

        try {
            return queue.size();
        } finally {
            lock.unlock();
        }
    }
}

import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) throws InterruptedException {

        JobScheduler scheduler = new JobScheduler(2);

        // Consumer
        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    String job = scheduler.take();

                    // Giả lập xử lý job
                    Thread.sleep(1000);

                    System.out.println("Completed: " + job);
                }
            } catch (InterruptedException e) {
                System.out.println("Consumer shutdown");
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        consumer.start();

        // Producer
        Thread producer = new Thread(() -> {
            try {
                scheduler.submit("Job-1", 2, TimeUnit.SECONDS);
                scheduler.submit("Job-2", 2, TimeUnit.SECONDS);
                scheduler.submit("Job-3", 2, TimeUnit.SECONDS);
                scheduler.submit("Job-4", 2, TimeUnit.SECONDS);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        producer.start();

        producer.join();

        // Shutdown consumer
        consumer.interrupt();
    }
}
```

# Những đặc tính `ReentrantLock` được sử dụng

## A. Fairness

```java
private final ReentrantLock lock = new ReentrantLock(true);
```

Tham số `true` yêu cầu **fair lock**.

Giả sử nhiều Producer cùng chờ lock:

```text
Producer-1 ─┐
Producer-2 ─┼── Waiting for lock
Producer-3 ─┘
              ↓
          Lock released
              ↓
        Producer-1
        Producer-2
        Producer-3
```

Fair lock cố gắng cấp lock theo thứ tự các thread đã chờ lâu.

Nếu đổi thành:

```java
new ReentrantLock(false);
```

Thì lock non-fair, thread mới có thể chen vào trước những thread đang chờ.

---

## B. Try lock với timeout

```java
if (!lock.tryLock(timeout, unit)) {
    return false;
}
```

Nếu lock đang bị thread khác giữ, Producer chỉ chờ tối đa thời gian được cấu hình.

Ví dụ:

```java
scheduler.submit("Job-1", 2, TimeUnit.SECONDS);
```

Nếu không thể acquire lock trong 2 giây, method trả về `false`.

Điều này hữu ích cho hệ thống cần kiểm soát latency, tránh request bị block quá lâu.

---

## C. Interruptible lock

```java
lock.lockInterruptibly();
```

Trong `take()`:

```java
lock.lockInterruptibly();

try {
    while (queue.isEmpty()) {
        notEmpty.await();
    }
} finally {
    lock.unlock();
}
```

Nếu Consumer đang chờ lock hoặc chờ queue có job, ta có thể interrupt:

```java
consumer.interrupt();
```

Consumer có thể thoát ra và thực hiện shutdown.

Đây là cơ chế hữu ích khi ứng dụng cần:

- Shutdown worker.
- Cancel task.
- Timeout xử lý.
- Không giữ thread chờ vô thời hạn.

---

## D. Condition – Hai loại thread chờ hai điều kiện khác nhau

```java
private final Condition notEmpty = lock.newCondition();
private final Condition notFull = lock.newCondition();
```

Ta có hai nhóm thread:

| Thread   | Điều kiện chờ      | Condition  |
| -------- | ------------------ | ---------- |
| Consumer | Queue có job       | `notEmpty` |
| Producer | Queue còn capacity | `notFull`  |

### Consumer

```java
while (queue.isEmpty()) {
    notEmpty.await();
}
```

Khi queue rỗng, Consumer release lock và chờ.

Khi Producer thêm job:

```java
notEmpty.signal();
```

Consumer được đánh thức, reacquire lock rồi kiểm tra lại điều kiện.

### Producer

```java
while (queue.size() >= capacity) {
    notFull.await();
}
```

Khi queue đầy, Producer release lock và chờ.

Khi Consumer lấy job:

```java
notFull.signal();
```

Producer được đánh thức để thử thêm job.

### Luồng Producer – Consumer

```text
                  Producer
                     |
                     v
                Submit job
                     |
                     v
          +--------------------+
          |       Queue        |
          |                    |
          |    Capacity = 2    |
          +--------------------+
              |           |
              |           |
          notEmpty      notFull
          Signal        Signal
              |           |
              v           v
          Consumer     Producer
              |
              v
           Take job
```

Đây là một trong những ứng dụng thực tế quan trọng nhất của `Condition`.

---

## E. Reentrant – Method gọi method khác cùng acquire lock

Trong code:

```java
public boolean submit(...) {
    lock.lock();

    try {
        if (!hasCapacity()) {
            // ...
        }

    } finally {
        lock.unlock();
    }
}
```

Method `hasCapacity()`:

```java
private boolean hasCapacity() {
    lock.lock();

    try {
        return queue.size() < capacity;
    } finally {
        lock.unlock();
    }
}
```

### Luồng hoạt động

```text
Producer gọi submit()
        |
        v
lock.lock()          Lock count = 1
        |
        v
hasCapacity()
        |
        v
lock.lock()          Lock count = 2
        |
        v
hasCapacity kết thúc
        |
        v
unlock()             Lock count = 1
        |
        v
submit kết thúc
        |
        v
unlock()             Lock count = 0
```

Thread đang sở hữu lock có thể acquire lại lock đó. Vì thế, `hasCapacity()` không bị deadlock khi được gọi từ `submit()`.

---

## 3. Deadlock xảy ra như thế nào? Làm sao tránh?

### Câu hỏi

Code sau có thể xảy ra deadlock không?

```java
Object lockA = new Object();
Object lockB = new Object();

Thread t1 = new Thread(() -> {
    synchronized (lockA) {
        synchronized (lockB) {
            System.out.println("Thread 1");
        }
    }
});

Thread t2 = new Thread(() -> {
    synchronized (lockB) {
        synchronized (lockA) {
            System.out.println("Thread 2");
        }
    }
});
```

### Trả lời

Có. Nếu:

- Thread 1 giữ `lockA`, chờ `lockB`.
- Thread 2 giữ `lockB`, chờ `lockA`.

Cả hai đều chờ nhau vô hạn.

Deadlock xảy ra khi có đủ 4 điều kiện Coffman:

1. Mutual exclusion
2. Hold and wait
3. No preemption
4. Circular wait

### Cách khắc phục

Thống nhất thứ tự lock.

```java
// Cả hai thread đều lock A trước, sau đó lock B
synchronized (lockA) {
    synchronized (lockB) {
        // ...
    }
}
```

Hoặc sử dụng `tryLock()` với timeout để tránh chờ vô hạn.

---

## 4. `sleep()`, `wait()` và `yield()` khác nhau như thế nào?

### Câu hỏi

Khi một thread đang giữ monitor lock, gọi `Thread.sleep()` hoặc `Object.wait()` thì lock có được giải phóng không?

### Trả lời

| Method           | Giải phóng lock?               | Mục đích                             |
| ---------------- | ------------------------------ | ------------------------------------ |
| `Thread.sleep()` | Không                          | Tạm dừng thread                      |
| `Object.wait()`  | Có, monitor lock của object đó | Chờ điều kiện                        |
| `Thread.yield()` | Không                          | Gợi ý scheduler cho thread khác chạy |

### Ví dụ `sleep()`

```java
synchronized (lock) {
    Thread.sleep(1000);
}
```

Thread ngủ 1 giây nhưng vẫn giữ `lock`. Thread khác muốn vào synchronized block trên cùng object vẫn phải chờ.

### Ví dụ `wait()`

```java
synchronized (lock) {
    lock.wait();
}
```

Thread gọi `wait()` sẽ giải phóng monitor lock và chuyển sang trạng thái chờ. Nó chỉ tiếp tục sau khi được notify, rồi reacquire lock.

### Lưu ý

`wait()` nên luôn nằm trong vòng lặp kiểm tra condition:

```java
synchronized (lock) {
    while (!condition) {
        lock.wait();
    }
}
```

Không nên dùng `if` vì có thể xảy ra spurious wakeup.

---

## 5. Java Memory Model: Happens-before là gì?

### Câu hỏi

Code sau có đảm bảo thread B nhìn thấy giá trị `ready = true` và `number = 42` không?

```java
class Example {
    int number = 0;
    boolean ready = false;

    void writer() {
        number = 42;
        ready = true;
    }

    void reader() {
        if (ready) {
            System.out.println(number);
        }
    }
}
```

### Trả lời

Không có đảm bảo.

Do `number` và `ready` không được đồng bộ, thread B có thể nhìn thấy:

- `ready = false`
- Hoặc `ready = true` nhưng `number` chưa nhìn thấy giá trị mới theo Java Memory Model.

### Cách sửa

```java
class Example {
    int number = 0;
    volatile boolean ready = false;

    void writer() {
        number = 42;
        ready = true;
    }

    void reader() {
        if (ready) {
            System.out.println(number);
        }
    }
}
```

Khi thread A ghi `ready = true`, và thread B đọc được `ready = true`, các thao tác trước volatile write được đảm bảo visibility đối với thread B thông qua happens-before.

### Quy tắc cần nhớ

- Unlock monitor happens-before lock monitor tiếp theo trên cùng monitor.
- Volatile write happens-before volatile read tương ứng.
- `Thread.start()` happens-before các hành động trong thread mới.
- Các hành động trong thread happens-before thread khác return thành công từ `join()`.

---

## 6. `ConcurrentHashMap` có thread-safe nhưng các thao tác nhiều bước có thread-safe không?

### Câu hỏi

Đoạn code này có an toàn không?

```java
ConcurrentHashMap<String, Integer> map =
        new ConcurrentHashMap<>();

if (!map.containsKey("A")) {
    map.put("A", 1);
}
```

Nếu nhiều thread cùng thực hiện, có đảm bảo key `"A"` chỉ được khởi tạo một lần không?

### Trả lời

Không.

Mặc dù từng operation `containsKey()` và `put()` đều thread-safe, nhưng toàn bộ chuỗi thao tác không atomic.

Hai thread có thể cùng thực hiện:

1. Thread A: `containsKey("A")` → false.
2. Thread B: `containsKey("A")` → false.
3. Thread A: `put("A", 1)`.
4. Thread B: `put("A", 1)`.

Nếu giá trị khởi tạo đơn giản là `1` thì có thể chưa gây ra hậu quả, nhưng nếu initialization phức tạp, có side effects hoặc tốn tài nguyên thì vấn đề trở nên nghiêm trọng.

### Cách sửa

```java
map.putIfAbsent("A", 1);
```

Hoặc:

```java
map.computeIfAbsent("A", key -> {
    return createValue();
});
```

`computeIfAbsent()` phù hợp với pattern kiểm tra và khởi tạo value một cách atomic.

---

## 7. `AtomicInteger` hoạt động như thế nào? CAS là gì?

### Câu hỏi

Tại sao `AtomicInteger.incrementAndGet()` thread-safe mà không cần `synchronized`?

### Trả lời

Các atomic classes thường sử dụng cơ chế **CAS (Compare-And-Swap)**.

CAS có 3 giá trị:

- `expectedValue`: Giá trị kỳ vọng hiện tại.
- `newValue`: Giá trị muốn cập nhật.
- `currentValue`: Giá trị thực tế đang tồn tại.

Logic:

```text
Nếu currentValue == expectedValue:
    cập nhật currentValue = newValue
    trả về thành công
Ngược lại:
    thất bại
```

### Ví dụ

```java
AtomicInteger counter = new AtomicInteger(5);

counter.compareAndSet(5, 6);
```

Nếu giá trị hiện tại là 5, nó được cập nhật thành 6.

Nếu một thread khác đã cập nhật thành 7 trước đó, CAS thất bại vì giá trị không còn là 5.

Thread có thể retry cho đến khi thành công.

### Ưu điểm

Tránh sử dụng lock trong các thao tác atomic đơn giản, giảm contention trong nhiều trường hợp.

### Nhược điểm

CAS retry liên tục có thể gây CPU overhead khi contention cao.

---

## 8. Thread pool có thể gây deadlock không?

### Câu hỏi

Đoạn code sau có thể bị deadlock không?

```java
ExecutorService executor = Executors.newSingleThreadExecutor();

Future<Integer> future = executor.submit(() -> {
    Future<Integer> inner = executor.submit(() -> 10);

    return inner.get();
});

System.out.println(future.get());
```

### Trả lời

Có. Đây là một dạng thread starvation deadlock.

### Diễn biến

1. Executor chỉ có một worker thread.
2. Task ngoài chiếm worker thread.
3. Task ngoài submit task bên trong vào cùng executor.
4. Task ngoài gọi `inner.get()` và chờ.
5. Task bên trong nằm trong queue nhưng không có worker nào thực hiện.

Vì worker duy nhất đang bị block bởi task ngoài, task bên trong không bao giờ chạy.

### Minh họa

```text
Worker thread
    |
    +-- Task Outer
            |
            +-- Chờ Future Inner
                    |
                    +-- BLOCKED

Task queue
    |
    +-- Task Inner
            |
            +-- Chờ worker rảnh
```

Kết quả: chờ lẫn nhau vô hạn.

### Cách khắc phục

- Không block worker để chờ task khác trong cùng pool có giới hạn.
- Tách executor cho các công việc khác nhau.
- Sử dụng CompletableFuture theo hướng non-blocking.
- Thiết kế lại dependency giữa các task.

---

## 9. `CompletableFuture`: `thenApply()`, `thenCompose()` và `thenCombine()` khác nhau thế nào?

### Câu hỏi

Khi xử lý asynchronous, trường hợp nào nên sử dụng `thenApply`, `thenCompose`, `thenCombine`?

### Trả lời

### `thenApply()`

Transform kết quả của một future.

```java
CompletableFuture<Integer> future =
    CompletableFuture.supplyAsync(() -> 10)
        .thenApply(value -> value * 2);

// Result: 20
```

Tương tự map trong functional programming.

### `thenCompose()`

Dùng khi function tiếp theo cũng trả về `CompletableFuture`, và muốn flatten các future lồng nhau.

```java
CompletableFuture<User> userFuture =
    getUserId()
        .thenCompose(id -> getUser(id));
```

Nếu dùng `thenApply()`:

```java
CompletableFuture<CompletableFuture<User>> nested =
    getUserId()
        .thenApply(id -> getUser(id));
```

Kết quả sẽ bị nested future.

### `thenCombine()`

Dùng khi hai future độc lập cần chạy song song và kết hợp kết quả.

```java
CompletableFuture<Integer> a =
    CompletableFuture.supplyAsync(() -> 10);

CompletableFuture<Integer> b =
    CompletableFuture.supplyAsync(() -> 20);

CompletableFuture<Integer> result =
    a.thenCombine(b, Integer::sum);

// Result: 30
```

### Bảng so sánh

| Method        | Chức năng                     |
| ------------- | ----------------------------- |
| `thenApply`   | Transform value               |
| `thenCompose` | Chain async operation         |
| `thenCombine` | Combine 2 independent futures |

---

## 10. Vì sao Double-Checked Locking cần `volatile`?

### Câu hỏi

Singleton implementation sau có an toàn không?

```java
class Singleton {
    private static Singleton instance;

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

### Trả lời

Không an toàn trong Java Memory Model nếu `instance` không được khai báo `volatile`.

```java
private static volatile Singleton instance;
```

### Lý do

Việc khởi tạo object có thể được nhìn theo các bước:

```text
1. Allocate memory
2. Initialize object
3. Assign reference to instance
```

Do compiler hoặc CPU reordering, về mặt lý thuyết các thao tác có thể được quan sát theo thứ tự không mong muốn nếu không có memory barrier phù hợp.

Thread khác có thể nhìn thấy `instance != null` nhưng object chưa được fully initialized.

Khai báo `volatile` đảm bảo visibility và ngăn những reorderings không an toàn liên quan đến volatile publication.

### Implementation đúng

```java
class Singleton {
    private static volatile Singleton instance;

    private Singleton() {}

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

### Cách khác: Initialization-on-demand holder

Trong Java hiện đại, nếu không cần lazy initialization phức tạp, có thể sử dụng Initialization-on-demand holder:

```java
class Singleton {
    private Singleton() {}

    private static class Holder {
        static final Singleton INSTANCE = new Singleton();
    }

    public static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

Cách này đơn giản, thread-safe và lazy initialization nhờ cơ chế class initialization của JVM.

---
