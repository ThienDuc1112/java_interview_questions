# Java Concurrency & Multithreading

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c04"></a>

## Interview Chain 04 · Nhiều người cùng cập nhật tồn kho

**Mục tiêu** — Tách khả năng quan sát, tính nguyên tử và khả năng tiến triển.

**Kiến thức cần đánh giá** — Volatile · Happens-before · CAS · ConcurrentHashMap · ReadWriteLock · ReentrantLock · Deadlock · Livelock và starvation.

**Độ khó** — Junior → Middle → Senior

---

<a id="c04q1"></a>

### Q1. Volatile

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối visibility và atomicity với đọc sửa ghi.

**Interviewer hỏi**

volatile và synchronized bảo vệ điều gì? Giả sử hai luồng đọc count bằng 7 rồi cùng thực hiện count++.

**Expected Answer**

volatile đảm bảo khả năng quan sát và thứ tự bộ nhớ liên quan đến biến đó. synchronized còn loại trừ lẫn nhau trên cùng monitor. Cả hai có thể ghi 8 vì đọc, cộng và ghi là các bước riêng.

**Giải thích chi tiết**

Em sẽ dùng AtomicInteger.incrementAndGet hoặc khóa cả đoạn cập nhật nhiều trường. Kết quả đọc sau khi forEach hoàn tất. Ở đây có thể kể một lịch thực thi cụ thể. A đọc 7, B cũng đọc 7, A ghi 8 rồi B ghi 8. Dùng synchronized trên cùng monitor cho toàn bộ phép tăng loại bỏ lượt xen giữa này.

**Ví dụ thực hành**

```java
var count = new AtomicInteger();
IntStream.range(0, 10_000).parallel()
    .forEach(i -> count.incrementAndGet());
System.out.println(count.get()); // 10000
```

**Kiểm chứng** — Cho nhiều worker cùng bắt đầu và đối chiếu tổng sau khi tất cả hoàn tất.

**Key Points**

- Visibility và atomicity
- Đọc sửa ghi

**Common Mistakes**

- Đánh dấu count là volatile. Một lần đọc mới vẫn có thể xảy ra trước khi luồng kia ghi.

**Góc nhìn khi triển khai** — Một biến atomic vẫn chưa đủ nếu phải giữ đồng thời quy tắc giữa hai biến số dư.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đọc sửa ghi, chuyển sang [Q2](#c04q2) để xét thứ tự công bố.

---

<a id="c04q2"></a>

### Q2. Happens-before

**Level** — Junior

**Liên kết với Q1** — Volatile không cứu được phép tăng nhưng có thể dùng làm tín hiệu công bố dữ liệu.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thứ tự công bố với happens-before.

**Interviewer hỏi**

Java Memory Model giúp lý giải việc công bố dữ liệu thế nào? Giả sử luồng ghi đặt ready trước rồi mới gán payload.

**Expected Answer**

Ghi vào cờ volatile và lần đọc cờ đó sau ghi tạo quan hệ happens-before cho những thao tác trước khi công bố. Luồng đọc có thể thấy ready nhưng payload vẫn chưa có.

**Giải thích chi tiết**

Em sẽ ghi payload trước cờ và chỉ đọc sau khi quan sát cờ true trong luồng công bố một lần. Với một lần công bố, bên đọc thấy true sẽ thấy cả giá trị OK.

**Ví dụ thực hành**

```java
private String payload;
private volatile boolean ready;

void publish() { payload = "OK"; ready = true; }
String read() { return ready ? payload : "WAIT"; }
```

**Kiểm chứng** — Kiểm tra thứ tự ghi đọc trong mã và chạy stress test tìm trạng thái ready nhưng thiếu payload.

**Key Points**

- Thứ tự công bố
- Happens-before

**Common Mistakes**

- Thêm sleep cho luồng đọc. Thời gian trôi qua không tạo quan hệ đồng bộ bộ nhớ.

**Góc nhìn khi triển khai** — Giao thức này không giải quyết nhiều lần cập nhật liên tiếp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được happens-before, chuyển sang [Q3](#c04q3) để xét CAS thất bại.

---

<a id="c04q3"></a>

### Q3. CAS

**Level** — Middle

**Liên kết với Q2** — Một cờ báo sẵn sàng không giải quyết được hai bên cùng cập nhật snapshot.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối CAS thất bại với tính lại từ bản mới.

**Interviewer hỏi**

AtomicReference cập nhật có điều kiện ra sao? Giả sử hai luồng cùng tính trạng thái mới từ một snapshot và một luồng đã thay nó.

**Expected Answer**

compareAndSet chỉ thay tham chiếu khi giá trị hiện tại vẫn là tham chiếu kỳ vọng. CAS của luồng còn lại thất bại nên phải tính lại từ trạng thái mới.

**Giải thích chi tiết**

Em sẽ giữ phép tính thuần túy và tách việc phát thông báo khỏi vòng thử lại. Với record Balance(int amount), nếu won là false thì cần đọc lại trước khi cộng 5.

**Ví dụ thực hành**

```java
var ref = new AtomicReference<>(new Balance(100));
Balance old = ref.get();
boolean won = ref.compareAndSet(old, new Balance(old.amount() + 5));
```

**Kiểm chứng** — Ép hai luồng đọc cùng snapshot rồi đếm số cập nhật thành công và thông báo.

**Key Points**

- CAS thất bại
- Tính lại từ bản mới

**Common Mistakes**

- Gửi email trong hàm updateAndGet. Hàm cập nhật có thể được gọi nhiều lần khi tranh chấp.

**Góc nhìn khi triển khai** — Gửi thông báo sau CAS vẫn cần xử lý khả năng tiến trình dừng giữa hai bước.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tính lại từ bản mới, chuyển sang [Q4](#c04q4) để xét khởi tạo theo khóa.

---

<a id="c04q4"></a>

### Q4. ConcurrentHashMap

**Level** — Middle

**Liên kết với Q3** — Một giá trị atomic chưa trả lời cách tạo bộ đếm cho từng mã hàng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khởi tạo theo khóa với cập nhật giá trị bên trong.

**Interviewer hỏi**

Map an toàn luồng có bảo vệ cả chuỗi thao tác không? Giả sử hai worker cùng thấy containsKey trả false rồi cùng put.

**Expected Answer**

Mỗi thao tác riêng được bảo vệ nhưng một luồng khác có thể chen vào giữa hai lần gọi. Giá trị ghi sau có thể đè kết quả trước và cả hai đã làm việc thừa.

**Giải thích chi tiết**

Em sẽ dùng computeIfAbsent cho phép tính ngắn và quản lý tác vụ chậm bằng future dùng chung có xử lý lỗi. Map chịu trách nhiệm khởi tạo bộ đếm.

**Ví dụ thực hành**

```java
var counters = new ConcurrentHashMap<String, LongAdder>();
counters.computeIfAbsent(key, k -> new LongAdder()).increment();
```

**Kiểm chứng** — Gửi đồng thời cùng khóa, đếm lần tạo thành công và thử lại sau lần tạo lỗi.

**Key Points**

- Khởi tạo theo khóa
- Cập nhật giá trị bên trong

**Common Mistakes**

- Gọi dịch vụ rất chậm ngay trong computeIfAbsent. Những cập nhật liên quan có thể bị chặn trong lúc tính.

**Góc nhìn khi triển khai** — LongAdder xử lý tăng đồng thời, còn sum khi ghi đang diễn ra chỉ thích hợp cho thống kê gần đúng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cập nhật giá trị bên trong, chuyển sang [Q5](#c04q5) để xét nhả khóa trước khi đổi chế độ.

---

<a id="c04q5"></a>

### Q5. ReadWriteLock

**Level** — Middle

**Liên kết với Q4** — Nếu giá trị thiếu phải nạp lại, có lúc cần phối hợp nhiều lần đọc với một lần ghi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối nhả khóa trước khi đổi chế độ với kiểm tra lại điều kiện.

**Interviewer hỏi**

Khóa đọc ghi phù hợp khi nào? Giả sử hai luồng giữ read lock rồi cùng chờ nâng lên write lock với ReentrantReadWriteLock.

**Expected Answer**

Nhiều bên có thể đọc cùng lúc, còn bên ghi cần quyền độc quyền nên có lợi khi đọc nhiều và đủ tốn công. Cả hai có thể chờ vô hạn vì vẫn còn người đọc.

**Giải thích chi tiết**

Em sẽ nhả khóa đọc, lấy khóa ghi và kiểm tra lại điều kiện trước khi sửa. computeIfAbsent kiểm tra lại dưới khóa ghi.

**Ví dụ thực hành**

```java
rw.readLock().lock();
try {
    if (cache.containsKey(id)) return cache.get(id);
} finally { rw.readLock().unlock(); }
rw.writeLock().lock();
try { return cache.computeIfAbsent(id, this::loadLocal); }
finally { rw.writeLock().unlock(); }
```

**Kiểm chứng** — Cho hai worker cùng phát hiện cache thiếu rồi đếm số lần nạp thật.

**Key Points**

- Nhả khóa trước khi đổi chế độ
- Kiểm tra lại điều kiện

**Common Mistakes**

- Nhả khóa đọc rồi ghi ngay kết quả đã tính. Dữ liệu có thể đổi trong khoảng chuyển khóa.

**Góc nhìn khi triển khai** — Ví dụ giả định loadLocal nhanh và không trả null, vì mọi độc giả phải đợi trong lúc nạp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được kiểm tra lại điều kiện, chuyển sang [Q6](#c04q6) để xét tryLock có thời hạn.

---

<a id="c04q6"></a>

### Q6. ReentrantLock

**Level** — Middle

**Liên kết với Q5** — Có thể chờ khóa đúng cách mà vẫn vượt hạn trả lời của API.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tryLock có thời hạn với quyền sở hữu khi unlock.

**Interviewer hỏi**

Khi nào em cần khóa tường minh? Giả sử tryLock trả false mà finally vẫn unlock.

**Expected Answer**

ReentrantLock hỗ trợ thử lấy khóa có thời hạn và chờ có thể ngắt, hữu ích khi request có hạn xử lý. Luồng chưa sở hữu khóa sẽ gặp IllegalMonitorStateException.

**Giải thích chi tiết**

Em sẽ chỉ vào try/finally sau khi lấy được khóa và trả kết quả bận nếu hết hạn. Nhánh hết hạn thoát trước khối try.

**Ví dụ thực hành**

```java
if (!lock.tryLock(100, TimeUnit.MILLISECONDS)) return false;
try {
    update();
    return true;
} finally {
    lock.unlock();
}
```

**Kiểm chứng** — Giữ khóa ở worker khác, thử timeout rồi gây lỗi trong vùng khóa và thử lấy lại.

**Key Points**

- TryLock có thời hạn
- Quyền sở hữu khi unlock

**Common Mistakes**

- Chỉ unlock ở cuối nhánh thành công. Ngoại lệ giữa chừng có thể làm khóa bị giữ mãi.

**Góc nhìn khi triển khai** — Nếu update ném lỗi thì finally vẫn trả khóa cho luồng tiếp theo.

**Follow-up Trigger** — Khi ứng viên đã giải thích được quyền sở hữu khi unlock, chuyển sang [Q7](#c04q7) để xét vòng chờ.

---

<a id="c04q7"></a>

### Q7. Deadlock

**Level** — Middle

**Liên kết với Q6** — Thao tác chuyển kho buộc lấy hai khóa, mỗi khóa riêng lẻ đều hoạt động đúng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối vòng chờ với thứ tự lấy khóa toàn cục.

**Interviewer hỏi**

Hai giao dịch chuyển tiền trong JVM có thể kẹt nhau thế nào? Giả sử A khóa ví 1 rồi đợi ví 2 còn B làm ngược lại.

**Expected Answer**

Mỗi luồng giữ một khóa rồi đợi khóa do bên kia giữ nên hình thành vòng chờ. Cả hai đứng yên dù CPU thấp và không có thao tác I/O.

**Giải thích chi tiết**

Em sẽ luôn lấy khóa theo thứ tự ID ví và xử lý riêng trường hợp cùng ví. Mỗi ID cần tương ứng một đối tượng khóa dùng chung trong JVM.

**Ví dụ thực hành**

```java
if (a.id() == b.id()) return;
Account first = a.id() < b.id() ? a : b;
Account second = first == a ? b : a;
synchronized (first) {
    synchronized (second) { transferLocked(a, b, amount); }
}
```

**Kiểm chứng** — Đối chiếu chủ khóa trong thread dump rồi chạy chuyển hai chiều với hạn chờ.

**Key Points**

- Vòng chờ
- Thứ tự lấy khóa toàn cục

**Common Mistakes**

- Tăng kích thước pool. Các worker mới vẫn mắc kẹt khi cần hai khóa đó.

**Góc nhìn khi triển khai** — Nếu hai request tạo hai bản Account khác nhau cho cùng ID, nên đưa bảo vệ xuống database.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thứ tự lấy khóa toàn cục, chuyển sang [Q8](#c04q8) để xét tiến triển toàn hệ thống.

---

<a id="c04q8"></a>

### Q8. Livelock và starvation

**Level** — Senior

**Liên kết với Q7** — Phá vòng chờ bằng cách cùng nhường chưa bảo đảm có bên hoàn tất.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tiến triển toàn hệ thống với công bằng từng luồng.

**Interviewer hỏi**

Làm sao phân biệt hai kiểu thiếu tiến triển này? Giả sử hai worker luôn nhường rồi thử lại cùng nhịp.

**Expected Answer**

Livelock là các bên liên tục phản ứng mà không xong việc. Starvation là một bên mãi không được phục vụ dù bên khác vẫn tiến lên. Số lần thử tăng nhanh nhưng số việc hoàn tất đứng yên.

**Giải thích chi tiết**

Em sẽ thêm khoảng chờ ngẫu nhiên có giới hạn và quy tắc ưu tiên khi tranh chấp kéo dài. Đây là bước chờ sau một lần thử thất bại và đã nhả khóa.

**Ví dụ thực hành**

```java
long delayMs = ThreadLocalRandom.current().nextLong(5, 51);
Thread.sleep(delayMs);
```

**Kiểm chứng** — So số lần thử và thời gian chờ của từng worker với số việc hoàn tất.

**Key Points**

- Tiến triển toàn hệ thống
- Công bằng từng luồng

**Common Mistakes**

- Cho cả hai ngủ đúng một khoảng giống nhau. Hai bên có thể tiếp tục thức dậy cùng lúc.

**Góc nhìn khi triển khai** — Cần giới hạn số lần thử, truyền tiếp tín hiệu ngắt và tránh ngủ khi đang giữ tài nguyên.

**Follow-up Trigger** — Khi ứng viên đã giải thích được công bằng từng luồng, đưa dữ kiện ở [Q9](#c04q9) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c04q9"></a>

### Q9. Ca thực tế · Nhiều người cùng cập nhật tồn kho

**Level** — Senior

**Liên kết với Q8** — Đưa công bằng từng luồng vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Hai kho chuyển hàng qua lại và phải bảo toàn tổng tồn.

**Vấn đề và bằng chứng** — CPU 12%, 18 luồng không hoàn tất sau 30 giây, hai dump cho thấy chuỗi chờ lặp lại.

**Ràng buộc** — Có cả khóa Java và khóa database. Không thể bỏ kiểm tra tồn.

**Interviewer hỏi**

Em xác minh tầng nào tạo vòng chờ trước khi đổi khóa?

**Expected Answer**

Em nối tên luồng, khóa đang giữ và khóa đang chờ thành đồ thị, rồi đối chiếu phiên database. Nhiều luồng đợi một chủ khóa đang gọi mạng là tắc nghẽn, chưa phải vòng chờ.

**Giải thích chi tiết · Phương án và đánh đổi**

Nếu có vòng trong JVM, chuẩn hóa thứ tự theo ID và thu hẹp vùng khóa. Nếu ở database, khóa dòng cùng thứ tự và xử lý lại giao dịch bị hủy. Retry thiếu giới hạn có thể gây livelock.

**Key Points**

- Phân biệt chuỗi chờ và vòng chờ.
- Theo dõi tiến triển của từng worker sau khi sửa thứ tự khóa.

**Common Mistakes**

- Giả định sai — CPU thấp đủ để kết luận deadlock.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Đảo chiều chuyển đồng thời, đo số lượt hoàn tất và thời gian chờ từng kho, so tổng tồn.

## Conditional Follow-ups · C04

Đặt điểm rẽ tại [Q2](#c04q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu thấy ready là true, bước ghi payload sau đó đã xảy ra chưa?”

  **Đáp án phản biện** — Chưa có quan hệ bảo đảm cho thao tác nằm sau lần ghi cờ. Luồng đọc có thể chen vào giữa hai lệnh. Sau đó quay lại [Q2](#c04q2).

- **Trả lời thiếu** — “Nếu payload được gán trước volatile rồi lại bị sửa sau đó thì lần sửa sau được bảo vệ không?”

  **Ý cần bổ sung** — Chỉ các ghi trước lần công bố được bảo đảm theo quan hệ đó. Cập nhật kế tiếp cần đồng bộ riêng hoặc công bố snapshot mới.

- **Trả lời đúng** — “AtomicReference cập nhật có điều kiện ra sao?” Đối chiếu lời giải và ví dụ tại [Q3](#c04q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q9](#c04q9). Hỏi “Em xác minh tầng nào tạo vòng chờ trước khi đổi khóa?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C04

### Junior

- Giải thích được visibility và atomicity và đọc sửa ghi.
- Dự đoán hành vi của ví dụ tại [Q2](#c04q2) theo thứ tự công bố.

### Middle

- Lập luận được về CAS thất bại và cập nhật giá trị bên trong khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Gửi đồng thời cùng khóa, đếm lần tạo thành công và thử lại sau lần tạo lỗi.

### Senior

- Tách khả năng quan sát, tính nguyên tử và khả năng tiến triển.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Đảo chiều chuyển đồng thời, đo số lượt hoàn tất và thời gian chờ từng kho, so tổng tồn.

### Red Flags

- Gửi email trong hàm updateAndGet. Hàm cập nhật có thể được gọi nhiều lần khi tranh chấp.
- Vẫn cho rằng CPU thấp đủ để kết luận deadlock sau khi xem dữ kiện trái chiều.

<a id="c05"></a>

## Interview Chain 05 · Hàng đợi xử lý đơn vào giờ cao điểm

**Mục tiêu** — Giới hạn công việc đang chạy, bảo toàn ngữ cảnh và thu hồi tài nguyên.

**Kiến thức cần đánh giá** — Vòng đời thread · Runnable và Callable · Thread pool · BlockingQueue · Semaphore · Virtual threads · ThreadLocal.

**Độ khó** — Junior → Middle → Senior

---

<a id="c05q1"></a>

### Q1. Vòng đời thread

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối start và run với trạng thái TERMINATED.

**Interviewer hỏi**

Gọi start() khác gọi run() trực tiếp thế nào? Giả sử gọi start lần hai sau khi thread đã kết thúc.

**Expected Answer**

start lên lịch cho luồng mới, còn gọi run chỉ là lời gọi phương thức trên luồng hiện tại. Luồng TERMINATED không quay lại NEW nên phát sinh IllegalThreadStateException.

**Giải thích chi tiết**

Em sẽ dùng join để chờ và gửi tác vụ mới vào ExecutorService khi cần lặp. join chỉ đợi kết thúc. Các trạng thái Thread.State gồm NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING và TERMINATED. RUNNABLE không đồng nghĩa luồng luôn chiếm CPU. BLOCKED chỉ chờ vào monitor, còn chờ qua nhiều loại Lock có thể thấy WAITING hoặc TIMED_WAITING.

**Ví dụ thực hành**

```java
Thread t = new Thread(() -> System.out.println(Thread.currentThread().getName()));
t.start();
t.join();
t.start(); // IllegalThreadStateException
```

**Kiểm chứng** — Ghi tên luồng ở hai phía và kiểm tra kết quả sau join.

**Key Points**

- Start và run
- Trạng thái TERMINATED

**Common Mistakes**

- Chờ thread chạy xong bằng vòng lặp đọc trạng thái. Việc quay vòng tốn CPU và làm mã khó xử lý ngắt.

**Góc nhìn khi triển khai** — Nếu gọi t.run() thay cho start đầu tiên ở ví dụ này, mã in tên luồng của bên gọi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được trạng thái TERMINATED, chuyển sang [Q2](#c05q2) để xét kiểu kết quả.

---

<a id="c05q2"></a>

### Q2. Runnable và Callable

**Level** — Junior

**Liên kết với Q1** — Thay vì khởi động lại luồng, ta giao cho worker một tác vụ có kết quả.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối kiểu kết quả với đường truyền ngoại lệ.

**Interviewer hỏi**

Khi nào tác vụ cần Callable? Giả sử submit một Callable ném IOException.

**Expected Answer**

Callable trả kết quả và có thể khai báo checked exception. Runnable chỉ có run trả void. Future.get báo ExecutionException chứa lỗi gốc.

**Giải thích chi tiết**

Em sẽ thu kết quả bằng get có timeout và tách lỗi tác vụ khỏi InterruptedException. Hàm bao ngoài cần xử lý hoặc khai báo TimeoutException và InterruptedException. execute nhận Runnable và không trả Future. Với ThreadPoolExecutor thông thường, RuntimeException chưa bắt trong Runnable gửi bằng execute có thể đi tới uncaught exception handler. submit gói cả Runnable hoặc Callable trong tác vụ báo kết quả qua Future.

**Ví dụ thực hành**

```java
Future<String> f = pool.submit(() -> Files.readString(path));
try {
    return f.get(2, TimeUnit.SECONDS);
} catch (ExecutionException e) {
    throw new IllegalStateException("Đọc tệp thất bại", e.getCause());
}
```

**Kiểm chứng** — Cho một việc thành công, một việc ném lỗi và kiểm tra cả hai kết quả.

**Key Points**

- Kiểu kết quả
- Đường truyền ngoại lệ

**Common Mistakes**

- Dùng submit như execute rồi bỏ Future. Lỗi được giữ trong Future có thể bị bỏ qua, trong khi execute với Runnable ném lỗi có thể đi tới uncaught exception handler.

**Góc nhìn khi triển khai** — Hết giờ chờ không tự hủy thao tác đọc.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đường truyền ngoại lệ, chuyển sang [Q3](#c05q3) để xét core và max.

---

<a id="c05q3"></a>

### Q3. Thread pool

**Level** — Middle

**Liên kết với Q2** — Khi nhiều tác vụ cùng được submit, cần biết cái nào chạy và cái nào đợi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối core và max với điều kiện tạo thêm worker.

**Interviewer hỏi**

ThreadPoolExecutor nhận việc theo thứ tự nào? Giả sử core bằng 2, max bằng 8 nhưng dùng hàng đợi vô hạn và hai worker đang bận.

**Expected Answer**

Pool tạo worker đến core size, sau đó ưu tiên xếp hàng và chỉ tăng tới maximum khi hàng không nhận thêm. Việc mới tiếp tục xếp hàng nên số worker có thể mãi dừng ở hai.

**Giải thích chi tiết**

Em sẽ giới hạn hàng đợi và chọn chính sách từ chối phù hợp sức chịu tải. Nếu mọi việc đều bị chặn, 2 việc chạy trước, 20 việc vào hàng rồi 6 việc nữa tạo thêm worker. Việc thứ 29 bị từ chối.

**Ví dụ thực hành**

```java
var pool = new ThreadPoolExecutor(2, 8, 30, TimeUnit.SECONDS,
    new ArrayBlockingQueue<>(20), new ThreadPoolExecutor.AbortPolicy());
```

**Kiểm chứng** — Chặn các worker bằng latch rồi theo dõi active count, queue size và số việc bị từ chối.

**Key Points**

- Core và max
- Điều kiện tạo thêm worker

**Common Mistakes**

- Chỉ tăng max lên 100. Hàng vẫn nhận việc nên nhánh tạo thêm worker không được kích hoạt.

**Góc nhìn khi triển khai** — Bên sở hữu pool cần shutdown khi ngừng dùng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được điều kiện tạo thêm worker, chuyển sang [Q4](#c05q4) để xét backpressure.

---

<a id="c05q4"></a>

### Q4. BlockingQueue

**Level** — Middle

**Liên kết với Q3** — Hàng đợi hữu hạn đặt ra câu hỏi phải làm gì với việc không được nhận.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối backpressure với kết quả offer.

**Interviewer hỏi**

Hàng đợi hữu hạn điều tiết producer ra sao? Giả sử producer dùng offer không chờ lúc hàng đầy.

**Expected Answer**

put chờ chỗ trống còn take chờ dữ liệu nên tốc độ tiêu thụ có thể tác động ngược lên bên gửi. Kết quả false cho biết công việc chưa được nhận.

**Giải thích chi tiết**

Em sẽ dùng offer có hạn chờ và báo bận hoặc chuyển sang lưu bền khi đầy. accepted chỉ cho biết việc đã vào bộ nhớ.

**Ví dụ thực hành**

```java
var queue = new ArrayBlockingQueue<Job>(100);
boolean accepted = queue.offer(job, 50, TimeUnit.MILLISECONDS);
if (!accepted) throw new RejectedExecutionException("Hàng đợi đầy");
```

**Kiểm chứng** — Dừng consumer, gửi quá sức chứa rồi đối soát số nhận, từ chối và xử lý.

**Key Points**

- Backpressure
- Kết quả offer

**Common Mistakes**

- Bỏ qua giá trị trả về để giữ tốc độ. Người dùng có thể nhận thông báo thành công dù việc đã mất.

**Góc nhìn khi triển khai** — Muốn khôi phục sau khi máy tắt thì cần lưu bền trước khi xác nhận với người dùng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được kết quả offer, chuyển sang [Q5](#c05q5) để xét ngân sách đồng thời.

---

<a id="c05q5"></a>

### Q5. Semaphore

**Level** — Middle

**Liên kết với Q4** — Giới hạn hàng chờ chưa trực tiếp hạn chế số lần gọi đối tác đang chạy.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối ngân sách đồng thời với cân bằng acquire và release.

**Interviewer hỏi**

Giới hạn số lời gọi đồng thời bằng cách nào? Đã có 10 lời gọi giữ hết 10 permit. Request thứ 11 thử lấy permit nhưng không muốn chờ. Có nên đặt release trong finally bao quanh cả bước xin permit không?

**Expected Answer**

Semaphore cấp số giấy phép hữu hạn, mỗi lời gọi đang chạy giữ một giấy phép. Request nhận false ngay để tự quyết định từ chối hay chuyển hàng đợi.

**Giải thích chi tiết**

Em sẽ giải phóng trong finally sau khi lấy được permit và đặt hạn cho lời gọi ngoài. Semaphore dùng chung có 10 permit giới hạn số lời gọi đang chạy trong một instance.

**Ví dụ thực hành**

```java
if (!permits.tryAcquire(50, TimeUnit.MILLISECONDS)) return busy();
try {
    return partner.call();
} finally {
    permits.release();
}
```

**Kiểm chứng** — Đo mức đồng thời cao nhất khi có lỗi và kiểm lại số permit cuối đợt.

**Key Points**

- Ngân sách đồng thời
- Cân bằng acquire và release

**Common Mistakes**

- Release cả khi chưa acquire thành công. Số permit có thể tăng sai khiến dịch vụ ngoài bị quá tải.

**Góc nhìn khi triển khai** — Nếu có 5 instance thì dịch vụ ngoài vẫn có thể nhận 50 lời gọi đồng thời.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cân bằng acquire và release, chuyển sang [Q6](#c05q6) để xét chi phí chờ I/O.

---

<a id="c05q6"></a>

### Q6. Virtual threads

**Level** — Middle

**Liên kết với Q5** — Bỏ giới hạn số platform thread không làm tăng số permit hay số connection.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chi phí chờ I/O với tài nguyên khan hiếm.

**Interviewer hỏi**

Luồng ảo giải quyết nút thắt nào? Mười nghìn luồng ảo dùng chung pool 20 kết nối. Bao nhiêu luồng có thể truy vấn cùng lúc? Nếu đổi sang công việc nặng CPU thì sao?

**Expected Answer**

Nhiều công việc chờ I/O có thể dùng phong cách viết tuần tự mà cần ít platform thread hơn khi thao tác chờ cho phép nhường carrier. Tối đa hai mươi bên giữ được kết nối cùng lúc, số còn lại vẫn chờ hoặc hết hạn.

**Giải thích chi tiết**

Em sẽ dùng một luồng ảo cho mỗi việc chờ và giới hạn riêng tài nguyên khan hiếm. Java 21 hỗ trợ executor này.

**Ví dụ thực hành**

```java
try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
    var results = pool.invokeAll(jobs);
    for (var result : results) consume(result.get());
}
```

**Kiểm chứng** — So throughput, thời gian chờ pool và CPU trên cùng bộ tải.

**Key Points**

- Chi phí chờ I/O
- Tài nguyên khan hiếm

**Common Mistakes**

- Chuyển phép tính CPU nặng sang hàng nghìn luồng ảo. Số lõi thực thi vẫn hữu hạn và chi phí lập lịch có thể tăng.

**Góc nhìn khi triển khai** — Mỗi job vẫn cần timeout khi chờ I/O vì invokeAll ở đây chờ toàn bộ công việc kết thúc.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tài nguyên khan hiếm, chuyển sang [Q7](#c05q7) để xét vòng đời ThreadLocal.

---

<a id="c05q7"></a>

### Q7. ThreadLocal

**Level** — Senior

**Liên kết với Q6** — Dù dùng executor nào, ngữ cảnh từng đơn vẫn phải được dọn khi worker dùng lại.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối vòng đời ThreadLocal với cô lập tenant.

**Interviewer hỏi**

Vì sao ThreadLocal gây rò dữ liệu trên server? Giả sử request B chạy trên worker từng lưu tenant A và B chưa đặt tenant.

**Expected Answer**

Giá trị gắn với luồng sống lâu trong pool và có thể giữ cả đồ thị đối tượng sau khi request kết thúc. B có thể đọc nhầm dữ liệu ngữ cảnh của A.

**Giải thích chi tiết**

Em sẽ thiết lập ngữ cảnh ở đầu tác vụ và remove trong finally hoặc khôi phục giá trị trước khi lồng nhau. Ở ranh giới request ngoài cùng, remove giúp worker sạch cho lượt kế tiếp.

**Ví dụ thực hành**

```java
try {
    tenant.set(requestTenant);
    handle();
} finally {
    tenant.remove();
}
```

**Kiểm chứng** — Dùng pool một luồng chạy hai tenant liên tiếp và cho request đầu ném lỗi.

**Key Points**

- Vòng đời ThreadLocal
- Cô lập tenant

**Common Mistakes**

- Trông chờ GC tự xóa sau mỗi request. Worker vẫn sống và giá trị có thể còn được tham chiếu mạnh trong bảng của nó.

**Góc nhìn khi triển khai** — Nếu lồng nhiều ngữ cảnh thì lưu và phục hồi giá trị cũ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cô lập tenant, đưa dữ kiện ở [Q8](#c05q8) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c05q8"></a>

### Q8. Ca thực tế · Hàng đợi xử lý đơn vào giờ cao điểm

**Level** — Senior

**Liên kết với Q7** — Đưa cô lập tenant vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Một dịch vụ dùng pool 8 worker và đối tác cho phép 4 request đồng thời.

**Vấn đề và bằng chứng** — Tốc độ vào 100 việc mỗi giây, mỗi lần gọi giữ permit trung bình 100 ms. Hàng chờ tăng đều.

**Ràng buộc** — Không tăng quota và không được âm thầm mất việc đã xác nhận.

**Interviewer hỏi**

Chuyển sang virtual threads có giúp hàng đợi ngừng tăng không?

**Expected Answer**

Bốn permit chỉ cho khoảng 40 việc mỗi giây ở trạng thái ổn định nếu mỗi việc gọi một lần. Chênh khoảng 60 việc mỗi giây nên tăng worker không đủ. Em đo cả thời gian giữ permit lẫn thời gian chờ kết nối để kiểm chứng.

**Giải thích chi tiết · Phương án và đánh đổi**

Điều tiết đầu vào, lưu bền việc đã nhận và thương lượng xử lý lô. Hàng đợi hấp thụ đợt tải ngắn nhưng tăng độ trễ nếu quá tải kéo dài.

**Key Points**

- Công suất lý thuyết khoảng 40 việc mỗi giây.
- Hàng chờ tăng khoảng 1.800 việc trong 30 giây nếu nhận hết.

**Common Mistakes**

- Giả định sai — nhiều luồng hơn luôn nâng được công suất đối tác.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Bắn tải trong 30 giây, đối soát số nhận, từ chối, hoàn tất và tồn. Theo dõi permit sau lỗi.

## Conditional Follow-ups · C05

Đặt điểm rẽ tại [Q2](#c05q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Task bị lỗi sau khi submit nhưng không có dòng lỗi ở console. Có thể kết luận task thành công không?”

  **Đáp án phản biện** — Future giữ ngoại lệ của tác vụ. Hãy gọi get và xem cause trong ExecutionException, hoặc thu kết quả bằng cơ chế xử lý hoàn tất. Sau đó quay lại [Q2](#c05q2).

- **Trả lời thiếu** — “Nếu get bị InterruptedException thì lỗi đó thuộc worker hay người chờ?”

  **Ý cần bổ sung** — Nó báo luồng đang chờ bị ngắt. Truyền lỗi lên hoặc phục hồi interrupt khi phù hợp, xử lý chính sách hủy worker riêng.

- **Trả lời đúng** — “ThreadPoolExecutor nhận việc theo thứ tự nào?” Đối chiếu lời giải và ví dụ tại [Q3](#c05q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q8](#c05q8). Hỏi “Chuyển sang virtual threads có giúp hàng đợi ngừng tăng không?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C05

### Junior

- Giải thích được start và run và trạng thái TERMINATED.
- Dự đoán hành vi của ví dụ tại [Q2](#c05q2) theo kiểu kết quả.

### Middle

- Lập luận được về core và max và kết quả offer khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Dừng consumer, gửi quá sức chứa rồi đối soát số nhận, từ chối và xử lý.

### Senior

- Giới hạn công việc đang chạy, bảo toàn ngữ cảnh và thu hồi tài nguyên.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Bắn tải trong 30 giây, đối soát số nhận, từ chối, hoàn tất và tồn. Theo dõi permit sau lỗi.

### Red Flags

- Chỉ tăng max lên 100. Hàng vẫn nhận việc nên nhánh tạo thêm worker không được kích hoạt.
- Vẫn cho rằng nhiều luồng hơn luôn nâng được công suất đối tác sau khi xem dữ kiện trái chiều.

<a id="c06"></a>

## Interview Chain 06 · Ghép kết quả từ nhiều tác vụ

**Mục tiêu** — Đồng bộ các giai đoạn và xử lý kết quả đến trễ.

**Kiến thức cần đánh giá** — CountDownLatch · CyclicBarrier · ForkJoinPool · CompletableFuture · Hạn chờ của caller.

**Độ khó** — Junior → Middle → Senior

---

<a id="c06q1"></a>

### Q1. CountDownLatch

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối đếm hoàn tất với truyền lỗi riêng.

**Interviewer hỏi**

Làm sao chờ nhiều việc khởi tạo xong? Giả sử một worker ném lỗi trước countDown.

**Expected Answer**

Latch giữ bộ đếm giảm về không để mở cho các luồng đang await tiếp tục. Bên điều phối có thể đợi mãi dù mọi worker đều đã thoát.

**Giải thích chi tiết**

Em sẽ đặt countDown trong finally, thu lỗi riêng và giới hạn thời gian await. errors phải an toàn luồng, chẳng hạn ConcurrentLinkedQueue.

**Ví dụ thực hành**

```java
var done = new CountDownLatch(tasks.size());
for (Runnable task : tasks) {
    pool.execute(() -> {
        try { task.run(); }
        catch (RuntimeException ex) { errors.add(ex); }
        finally { done.countDown(); }
    });
}
boolean ready = done.await(5, TimeUnit.SECONDS) && errors.isEmpty();
```

**Kiểm chứng** — Làm một worker thất bại và kiểm tra hệ thống báo chưa sẵn sàng đúng hạn.

**Key Points**

- Đếm hoàn tất
- Truyền lỗi riêng

**Common Mistakes**

- Coi latch về 0 là mọi việc thành công. Latch chỉ đếm tín hiệu hoàn tất và không lưu kết quả.

**Góc nhìn khi triển khai** — Nếu pool từ chối nhận task ngay khi submit thì bên điều phối cũng phải báo khởi tạo thất bại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được truyền lỗi riêng, chuyển sang [Q2](#c06q2) để xét đồng bộ theo thế hệ.

---

<a id="c06q2"></a>

### Q2. CyclicBarrier

**Level** — Middle

**Liên kết với Q1** — Một tín hiệu một lần không đủ khi các nhóm tính nhiều vòng liên tiếp.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối đồng bộ theo thế hệ với broken barrier.

**Interviewer hỏi**

Vì sao dùng barrier cho thuật toán nhiều vòng? Giả sử một bên hết thời gian khi đang await.

**Expected Answer**

Các bên gặp nhau ở cuối mỗi vòng và barrier có thể dùng lại sau lần hội đủ thành công. Barrier bị phá vỡ và các bên chờ khác có thể nhận BrokenBarrierException.

**Giải thích chi tiết**

Em sẽ dừng cả nhóm khi vòng thất bại rồi khởi tạo lại từ mốc nhất quán. mergeRound chạy khi cả bốn bên đã tới.

**Ví dụ thực hành**

```java
var barrier = new CyclicBarrier(4, this::mergeRound);
// Mỗi worker dùng cùng một barrier
for (int round = 0; round < 3; round++) {
    computePart(round);
    barrier.await(2, TimeUnit.SECONDS);
}
```

**Kiểm chứng** — Trì hoãn một bên ở vòng hai và kiểm tra không xuất kết quả vòng ba.

**Key Points**

- Đồng bộ theo thế hệ
- Broken barrier

**Common Mistakes**

- Bỏ qua lỗi rồi sang vòng kế. Các phần dữ liệu sẽ thuộc những vòng tính khác nhau.

**Góc nhìn khi triển khai** — Pool phải đủ chỗ cho cả bốn worker nếu chúng cùng chờ, nếu không một bên có thể chưa bao giờ được chạy.

**Follow-up Trigger** — Khi ứng viên đã giải thích được broken barrier, chuyển sang [Q3](#c06q3) để xét work stealing.

---

<a id="c06q3"></a>

### Q3. ForkJoinPool

**Level** — Middle

**Liên kết với Q2** — Các bên cùng chờ ở cuối vòng khiến phân bố công việc trở thành nút thắt.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối work stealing với I/O chặn worker.

**Interviewer hỏi**

Work stealing hỗ trợ chia việc thế nào? Giả sử parallel stream thực hiện nhiều lời gọi mạng chặn trên common pool.

**Expected Answer**

Worker rảnh có thể lấy việc từ hàng của worker khác nên các nhánh tính toán lệch tải vẫn được xử lý. Các tác vụ tính toán dùng chung pool có thể phải đợi lâu.

**Giải thích chi tiết**

Em sẽ chọn ngưỡng chia theo đo đạc và tách I/O chặn sang executor phù hợp. Bước đầu gửi việc trước khi chờ.

**Ví dụ thực hành**

```java
var results = ids.stream()
    .map(id -> CompletableFuture.supplyAsync(() -> fetch(id), ioPool))
    .toList();
var values = results.stream().map(CompletableFuture::join).toList();
```

**Kiểm chứng** — So bản tuần tự và song song dưới cả tải CPU lẫn tải mạng.

**Key Points**

- Work stealing
- I/O chặn worker

**Common Mistakes**

- Tách mỗi phần tử rất nhỏ thành một task riêng. Chi phí lập lịch và ghép kết quả có thể lấn át phần tính toán.

**Góc nhìn khi triển khai** — Ví dụ phù hợp danh sách nhỏ, còn danh sách dài cần chia lô và chặn quá tải ở ioPool.

**Follow-up Trigger** — Khi ứng viên đã giải thích được I/O chặn worker, chuyển sang [Q4](#c06q4) để xét thenApply và thenCompose.

---

<a id="c06q4"></a>

### Q4. CompletableFuture

**Level** — Middle

**Liên kết với Q3** — Các lời gọi mạng đã tách pool nhưng bước lấy đơn còn phụ thuộc bước tìm khách.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thenApply và thenCompose với giá trị và future lồng.

**Interviewer hỏi**

Khi nào CompletableFuture tiện hơn Future? Giả sử thenApply gọi hàm trả `CompletableFuture<Order>`.

**Expected Answer**

Future cho phép chờ lấy kết quả, còn CompletableFuture ghép được các bước phụ thuộc và nhánh xử lý lỗi. Kết quả có hai lớp future và lớp ngoài có thể hoàn tất trước khi có đơn.

**Giải thích chi tiết**

Em sẽ dùng thenCompose để nối bước bất đồng bộ và thenApply cho phép biến đổi đồng bộ. findOrder trả `CompletableFuture<Order>` còn status trả String. Future truyền thống có get, cancel và trạng thái hoàn tất nhưng không cung cấp chuỗi continuation như CompletionStage. thenApply không cam kết tạo luồng mới. Muốn chỉ định nơi chạy bước tiếp theo có thể dùng biến thể Async với executor rõ ràng.

**Ví dụ thực hành**

```java
CompletableFuture<String> result = findUser(id)
    .thenCompose(user -> findOrder(user.id()))
    .thenApply(order -> order.status());
```

**Kiểm chứng** — Giữ future bên trong chưa hoàn tất rồi kiểm tra kết quả cuối chỉ xong khi có đơn.

**Key Points**

- ThenApply và thenCompose
- Giá trị và future lồng

**Common Mistakes**

- Gọi join ngay trong worker của cùng pool nhỏ. Các worker có thể chờ những việc đang nằm trong hàng của chính pool.

**Góc nhìn khi triển khai** — Caller nhận đúng một future và có thể xử lý lỗi ở cuối chuỗi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giá trị và future lồng, chuyển sang [Q5](#c06q5) để xét hạn chờ của caller.

---

<a id="c06q5"></a>

### Q5. Hạn chờ của caller

**Level** — Senior

**Liên kết với Q4** — Ghép được future chưa xác định việc gì còn chạy sau deadline.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối hạn chờ của caller với vòng đời tác vụ thật.

**Interviewer hỏi**

Hết hạn chờ future thì thao tác ghi bên dưới dừng chưa?

**Expected Answer**

Em tách ba trạng thái là caller ngừng chờ, future hoàn tất ngoại lệ và tác vụ thật đã dừng. Với CompletableFuture, get có thời hạn chỉ giới hạn lúc đợi. orTimeout có thể hoàn tất future bằng TimeoutException nhưng không tự hủy yêu cầu HTTP đang chạy.

**Giải thích chi tiết**

Nếu đối tác xử lý ở mili giây 350, caller có thể đã nhận lỗi nhưng bản ghi vẫn được tạo.

**Ví dụ thực hành**

```java
CompletableFuture<Receipt> f = sendAsync(id);
return f.orTimeout(300, TimeUnit.MILLISECONDS);
```

**Kiểm chứng** — Giữ phản hồi đến sau deadline rồi đếm request thật, bản ghi phía đối tác và số worker đã được trả.

**Key Points**

- Hạn chờ của caller
- Vòng đời tác vụ thật

**Common Mistakes**

- Đồng nhất TimeoutException với việc server đã hủy thao tác.

**Góc nhìn khi triển khai** — Em truyền deadline cho client, dùng khóa nghiệp vụ ổn định và đối soát trước khi thử lại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được vòng đời tác vụ thật, đưa dữ kiện ở [Q6](#c06q6) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c06q6"></a>

### Q6. Ca thực tế · Ghép kết quả từ nhiều tác vụ

**Level** — Senior

**Liên kết với Q5** — Đưa vòng đời tác vụ thật vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Bộ tổng hợp cần ba nguồn, trong đó chỉ hai nguồn bắt buộc.

**Vấn đề và bằng chứng** — Hai nguồn xong sau 120 ms, nguồn gợi ý mất 1,8 giây và pool chỉ có 3 worker.

**Ràng buộc** — Trang phải trả trong 400 ms, được phép thiếu gợi ý nhưng không được thiếu giá.

**Interviewer hỏi**

Em tổ chức các future và xử lý nhánh trễ ra sao?

**Expected Answer**

Em đặt deadline riêng cho từng client và chạy đồng thời. Nhánh gợi ý có thể trả danh sách rỗng khi hết ngân sách, nhánh giá thất bại thì trả lỗi rõ ràng. Em kiểm tra cả hàng đợi để phân biệt chờ worker với chờ mạng.

**Giải thích chi tiết · Phương án và đánh đổi**

Tách tài nguyên cho nhánh tùy chọn hạn chế ảnh hưởng dây chuyền nhưng để dư công suất khi nhàn. allOf chỉ theo dõi hoàn tất chung, nên phải đặt fallback đúng nhánh trước khi ghép.

**Key Points**

- Không dùng giá giả khi nhánh bắt buộc lỗi.
- Chờ hết hạn và thực sự dừng I/O là hai mốc khác nhau.

**Common Mistakes**

- Giả định sai — mọi nhánh đều có thể dùng cùng một fallback.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Cố tình làm chậm từng nhánh, đo kết quả trả, p95 và số task còn chạy sau timeout.

## Conditional Follow-ups · C06

Đặt điểm rẽ tại [Q2](#c06q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Barrier cần bốn bên mà pool chỉ có ba worker đều đang đợi. Ai chạy bên thứ tư?”

  **Đáp án phản biện** — Không còn worker trống, nên lượt đó sẽ treo hoặc hết thời gian. Đây là thiếu khả năng lập lịch chứ chưa có bằng chứng về vòng khóa. Sau đó quay lại [Q2](#c06q2).

- **Trả lời thiếu** — “Một bên timeout, ba bên còn lại có được coi vòng tính là hoàn tất không?”

  **Ý cần bổ sung** — Barrier bị phá vỡ, các bên phải hủy hoặc phối hợp chạy lại từ mốc nhất quán thay vì dùng kết quả thiếu.

- **Trả lời đúng** — “Work stealing hỗ trợ chia việc thế nào?” Đối chiếu lời giải và ví dụ tại [Q3](#c06q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q6](#c06q6). Hỏi “Em tổ chức các future và xử lý nhánh trễ ra sao?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C06

### Junior

- Giải thích được đếm hoàn tất và truyền lỗi riêng.
- Dự đoán hành vi của ví dụ tại [Q2](#c06q2) theo đồng bộ theo thế hệ.

### Middle

- Lập luận được về work stealing và giá trị và future lồng khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Giữ future bên trong chưa hoàn tất rồi kiểm tra kết quả cuối chỉ xong khi có đơn.

### Senior

- Đồng bộ các giai đoạn và xử lý kết quả đến trễ.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Cố tình làm chậm từng nhánh, đo kết quả trả, p95 và số task còn chạy sau timeout.

### Red Flags

- Tách mỗi phần tử rất nhỏ thành một task riêng. Chi phí lập lịch và ghép kết quả có thể lấn át phần tính toán.
- Vẫn cho rằng mọi nhánh đều có thể dùng cùng một fallback sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
