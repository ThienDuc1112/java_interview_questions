# Bản đồ kiến thức

[Mục lục](README.md) · [Ma trận đối chiếu](coverage-matrix.md)

Mỗi nhóm lớn chứa các mục của tài liệu gốc. Trong bảng, mỗi dòng nối một chủ đề con với khái niệm cần vận dụng và lượt hỏi trực tiếp. Mã C là chuỗi, Q là lượt hỏi trong chuỗi.

## Java và JVM

### 1. [Java Core](01-java/01-java-core.md)

- **C01 · Mở rộng thanh toán bằng plugin** — Thiết kế hợp đồng cho nhiều kênh thanh toán và khoanh vùng lỗi khi nạp plugin.
- **C02 · Giỏ hàng mất dấu sản phẩm** — Theo dõi tham chiếu, khóa và định nghĩa trùng trong từng cấu trúc dữ liệu.
- **C03 · Đường xuất báo cáo triệu dòng** — Từ kiểu dữ liệu đầu vào tới chi phí cấp phát và vòng đời bộ nhớ.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| OOP: Encapsulation, Inheritance, Polymorphism, Abstraction | quy tắc số dư · ranh giới đóng gói | [C01 · Q1](01-java/01-java-core.md#c01q1) · [C01 · Q2](01-java/01-java-core.md#c01q2) · [C01 · Q3](01-java/01-java-core.md#c01q3) |
| Interface vs Abstract class | hợp đồng chung · trạng thái kế thừa | [C01 · Q2](01-java/01-java-core.md#c01q2) |
| Overloading vs Overriding | kiểu khai báo khi overload · kiểu thực khi override | [C01 · Q3](01-java/01-java-core.md#c01q3) |
| equals() và hashCode() | điều kiện bằng nhau · tính nhất quán của hash | [C02 · Q4](01-java/01-java-core.md#c02q4) |
| String, StringBuilder, StringBuffer | nội dung chuỗi ổn định · so sánh theo giá trị | [C02 · Q3](01-java/01-java-core.md#c02q3) · [C03 · Q7](01-java/01-java-core.md#c03q7) |
| Immutable objects | bất biến nông · bản sao phòng vệ | [C02 · Q2](01-java/01-java-core.md#c02q2) · [C02 · Q3](01-java/01-java-core.md#c02q3) |
| Java Collections Framework | chi phí truy cập theo chỉ số · iterator tuần tự | [C03 · Q1](01-java/01-java-core.md#c03q1) · [C02 · Q5](01-java/01-java-core.md#c02q5) · [C02 · Q7](01-java/01-java-core.md#c02q7) |
| HashMap internals | chọn bucket · phân biệt khóa va chạm | [C02 · Q5](01-java/01-java-core.md#c02q5) |
| ArrayList vs LinkedList | chi phí truy cập theo chỉ số · iterator tuần tự | [C03 · Q1](01-java/01-java-core.md#c03q1) |
| HashSet vs TreeSet | equals và compare bằng 0 · tiêu chí phụ khi bằng lương | [C02 · Q7](01-java/01-java-core.md#c02q7) |
| Comparable vs Comparator | equals và compare bằng 0 · tiêu chí phụ khi bằng lương | [C02 · Q7](01-java/01-java-core.md#c02q7) |
| Generics, wildcards, type erasure | nguồn extends · đích super | [C03 · Q2](01-java/01-java-core.md#c03q2) · [C03 · Q3](01-java/01-java-core.md#c03q3) |
| Exception handling | checked và unchecked · lỗi gốc và suppressed exception | [C01 · Q6](01-java/01-java-core.md#c01q6) |
| Checked vs Unchecked exceptions | checked và unchecked · lỗi gốc và suppressed exception | [C01 · Q6](01-java/01-java-core.md#c01q6) |
| Garbage Collection | GC roots · đường giữ đối tượng | [C03 · Q9](01-java/01-java-core.md#c03q9) · [C03 · Q8](01-java/01-java-core.md#c03q8) |
| JVM, JRE, JDK | stack theo luồng · heap và vai trò JVM | [C03 · Q8](01-java/01-java-core.md#c03q8) |
| Stack vs Heap | stack theo luồng · heap và vai trò JVM | [C03 · Q8](01-java/01-java-core.md#c03q8) |
| Class loading | danh tính lớp theo loader · giới hạn của reflection | [C01 · Q5](01-java/01-java-core.md#c01q5) |
| Reflection | danh tính lớp theo loader · giới hạn của reflection | [C01 · Q5](01-java/01-java-core.md#c01q5) |
| Java 8+ features | functional interface · biến effectively final | [C03 · Q4](01-java/01-java-core.md#c03q4) · [C03 · Q6](01-java/01-java-core.md#c03q6) · [C03 · Q5](01-java/01-java-core.md#c03q5) · [C01 · Q4](01-java/01-java-core.md#c01q4) |
| Optional | vắng kết quả · đánh giá đối số dự phòng | [C03 · Q6](01-java/01-java-core.md#c03q6) |
| Stream API | pipeline lười · độ phẳng của kết quả | [C03 · Q5](01-java/01-java-core.md#c03q5) |
| Lambda expressions | functional interface · biến effectively final | [C03 · Q4](01-java/01-java-core.md#c03q4) |
| Functional interfaces | functional interface · biến effectively final | [C03 · Q4](01-java/01-java-core.md#c03q4) |
| Records | bất biến nông · bản sao phòng vệ | [C02 · Q2](01-java/01-java-core.md#c02q2) |
| Sealed classes | phạm vi kiểu con · switch bao phủ đủ nhánh | [C01 · Q4](01-java/01-java-core.md#c01q4) |

### 2. [Java Concurrency & Multithreading](01-java/02-concurrency.md)

- **C04 · Nhiều người cùng cập nhật tồn kho** — Tách khả năng quan sát, tính nguyên tử và khả năng tiến triển.
- **C05 · Hàng đợi xử lý đơn vào giờ cao điểm** — Giới hạn công việc đang chạy, bảo toàn ngữ cảnh và thu hồi tài nguyên.
- **C06 · Ghép kết quả từ nhiều tác vụ** — Đồng bộ các giai đoạn và xử lý kết quả đến trễ.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Thread lifecycle | start và run · trạng thái TERMINATED | [C05 · Q1](01-java/02-concurrency.md#c05q1) |
| Runnable vs Callable | kiểu kết quả · đường truyền ngoại lệ | [C05 · Q2](01-java/02-concurrency.md#c05q2) |
| ExecutorService | core và max · điều kiện tạo thêm worker | [C05 · Q3](01-java/02-concurrency.md#c05q3) · [C05 · Q2](01-java/02-concurrency.md#c05q2) · [C05 · Q6](01-java/02-concurrency.md#c05q6) |
| Thread pool | core và max · điều kiện tạo thêm worker | [C05 · Q3](01-java/02-concurrency.md#c05q3) |
| Future vs CompletableFuture | thenApply và thenCompose · giá trị và future lồng | [C06 · Q4](01-java/02-concurrency.md#c06q4) · [C05 · Q2](01-java/02-concurrency.md#c05q2) |
| Synchronization | visibility và atomicity · đọc sửa ghi | [C04 · Q1](01-java/02-concurrency.md#c04q1) · [C04 · Q7](01-java/02-concurrency.md#c04q7) · [C04 · Q6](01-java/02-concurrency.md#c04q6) |
| synchronized | visibility và atomicity · đọc sửa ghi | [C04 · Q1](01-java/02-concurrency.md#c04q1) · [C04 · Q7](01-java/02-concurrency.md#c04q7) |
| volatile | visibility và atomicity · đọc sửa ghi | [C04 · Q1](01-java/02-concurrency.md#c04q1) |
| Atomic classes | CAS thất bại · tính lại từ bản mới | [C04 · Q3](01-java/02-concurrency.md#c04q3) · [C04 · Q1](01-java/02-concurrency.md#c04q1) |
| CAS | CAS thất bại · tính lại từ bản mới | [C04 · Q3](01-java/02-concurrency.md#c04q3) |
| Java Memory Model | thứ tự công bố · happens-before | [C04 · Q2](01-java/02-concurrency.md#c04q2) · [C04 · Q1](01-java/02-concurrency.md#c04q1) |
| Happens-before | thứ tự công bố · happens-before | [C04 · Q2](01-java/02-concurrency.md#c04q2) |
| Race condition | visibility và atomicity · đọc sửa ghi | [C04 · Q1](01-java/02-concurrency.md#c04q1) |
| Deadlock | vòng chờ · thứ tự lấy khóa toàn cục | [C04 · Q7](01-java/02-concurrency.md#c04q7) |
| Livelock | tiến triển toàn hệ thống · công bằng từng luồng | [C04 · Q8](01-java/02-concurrency.md#c04q8) |
| Starvation | tiến triển toàn hệ thống · công bằng từng luồng | [C04 · Q8](01-java/02-concurrency.md#c04q8) · [C04 · Q6](01-java/02-concurrency.md#c04q6) |
| Lock, ReentrantLock | tryLock có thời hạn · quyền sở hữu khi unlock | [C04 · Q6](01-java/02-concurrency.md#c04q6) |
| ReadWriteLock | nhả khóa trước khi đổi chế độ · kiểm tra lại điều kiện | [C04 · Q5](01-java/02-concurrency.md#c04q5) |
| CountDownLatch | đếm hoàn tất · truyền lỗi riêng | [C06 · Q1](01-java/02-concurrency.md#c06q1) |
| CyclicBarrier | đồng bộ theo thế hệ · broken barrier | [C06 · Q2](01-java/02-concurrency.md#c06q2) |
| Semaphore | ngân sách đồng thời · cân bằng acquire và release | [C05 · Q5](01-java/02-concurrency.md#c05q5) |
| BlockingQueue | backpressure · kết quả offer | [C05 · Q4](01-java/02-concurrency.md#c05q4) |
| ForkJoinPool | work stealing · I/O chặn worker | [C06 · Q3](01-java/02-concurrency.md#c06q3) |
| ThreadLocal | vòng đời ThreadLocal · cô lập tenant | [C05 · Q7](01-java/02-concurrency.md#c05q7) |
| Virtual threads | chi phí chờ I/O · tài nguyên khan hiếm | [C05 · Q6](01-java/02-concurrency.md#c05q6) |
| ConcurrentHashMap | khởi tạo theo khóa · cập nhật giá trị bên trong | [C04 · Q4](01-java/02-concurrency.md#c04q4) |

## Spring Container, Boot và AOP

### 3. [Spring Framework Core](02-spring/03-spring-core.md)

- **C07 · Lắp ghép các cổng thanh toán** — Tìm nguyên nhân thiếu, thừa hoặc vòng lặp dependency.
- **C08 · Khởi tạo và sử dụng bean xuất báo cáo** — Theo dõi thời điểm tạo bean và ranh giới dùng chung giữa nhiều request.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| IoC (Inversion of Control) | quyền tạo dependency · constructor injection | [C07 · Q1](02-spring/03-spring-core.md#c07q1) |
| DI (Dependency Injection) | quyền tạo dependency · constructor injection | [C07 · Q1](02-spring/03-spring-core.md#c07q1) |
| Spring Container | BeanFactory và context · thời điểm refresh | [C08 · Q1](02-spring/03-spring-core.md#c08q1) · [C07 · Q1](02-spring/03-spring-core.md#c07q1) · [C08 · Q2](02-spring/03-spring-core.md#c08q2) |
| ApplicationContext vs BeanFactory | BeanFactory và context · thời điểm refresh | [C08 · Q1](02-spring/03-spring-core.md#c08q1) |
| Bean lifecycle | thời điểm inject · callback khởi tạo và hủy | [C08 · Q2](02-spring/03-spring-core.md#c08q2) · [C08 · Q6](02-spring/03-spring-core.md#c08q6) |
| Bean scopes | singleton theo container · dữ liệu theo request | [C08 · Q4](02-spring/03-spring-core.md#c08q4) · [C08 · Q5](02-spring/03-spring-core.md#c08q5) |
| @Component, @Service, @Repository, @Controller | stereotype và component scan · hành vi riêng của repository | [C07 · Q2](02-spring/03-spring-core.md#c07q2) · [C07 · Q3](02-spring/03-spring-core.md#c07q3) |
| @Bean vs @Component | đăng ký qua factory · phát hiện lớp tự động | [C07 · Q3](02-spring/03-spring-core.md#c07q3) |
| Constructor Injection vs Field Injection | quyền tạo dependency · constructor injection | [C07 · Q1](02-spring/03-spring-core.md#c07q1) · [C08 · Q2](02-spring/03-spring-core.md#c08q2) |
| Autowiring | phân giải theo kiểu · qualifier và primary | [C07 · Q5](02-spring/03-spring-core.md#c07q5) |
| Configuration | proxyBeanMethods · phân giải qua tham số | [C08 · Q3](02-spring/03-spring-core.md#c08q3) |
| Spring AOP | BeanPostProcessor · biên chặn lời gọi | [C08 · Q6](02-spring/03-spring-core.md#c08q6) |
| Proxy | BeanPostProcessor · biên chặn lời gọi | [C08 · Q6](02-spring/03-spring-core.md#c08q6) |
| Circular dependency | chu trình constructor · điều phối một chiều | [C07 · Q6](02-spring/03-spring-core.md#c07q6) |
| ApplicationContext initialization | BeanFactory và context · thời điểm refresh | [C08 · Q1](02-spring/03-spring-core.md#c08q1) |

### 4. [Spring Boot](02-spring/04-spring-boot.md)

- **C09 · Một starter dùng chung cho nhiều đội** — Lần theo quyết định cấu hình và lý do client mặc định biến mất.
- **C10 · Từ file cấu hình đến lúc nhận traffic** — Đối chiếu giá trị có hiệu lực với tình trạng sẵn sàng của dịch vụ.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Spring Boot là gì? | starter và BOM · vai trò framework | [C09 · Q1](02-spring/04-spring-boot.md#c09q1) |
| Spring Boot vs Spring Framework | starter và BOM · vai trò framework | [C09 · Q1](02-spring/04-spring-boot.md#c09q1) |
| Auto-configuration | báo cáo điều kiện · classpath và môi trường | [C09 · Q3](02-spring/04-spring-boot.md#c09q3) |
| Starter dependencies | starter và BOM · vai trò framework | [C09 · Q1](02-spring/04-spring-boot.md#c09q1) |
| Spring Boot application lifecycle | vòng đời runner · tín hiệu readiness | [C10 · Q5](02-spring/04-spring-boot.md#c10q5) · [C10 · Q4](02-spring/04-spring-boot.md#c10q4) · [C10 · Q6](02-spring/04-spring-boot.md#c10q6) |
| @SpringBootApplication | cấu hình gốc · phạm vi component scan | [C09 · Q2](02-spring/04-spring-boot.md#c09q2) |
| Configuration properties | bind theo kiểu · validation lúc khởi động | [C10 · Q3](02-spring/04-spring-boot.md#c10q3) |
| Profiles | profile của bean · tệp cấu hình theo môi trường | [C10 · Q1](02-spring/04-spring-boot.md#c10q1) |
| Externalized configuration | thứ tự ưu tiên · giá trị hiệu lực | [C10 · Q2](02-spring/04-spring-boot.md#c10q2) |
| YAML vs Properties | profile của bean · tệp cấu hình theo môi trường | [C10 · Q1](02-spring/04-spring-boot.md#c10q1) · [C10 · Q3](02-spring/04-spring-boot.md#c10q3) · [C10 · Q2](02-spring/04-spring-boot.md#c10q2) |
| Embedded server | server nhúng · cấp cổng khi kiểm thử | [C10 · Q4](02-spring/04-spring-boot.md#c10q4) |
| Spring Boot Actuator | quyền truy cập · exposure qua HTTP | [C10 · Q6](02-spring/04-spring-boot.md#c10q6) |
| Logging | thời điểm khởi tạo logger · phạm vi log | [C09 · Q6](02-spring/04-spring-boot.md#c09q6) |
| Custom auto-configuration | tài nguyên imports · mặc định thay thế được | [C09 · Q5](02-spring/04-spring-boot.md#c09q5) · [C09 · Q3](02-spring/04-spring-boot.md#c09q3) · [C09 · Q4](02-spring/04-spring-boot.md#c09q4) |
| Conditional annotations | sự hiện diện của lớp · sự tồn tại của bean | [C09 · Q4](02-spring/04-spring-boot.md#c09q4) |
| Application events | vòng đời runner · tín hiệu readiness | [C10 · Q5](02-spring/04-spring-boot.md#c10q5) |

### 10. [Spring AOP](02-spring/10-spring-aop.md)

- **C21 · Gắn đo đạc và audit vào checkout** — Lần theo đường đi thật của lời gọi và thứ tự các interceptor.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Aspect | join point và pointcut · advice và proceed | [C21 · Q1](02-spring/10-spring-aop.md#c21q1) |
| Advice | join point và pointcut · advice và proceed | [C21 · Q1](02-spring/10-spring-aop.md#c21q1) |
| Pointcut | join point và pointcut · advice và proceed | [C21 · Q1](02-spring/10-spring-aop.md#c21q1) |
| Join point | join point và pointcut · advice và proceed | [C21 · Q1](02-spring/10-spring-aop.md#c21q1) |
| Proxy | proxy theo interface · giới hạn kế thừa của CGLIB | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) · [C21 · Q3](02-spring/10-spring-aop.md#c21q3) |
| JDK Dynamic Proxy | proxy theo interface · giới hạn kế thừa của CGLIB | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) |
| CGLIB | proxy theo interface · giới hạn kế thừa của CGLIB | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) |
| Method interception | target trực tiếp · biên proxy | [C21 · Q3](02-spring/10-spring-aop.md#c21q3) |
| Proxy limitations | proxy theo interface · giới hạn kế thừa của CGLIB | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) · [C21 · Q3](02-spring/10-spring-aop.md#c21q3) |
| Self-invocation | target trực tiếp · biên proxy | [C21 · Q3](02-spring/10-spring-aop.md#c21q3) |
| Aspect ordering | thứ tự advisor · transaction mới cho từng lần thử | [C21 · Q5](02-spring/10-spring-aop.md#c21q5) |

## HTTP, REST và bảo mật

### 5. [Spring MVC & REST API](03-web/05-mvc-rest.md)

- **C11 · Từ trình duyệt đến phản hồi JSON** — Tìm đúng tầng làm request thất bại trong luồng MVC.
- **C12 · Hợp đồng API quản lý đơn hàng** — Giữ đúng ngữ nghĩa HTTP khi dữ liệu thay đổi và client gửi lại yêu cầu.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| HTTP protocol | tài nguyên HTTP · stateless và biểu diễn | [C12 · Q1](03-web/05-mvc-rest.md#c12q1) |
| REST principles | tài nguyên HTTP · stateless và biểu diễn | [C12 · Q1](03-web/05-mvc-rest.md#c12q1) |
| HTTP methods | thay thế và sửa một phần · vắng trường và null | [C12 · Q4](03-web/05-mvc-rest.md#c12q4) · [C12 · Q1](03-web/05-mvc-rest.md#c12q1) · [C12 · Q5](03-web/05-mvc-rest.md#c12q5) |
| HTTP status codes | 201 và 202 · nội dung của 204 | [C12 · Q6](03-web/05-mvc-rest.md#c12q6) · [C11 · Q6](03-web/05-mvc-rest.md#c11q6) · [C11 · Q8](03-web/05-mvc-rest.md#c11q8) |
| Request/Response lifecycle | điểm vào servlet · phân giải và gọi handler | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) · [C11 · Q2](03-web/05-mvc-rest.md#c11q2) · [C11 · Q7](03-web/05-mvc-rest.md#c11q7) · [C11 · Q4](03-web/05-mvc-rest.md#c11q4) |
| DispatcherServlet | điểm vào servlet · phân giải và gọi handler | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) |
| HandlerMapping | điểm vào servlet · phân giải và gọi handler | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) |
| HandlerAdapter | điểm vào servlet · phân giải và gọi handler | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) |
| Controller | tên view · serialization DTO | [C11 · Q7](03-web/05-mvc-rest.md#c11q7) |
| DTO | Content-Type và converter · lỗi đọc body | [C11 · Q4](03-web/05-mvc-rest.md#c11q4) · [C11 · Q5](03-web/05-mvc-rest.md#c11q5) |
| Request validation | constraint ở DTO · cascade validation | [C11 · Q5](03-web/05-mvc-rest.md#c11q5) |
| Exception handling | phạm vi advice · mã lỗi công khai | [C11 · Q6](03-web/05-mvc-rest.md#c11q6) |
| Interceptor | filter chain · interceptor theo handler | [C11 · Q2](03-web/05-mvc-rest.md#c11q2) |
| Filter | filter chain · interceptor theo handler | [C11 · Q2](03-web/05-mvc-rest.md#c11q2) |
| Servlet | điểm vào servlet · phân giải và gọi handler | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) |
| Content negotiation | Accept và produces · 406 và 415 | [C11 · Q8](03-web/05-mvc-rest.md#c11q8) |
| Pagination | thứ tự toàn phần · cursor ghép | [C12 · Q3](03-web/05-mvc-rest.md#c12q3) |
| API versioning | tương thích dữ liệu · vòng đời phiên bản | [C12 · Q7](03-web/05-mvc-rest.md#c12q7) |
| Idempotency | khóa theo ý định · ràng buộc duy nhất | [C12 · Q5](03-web/05-mvc-rest.md#c12q5) |
| CORS | preflight · chính sách khác nguồn | [C11 · Q3](03-web/05-mvc-rest.md#c11q3) |

### 6. [Spring Security](03-web/06-spring-security.md)

- **C13 · Đã đăng nhập nhưng không xem được đơn** — Phân biệt danh tính, quyền và phạm vi dữ liệu trên đường đi của request.
- **C14 · Phiên đăng nhập qua nhiều thiết bị** — Kiểm soát vòng đời thông tin đăng nhập và độ trễ thu hồi quyền.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Authentication vs Authorization | danh tính · quyền trên tài nguyên | [C13 · Q1](03-web/06-spring-security.md#c13q1) |
| Security Filter Chain | thứ tự matcher · chain dự phòng | [C13 · Q2](03-web/06-spring-security.md#c13q2) |
| SecurityContext | SecurityContextHolder · lưu và truyền context | [C13 · Q5](03-web/06-spring-security.md#c13q5) · [C14 · Q1](03-web/06-spring-security.md#c14q1) |
| SecurityContextHolder | SecurityContextHolder · lưu và truyền context | [C13 · Q5](03-web/06-spring-security.md#c13q5) |
| UserDetails | AuthenticationManager và provider · tải UserDetails | [C13 · Q3](03-web/06-spring-security.md#c13q3) · [C13 · Q4](03-web/06-spring-security.md#c13q4) |
| UserDetailsService | AuthenticationManager và provider · tải UserDetails | [C13 · Q3](03-web/06-spring-security.md#c13q3) |
| PasswordEncoder | salt và chi phí · matches | [C13 · Q4](03-web/06-spring-security.md#c13q4) |
| BCrypt | salt và chi phí · matches | [C13 · Q4](03-web/06-spring-security.md#c13q4) |
| Session-based authentication | phiên server · bằng chứng từng request | [C14 · Q1](03-web/06-spring-security.md#c14q1) |
| Stateless authentication | phiên server · bằng chứng từng request | [C14 · Q1](03-web/06-spring-security.md#c14q1) |
| JWT | chữ ký JWT · issuer và audience | [C14 · Q4](03-web/06-spring-security.md#c14q4) · [C14 · Q6](03-web/06-spring-security.md#c14q6) · [C14 · Q5](03-web/06-spring-security.md#c14q5) |
| OAuth2 | OIDC và OAuth2 · đối tượng nhận token | [C14 · Q3](03-web/06-spring-security.md#c14q3) |
| OpenID Connect | OIDC và OAuth2 · đối tượng nhận token | [C14 · Q3](03-web/06-spring-security.md#c14q3) |
| CSRF | cookie tự động · CSRF và CORS | [C14 · Q2](03-web/06-spring-security.md#c14q2) |
| CORS | cookie tự động · CSRF và CORS | [C14 · Q2](03-web/06-spring-security.md#c14q2) |
| Role vs Authority | tiền tố role · authority chính xác | [C13 · Q6](03-web/06-spring-security.md#c13q6) |
| Method-level security | method security · quyền trên từng đối tượng | [C13 · Q7](03-web/06-spring-security.md#c13q7) |
| Access control | danh tính · quyền trên tài nguyên | [C13 · Q1](03-web/06-spring-security.md#c13q1) · [C13 · Q6](03-web/06-spring-security.md#c13q6) · [C13 · Q7](03-web/06-spring-security.md#c13q7) |

## Dữ liệu, giao dịch và cache

### 7. [Spring Data JPA & Hibernate](04-data/07-jpa-hibernate.md)

- **C15 · Sửa và xóa dòng đơn trong một giao dịch** — Xác định đối tượng nào đang được theo dõi và bao giờ dữ liệu bền.
- **C16 · Màn hình tra cứu và xuất dữ liệu lớn** — Điều khiển lượng dữ liệu đọc, số truy vấn và bộ nhớ của ORM.
- **C17 · Hai người giữ chiếc ghế cuối** — So sánh các chiến lược tranh chấp và xử lý xung đột khi ghi.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| ORM | hợp đồng JPA và provider · tên trong JPQL và SQL | [C15 · Q1](04-data/07-jpa-hibernate.md#c15q1) |
| JPA vs Hibernate | hợp đồng JPA và provider · tên trong JPQL và SQL | [C15 · Q1](04-data/07-jpa-hibernate.md#c15q1) |
| Entity lifecycle | bốn trạng thái entity · điều kiện gọi remove | [C15 · Q5](04-data/07-jpa-hibernate.md#c15q5) · [C15 · Q2](04-data/07-jpa-hibernate.md#c15q2) · [C15 · Q3](04-data/07-jpa-hibernate.md#c15q3) · [C15 · Q4](04-data/07-jpa-hibernate.md#c15q4) |
| Persistence Context | định danh theo context · cache cấp một | [C15 · Q2](04-data/07-jpa-hibernate.md#c15q2) · [C15 · Q3](04-data/07-jpa-hibernate.md#c15q3) · [C16 · Q5](04-data/07-jpa-hibernate.md#c16q5) |
| EntityManager | bốn trạng thái entity · điều kiện gọi remove | [C15 · Q5](04-data/07-jpa-hibernate.md#c15q5) |
| Dirty checking | dirty checking · trạng thái sau clear | [C15 · Q3](04-data/07-jpa-hibernate.md#c15q3) |
| First-level cache | định danh theo context · cache cấp một | [C15 · Q2](04-data/07-jpa-hibernate.md#c15q2) |
| Second-level cache | phạm vi cache · evict sau ghi ngoài ORM | [C16 · Q5](04-data/07-jpa-hibernate.md#c16q5) |
| Transaction | đồng bộ SQL · độ bền sau commit | [C15 · Q8](04-data/07-jpa-hibernate.md#c15q8) · [C16 · Q2](04-data/07-jpa-hibernate.md#c16q2) · [C15 · Q5](04-data/07-jpa-hibernate.md#c15q5) |
| Lazy loading | thời điểm nạp · session lúc serialize | [C16 · Q1](04-data/07-jpa-hibernate.md#c16q1) |
| Eager loading | thời điểm nạp · session lúc serialize | [C16 · Q1](04-data/07-jpa-hibernate.md#c16q1) |
| N+1 query problem | mẫu N+1 · kế hoạch fetch | [C16 · Q2](04-data/07-jpa-hibernate.md#c16q2) |
| JPQL | hợp đồng JPA và provider · tên trong JPQL và SQL | [C15 · Q1](04-data/07-jpa-hibernate.md#c15q1) |
| Native Query | hợp đồng JPA và provider · tên trong JPQL và SQL | [C15 · Q1](04-data/07-jpa-hibernate.md#c15q1) |
| Criteria API | predicate động · điều kiện bắt buộc | [C16 · Q4](04-data/07-jpa-hibernate.md#c16q4) |
| Specification | predicate động · điều kiện bắt buộc | [C16 · Q4](04-data/07-jpa-hibernate.md#c16q4) |
| Entity relationships | owning side · đồng bộ hai phía | [C15 · Q6](04-data/07-jpa-hibernate.md#c15q6) · [C15 · Q7](04-data/07-jpa-hibernate.md#c15q7) |
| Cascade | cascade thao tác · quyền sở hữu vòng đời | [C15 · Q7](04-data/07-jpa-hibernate.md#c15q7) · [C15 · Q6](04-data/07-jpa-hibernate.md#c15q6) |
| Orphan removal | cascade thao tác · quyền sở hữu vòng đời | [C15 · Q7](04-data/07-jpa-hibernate.md#c15q7) |
| Fetch Join | số dòng SQL · thứ tự phân trang cha | [C16 · Q3](04-data/07-jpa-hibernate.md#c16q3) · [C16 · Q2](04-data/07-jpa-hibernate.md#c16q2) |
| Optimistic locking | phiên bản mong đợi · số dòng cập nhật | [C17 · Q1](04-data/07-jpa-hibernate.md#c17q1) · [C17 · Q3](04-data/07-jpa-hibernate.md#c17q3) · [C17 · Q4](04-data/07-jpa-hibernate.md#c17q4) |
| Pessimistic locking | khóa trước khi sửa · thời gian giữ khóa | [C17 · Q2](04-data/07-jpa-hibernate.md#c17q2) · [C17 · Q5](04-data/07-jpa-hibernate.md#c17q5) |
| Pagination | số dòng SQL · thứ tự phân trang cha | [C16 · Q3](04-data/07-jpa-hibernate.md#c16q3) |
| Batch processing | batch JDBC · flush và clear theo lô | [C16 · Q6](04-data/07-jpa-hibernate.md#c16q6) |

### 8. [Transaction Management](04-data/08-transaction.md)

- **C18 · Ghi sổ, audit và hoàn tác từng phần** — Dự đoán chính xác dữ liệu còn lại sau từng đường lỗi.
- **C19 · Giao dịch qua ranh giới mạng** — Xác định snapshot, thời gian giữ khóa và trách nhiệm khi hai hệ thống lệch nhau.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| ACID | bốn tính chất ACID · bảo toàn tổng | [C18 · Q1](04-data/08-transaction.md#c18q1) |
| Transaction | transaction interceptor · ranh giới use case | [C18 · Q2](04-data/08-transaction.md#c18q2) |
| @Transactional | transaction interceptor · ranh giới use case | [C18 · Q2](04-data/08-transaction.md#c18q2) |
| Transaction propagation | phạm vi REQUIRED · cờ rollback-only | [C18 · Q5](04-data/08-transaction.md#c18q5) · [C18 · Q6](04-data/08-transaction.md#c18q6) · [C18 · Q7](04-data/08-transaction.md#c18q7) · [C18 · Q8](04-data/08-transaction.md#c18q8) |
| Transaction isolation | các hiện tượng đọc · snapshot theo câu lệnh | [C19 · Q1](04-data/08-transaction.md#c19q1) |
| Rollback | quy tắc mặc định · rollbackFor | [C18 · Q4](04-data/08-transaction.md#c18q4) |
| Read-only transaction | readOnly và timeout · hạn riêng của HTTP | [C19 · Q2](04-data/08-transaction.md#c19q2) |
| Transaction timeout | readOnly và timeout · hạn riêng của HTTP | [C19 · Q2](04-data/08-transaction.md#c19q2) |
| Nested transactions | savepoint · trạng thái JPA trong bộ nhớ | [C18 · Q7](04-data/08-transaction.md#c18q7) |
| Distributed transactions | điều kiện áp dụng 2PC · hành động bù của saga | [C19 · Q4](04-data/08-transaction.md#c19q4) · [C19 · Q5](04-data/08-transaction.md#c19q5) |
| Database locking | điều kiện tại nơi ghi · tính nguyên tử nhiều dòng | [C19 · Q3](04-data/08-transaction.md#c19q3) |
| Transaction boundaries | transaction interceptor · ranh giới use case | [C18 · Q2](04-data/08-transaction.md#c18q2) · [C19 · Q2](04-data/08-transaction.md#c19q2) · [C19 · Q3](04-data/08-transaction.md#c19q3) |
| Self-invocation problem | self-invocation · giao dịch tường minh | [C18 · Q3](04-data/08-transaction.md#c18q3) |

### 9. [Database & SQL](04-data/09-database-sql.md)

- **C20 · Báo cáo doanh thu vừa sai vừa chậm** — Kiểm tra đúng tập dữ liệu trước khi tối ưu đường đọc và tranh chấp khi ghi.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| SQL | ngữ nghĩa LEFT JOIN · đếm giá trị khác null | [C20 · Q1](04-data/09-database-sql.md#c20q1) · [C20 · Q4](04-data/09-database-sql.md#c20q4) · [C20 · Q2](04-data/09-database-sql.md#c20q2) · [C20 · Q5](04-data/09-database-sql.md#c20q5) |
| Index | tiền tố B-tree · thứ tự cột và sắp xếp | [C20 · Q4](04-data/09-database-sql.md#c20q4) |
| Composite index | tiền tố B-tree · thứ tự cột và sắp xếp | [C20 · Q4](04-data/09-database-sql.md#c20q4) |
| B-Tree | tiền tố B-tree · thứ tự cột và sắp xếp | [C20 · Q4](04-data/09-database-sql.md#c20q4) |
| Query execution plan | ước lượng và số dòng thực · chi phí đọc block | [C20 · Q6](04-data/09-database-sql.md#c20q6) |
| JOIN | ngữ nghĩa LEFT JOIN · đếm giá trị khác null | [C20 · Q1](04-data/09-database-sql.md#c20q1) |
| Subquery | NOT EXISTS · logic ba giá trị với null | [C20 · Q2](04-data/09-database-sql.md#c20q2) |
| Normalization | chuẩn hóa dữ liệu hiện tại · snapshot lịch sử | [C20 · Q3](04-data/09-database-sql.md#c20q3) |
| Denormalization | chuẩn hóa dữ liệu hiện tại · snapshot lịch sử | [C20 · Q3](04-data/09-database-sql.md#c20q3) |
| ACID | vòng khóa database · thử lại cả giao dịch | [C20 · Q8](04-data/09-database-sql.md#c20q8) |
| Isolation levels | vòng khóa database · thử lại cả giao dịch | [C20 · Q8](04-data/09-database-sql.md#c20q8) |
| Locking | vòng khóa database · thử lại cả giao dịch | [C20 · Q8](04-data/09-database-sql.md#c20q8) |
| Deadlock | vòng khóa database · thử lại cả giao dịch | [C20 · Q8](04-data/09-database-sql.md#c20q8) |
| Connection pool | thời gian giữ kết nối · nhu cầu pool theo tải | [C20 · Q7](04-data/09-database-sql.md#c20q7) |
| Database transaction | vòng khóa database · thử lại cả giao dịch | [C20 · Q8](04-data/09-database-sql.md#c20q8) |
| Optimizing slow queries | ước lượng và số dòng thực · chi phí đọc block | [C20 · Q6](04-data/09-database-sql.md#c20q6) · [C20 · Q7](04-data/09-database-sql.md#c20q7) |
| Pagination | chi phí bỏ dòng · mốc cursor | [C20 · Q5](04-data/09-database-sql.md#c20q5) |
| Database migration | chuẩn hóa dữ liệu hiện tại · snapshot lịch sử | [C20 · Q3](04-data/09-database-sql.md#c20q3) |

### 11. [Caching](04-data/11-caching.md)

- **C22 · Giá bán cũ sau chiến dịch giảm giá** — Bảo vệ tính đúng của cache trong lúc ghi và khi tăng tải.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Cache abstraction | cache-aside · điều kiện ghi kết quả | [C22 · Q1](04-data/11-caching.md#c22q1) |
| @Cacheable | cache-aside · điều kiện ghi kết quả | [C22 · Q1](04-data/11-caching.md#c22q1) |
| @CachePut | CachePut và CacheEvict · phạm vi vô hiệu hóa | [C22 · Q3](04-data/11-caching.md#c22q3) |
| @CacheEvict | CachePut và CacheEvict · phạm vi vô hiệu hóa | [C22 · Q3](04-data/11-caching.md#c22q3) |
| Cache invalidation | cuộc đua đọc lại · ranh giới sau commit | [C22 · Q4](04-data/11-caching.md#c22q4) · [C22 · Q3](04-data/11-caching.md#c22q3) |
| Redis | chi phí mạng và chia sẻ · TTL và eviction do thiếu bộ nhớ | [C22 · Q6](04-data/11-caching.md#c22q6) |
| Local cache | chi phí mạng và chia sẻ · TTL và eviction do thiếu bộ nhớ | [C22 · Q6](04-data/11-caching.md#c22q6) |
| Distributed cache | chi phí mạng và chia sẻ · TTL và eviction do thiếu bộ nhớ | [C22 · Q6](04-data/11-caching.md#c22q6) |
| Cache consistency | cuộc đua đọc lại · ranh giới sau commit | [C22 · Q4](04-data/11-caching.md#c22q4) · [C22 · Q3](04-data/11-caching.md#c22q3) · [C22 · Q2](04-data/11-caching.md#c22q2) |
| Cache stampede | gộp lần nạp · phạm vi đồng bộ của provider | [C22 · Q5](04-data/11-caching.md#c22q5) |
| TTL | chi phí mạng và chia sẻ · TTL và eviction do thiếu bộ nhớ | [C22 · Q6](04-data/11-caching.md#c22q6) |
| Eviction policies | chi phí mạng và chia sẻ · TTL và eviction do thiếu bộ nhớ | [C22 · Q6](04-data/11-caching.md#c22q6) |

## Kiến trúc và hệ phân tán

### 12. [Microservices & Distributed Systems](05-distributed/12-microservices.md)

- **C23 · Tách kho và thanh toán khỏi dịch vụ đơn** — Thiết kế ranh giới, theo dấu timeout và khôi phục sau giao nhận lặp.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Monolith vs Microservices | ràng buộc module · chi phí tách tiến trình | [C23 · Q1](05-distributed/12-microservices.md#c23q1) |
| Service discovery | discovery và gateway · cân bằng tải | [C23 · Q3](05-distributed/12-microservices.md#c23q3) |
| API Gateway | discovery và gateway · cân bằng tải | [C23 · Q3](05-distributed/12-microservices.md#c23q3) |
| Load balancing | discovery và gateway · cân bằng tải | [C23 · Q3](05-distributed/12-microservices.md#c23q3) |
| Inter-service communication | giao tiếp đồng bộ · hợp đồng sự kiện | [C23 · Q2](05-distributed/12-microservices.md#c23q2) · [C23 · Q6](05-distributed/12-microservices.md#c23q6) |
| REST vs gRPC | giao tiếp đồng bộ · hợp đồng sự kiện | [C23 · Q2](05-distributed/12-microservices.md#c23q2) |
| Message queue | giao tiếp đồng bộ · hợp đồng sự kiện | [C23 · Q2](05-distributed/12-microservices.md#c23q2) |
| Kafka | giao tiếp đồng bộ · hợp đồng sự kiện | [C23 · Q2](05-distributed/12-microservices.md#c23q2) |
| RabbitMQ | giao tiếp đồng bộ · hợp đồng sự kiện | [C23 · Q2](05-distributed/12-microservices.md#c23q2) |
| Event-driven architecture | khoảng trống dual write · ghi sự kiện cùng transaction | [C23 · Q8](05-distributed/12-microservices.md#c23q8) · [C23 · Q9](05-distributed/12-microservices.md#c23q9) |
| Distributed transaction | transaction cục bộ · đối soát và hành động bù | [C23 · Q7](05-distributed/12-microservices.md#c23q7) · [C23 · Q8](05-distributed/12-microservices.md#c23q8) · [C23 · Q9](05-distributed/12-microservices.md#c23q9) |
| Saga pattern | transaction cục bộ · đối soát và hành động bù | [C23 · Q7](05-distributed/12-microservices.md#c23q7) |
| Outbox pattern | khoảng trống dual write · ghi sự kiện cùng transaction | [C23 · Q8](05-distributed/12-microservices.md#c23q8) |
| Retry | số lần gọi nhân lên · ngân sách retry | [C23 · Q4](05-distributed/12-microservices.md#c23q4) |
| Circuit breaker | tốc độ vào · trạng thái circuit breaker | [C23 · Q5](05-distributed/12-microservices.md#c23q5) |
| Rate limiting | tốc độ vào · trạng thái circuit breaker | [C23 · Q5](05-distributed/12-microservices.md#c23q5) |
| Idempotency | khóa consumer và sự kiện · tính nguyên tử của ghi dấu | [C23 · Q9](05-distributed/12-microservices.md#c23q9) · [C23 · Q7](05-distributed/12-microservices.md#c23q7) |
| Distributed tracing | trace và span · mã nghiệp vụ qua lần thử | [C23 · Q6](05-distributed/12-microservices.md#c23q6) |
| Observability | trace và span · mã nghiệp vụ qua lần thử | [C23 · Q6](05-distributed/12-microservices.md#c23q6) |
| Eventual consistency | transaction cục bộ · đối soát và hành động bù | [C23 · Q7](05-distributed/12-microservices.md#c23q7) |

### 15. [System Design & Backend Architecture](05-distributed/15-system-design.md)

- **C26 · Mở rộng API và thông báo sau mua hàng** — Ước lượng tải và duy trì cam kết khi thành phần phụ gặp lỗi.
- **C27 · Dịch vụ nhập tệp và tra cứu tiến độ** — Theo dõi một tệp qua upload, xử lý lại, cập nhật trạng thái và phục hồi.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Layered Architecture | phụ thuộc vào abstraction · Strategy theo kênh | [C26 · Q1](05-distributed/15-system-design.md#c26q1) |
| Clean Architecture | phụ thuộc vào abstraction · Strategy theo kênh | [C26 · Q1](05-distributed/15-system-design.md#c26q1) |
| Hexagonal Architecture | phụ thuộc vào abstraction · Strategy theo kênh | [C26 · Q1](05-distributed/15-system-design.md#c26q1) |
| SOLID | phụ thuộc vào abstraction · Strategy theo kênh | [C26 · Q1](05-distributed/15-system-design.md#c26q1) |
| Design Patterns | phụ thuộc vào abstraction · Strategy theo kênh | [C26 · Q1](05-distributed/15-system-design.md#c26q1) |
| Scalability | lưu lượng và độ trễ · dư địa công suất | [C26 · Q3](05-distributed/15-system-design.md#c26q3) · [C26 · Q4](05-distributed/15-system-design.md#c26q4) · [C26 · Q5](05-distributed/15-system-design.md#c26q5) |
| High availability | tách pool và deadline · fallback theo nghiệp vụ | [C26 · Q5](05-distributed/15-system-design.md#c26q5) · [C26 · Q3](05-distributed/15-system-design.md#c26q3) · [C27 · Q5](05-distributed/15-system-design.md#c27q5) |
| Fault tolerance | tách pool và deadline · fallback theo nghiệp vụ | [C26 · Q5](05-distributed/15-system-design.md#c26q5) |
| Horizontal scaling | lưu lượng và độ trễ · dư địa công suất | [C26 · Q3](05-distributed/15-system-design.md#c26q3) |
| Vertical scaling | lưu lượng và độ trễ · dư địa công suất | [C26 · Q3](05-distributed/15-system-design.md#c26q3) |
| Stateless services | lưu lượng và độ trễ · dư địa công suất | [C26 · Q3](05-distributed/15-system-design.md#c26q3) |
| API design | ý định checkout · xử lý cạnh tranh bằng unique | [C26 · Q6](05-distributed/15-system-design.md#c26q6) · [C26 · Q3](05-distributed/15-system-design.md#c26q3) · [C26 · Q4](05-distributed/15-system-design.md#c26q4) |
| Rate limiting | khóa theo cửa sổ · burst ở biên thời gian | [C26 · Q4](05-distributed/15-system-design.md#c26q4) |
| Idempotency | ý định checkout · xử lý cạnh tranh bằng unique | [C26 · Q6](05-distributed/15-system-design.md#c26q6) · [C26 · Q7](05-distributed/15-system-design.md#c26q7) |
| Resilience | khóa theo lần giao · đối soát lỗi chưa rõ | [C26 · Q7](05-distributed/15-system-design.md#c26q7) |
| Data consistency | mô hình đọc riêng · phiên bản snapshot | [C27 · Q4](05-distributed/15-system-design.md#c27q4) · [C26 · Q6](05-distributed/15-system-design.md#c26q6) · [C27 · Q3](05-distributed/15-system-design.md#c27q3) |
| CQRS | mô hình đọc riêng · phiên bản snapshot | [C27 · Q4](05-distributed/15-system-design.md#c27q4) |
| Event-driven architecture | checkpoint và khóa dòng · phát lại an toàn | [C27 · Q3](05-distributed/15-system-design.md#c27q3) · [C27 · Q4](05-distributed/15-system-design.md#c27q4) · [C27 · Q5](05-distributed/15-system-design.md#c27q5) |

## Kiểm thử và vận hành

### 13. [Testing trong Spring Boot](06-quality/13-testing.md)

- **C24 · Test xanh nhưng đơn hàng không hoàn tất** — Chọn phạm vi test đủ để nhìn thấy từng loại lỗi.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| Unit testing | kiểm thử thuần nghiệp vụ · giá trị sát ngưỡng | [C24 · Q1](06-quality/13-testing.md#c24q1) |
| Integration testing | hệ quản trị thật · mapping và constraint | [C24 · Q4](06-quality/13-testing.md#c24q4) · [C24 · Q3](06-quality/13-testing.md#c24q3) · [C24 · Q5](06-quality/13-testing.md#c24q5) |
| Mocking | mock và spy · thời điểm gọi phương thức thật | [C24 · Q2](06-quality/13-testing.md#c24q2) |
| Mockito | mock và spy · thời điểm gọi phương thức thật | [C24 · Q2](06-quality/13-testing.md#c24q2) |
| JUnit 5 | kiểm thử thuần nghiệp vụ · giá trị sát ngưỡng | [C24 · Q1](06-quality/13-testing.md#c24q1) |
| @SpringBootTest | phạm vi web slice · MockMvc và filter | [C24 · Q3](06-quality/13-testing.md#c24q3) |
| @WebMvcTest | phạm vi web slice · MockMvc và filter | [C24 · Q3](06-quality/13-testing.md#c24q3) |
| @DataJpaTest | hệ quản trị thật · mapping và constraint | [C24 · Q4](06-quality/13-testing.md#c24q4) |
| Testcontainers | hệ quản trị thật · mapping và constraint | [C24 · Q4](06-quality/13-testing.md#c24q4) |
| MockMvc | phạm vi web slice · MockMvc và filter | [C24 · Q3](06-quality/13-testing.md#c24q3) |
| Test isolation | tín hiệu hoàn tất · cô lập trạng thái giữa test | [C24 · Q6](06-quality/13-testing.md#c24q6) · [C24 · Q5](06-quality/13-testing.md#c24q5) |
| Testing transactions | giao dịch do test quản lý · thời điểm commit thật | [C24 · Q5](06-quality/13-testing.md#c24q5) |

### 14. [Logging, Monitoring & Production Troubleshooting](06-quality/14-production.md)

- **C25 · Điều tra checkout chậm qua nhiều dịch vụ** — Dùng tín hiệu quan sát để thu hẹp giả thuyết và kiểm chứng kết luận.

| Chủ đề con trong nguồn | Khái niệm cần vận dụng | Lượt hỏi |
|---|---|---|
| SLF4J | mức log và cấu trúc · giới hạn dữ liệu được ghi | [C25 · Q1](06-quality/14-production.md#c25q1) |
| Logback | mức log và cấu trúc · giới hạn dữ liệu được ghi | [C25 · Q1](06-quality/14-production.md#c25q1) |
| Logging levels | mức log và cấu trúc · giới hạn dữ liệu được ghi | [C25 · Q1](06-quality/14-production.md#c25q1) |
| Structured logging | mức log và cấu trúc · giới hạn dữ liệu được ghi | [C25 · Q1](06-quality/14-production.md#c25q1) |
| MDC | MDC theo luồng · dọn và chuyển ngữ cảnh | [C25 · Q2](06-quality/14-production.md#c25q2) |
| Metrics | histogram và p95 · nhãn metric và lưu lượng | [C25 · Q4](06-quality/14-production.md#c25q4) · [C25 · Q3](06-quality/14-production.md#c25q3) |
| Spring Boot Actuator | histogram và p95 · nhãn metric và lưu lượng | [C25 · Q4](06-quality/14-production.md#c25q4) |
| Prometheus | histogram và p95 · nhãn metric và lưu lượng | [C25 · Q4](06-quality/14-production.md#c25q4) |
| Grafana | histogram và p95 · nhãn metric và lưu lượng | [C25 · Q4](06-quality/14-production.md#c25q4) |
| Distributed tracing | trace context · đường thực thi quyết định độ trễ | [C25 · Q3](06-quality/14-production.md#c25q3) |
| OpenTelemetry | trace context · đường thực thi quyết định độ trễ | [C25 · Q3](06-quality/14-production.md#c25q3) |
| Thread dump | thread dump và chủ khóa · cạn pool và vòng chờ | [C25 · Q5](06-quality/14-production.md#c25q5) |
| Heap dump | heap sau GC · đường tới GC roots | [C25 · Q7](06-quality/14-production.md#c25q7) |
| CPU profiling | lấy mẫu CPU · chuẩn hóa theo tải | [C25 · Q6](06-quality/14-production.md#c25q6) |
| Memory leak investigation | heap sau GC · đường tới GC roots | [C25 · Q7](06-quality/14-production.md#c25q7) |
| Production debugging | thread dump và chủ khóa · cạn pool và vòng chờ | [C25 · Q5](06-quality/14-production.md#c25q5) · [C25 · Q6](06-quality/14-production.md#c25q6) · [C25 · Q7](06-quality/14-production.md#c25q7) |

## Mối liên hệ giữa các nhóm

- Lời gọi HTTP đi từ C11 qua C13 đến bean ở C08. Proxy tại C21 quyết định ranh giới giao dịch C18, rồi persistence context tại C15 đồng bộ xuống SQL ở C20.
- Khi đọc chậm, đối chiếu số truy vấn C16 với cache C22, kích thước hàng đợi C05 và tín hiệu C25 trước khi tăng số máy ở C26.
- Nếu tiến trình chết sau commit, nối C19 với outbox C23 và thử phát lại theo C24. Job nhập tệp C27 cũng cần quy tắc chống lặp như API ở C12.
