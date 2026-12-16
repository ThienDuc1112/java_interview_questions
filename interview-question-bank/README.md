# Phỏng vấn kỹ thuật Java Backend

**6 nhóm kiến thức · 15 chủ đề · 27 chuỗi phỏng vấn · 207 lượt hỏi chính**

Bộ câu hỏi được xây dựng từ [questions-topic.md](../questions-topic.md). Mỗi cuộc phỏng vấn bắt đầu bằng một quyết định kỹ thuật, rồi thay đổi điều kiện để kiểm tra xem lời giải còn đúng đến đâu. 180 lượt có đoạn code, cấu hình, câu lệnh hoặc minh họa luồng xử lý. 27 lượt cuối chuỗi là tình huống thực tế mô phỏng. Các nhánh hỏi thêm không được cộng lần nữa vào tổng.

[Bản đồ kiến thức](knowledge-map.md) nối 265 dòng chủ đề con với khái niệm và đáp án. [Coverage Matrix](coverage-matrix.md) giữ nguyên 156 câu hỏi mẫu và dẫn tới lượt hỏi tương ứng.

## Cách luyện

1. **Tự luyện.** Chọn một chuỗi, đọc phần “Interviewer hỏi” và xem ví dụ nếu có. Che đáp án, nói thành lời trong 60–90 giây. Nêu điều kiện để kết luận đúng và một dấu hiệu có thể khiến bạn đổi ý.
2. **Phỏng vấn thử.** Người hỏi dùng mục tiêu đầu chuỗi để chọn trọng tâm. Sau Q2, dùng phần Conditional Follow-ups ngay cuối chuỗi. Nếu câu trả lời sai, dùng phản ví dụ. Nếu thiếu, hỏi đúng ý chưa nêu. Khi đã hiểu, đi tiếp hoặc nhảy tới ca thực tế.
3. **Đào sâu.** Với ca cuối, chỉ đưa bối cảnh, triệu chứng và ràng buộc. Cho ứng viên hỏi thêm, đề xuất tối thiểu hai giả thuyết khi dữ kiện còn mở và chọn phép đo có thể phân biệt chúng. Các số liệu là giả định của đề bài.
4. **Chấm.** Dùng Interviewer Evaluation của từng chuỗi để ghi bằng chứng theo ba mức. Junior giải thích được cơ chế cơ bản. Middle dự đoán được hành vi khi điều kiện thay đổi và biết kiểm thử. Senior chỉ rõ rủi ro, chi phí và cách đo hiệu quả. Một dấu hiệu cảnh báo nên dẫn tới câu kiểm tra lại trước khi kết luận.

Một buổi 45 phút có thể dành 5 phút thống nhất giả định, 15 phút cho các lượt nền tảng, 10 phút đọc code, 10 phút cho ca cuối và 5 phút phản hồi. Mỗi mã C là duy nhất trong bộ, số Q bắt đầu lại từ 1 trong từng chuỗi.

## Danh mục

### 1. Java và JVM

| Chủ đề | Chuỗi | Lượt hỏi | Chọn cuộc phỏng vấn |
|---|---:|---:|---|
| [Java Core](01-java/01-java-core.md) | 3 | 25 | [C01 · Mở rộng thanh toán bằng plugin](01-java/01-java-core.md#c01)<br>[C02 · Giỏ hàng mất dấu sản phẩm](01-java/01-java-core.md#c02)<br>[C03 · Đường xuất báo cáo triệu dòng](01-java/01-java-core.md#c03) |
| [Java Concurrency & Multithreading](01-java/02-concurrency.md) | 3 | 23 | [C04 · Nhiều người cùng cập nhật tồn kho](01-java/02-concurrency.md#c04)<br>[C05 · Hàng đợi xử lý đơn vào giờ cao điểm](01-java/02-concurrency.md#c05)<br>[C06 · Ghép kết quả từ nhiều tác vụ](01-java/02-concurrency.md#c06) |

### 2. Spring Container, Boot và AOP

| Chủ đề | Chuỗi | Lượt hỏi | Chọn cuộc phỏng vấn |
|---|---:|---:|---|
| [Spring Framework Core](02-spring/03-spring-core.md) | 2 | 14 | [C07 · Lắp ghép các cổng thanh toán](02-spring/03-spring-core.md#c07)<br>[C08 · Khởi tạo và sử dụng bean xuất báo cáo](02-spring/03-spring-core.md#c08) |
| [Spring Boot](02-spring/04-spring-boot.md) | 2 | 14 | [C09 · Một starter dùng chung cho nhiều đội](02-spring/04-spring-boot.md#c09)<br>[C10 · Từ file cấu hình đến lúc nhận traffic](02-spring/04-spring-boot.md#c10) |
| [Spring AOP](02-spring/10-spring-aop.md) | 1 | 7 | [C21 · Gắn đo đạc và audit vào checkout](02-spring/10-spring-aop.md#c21) |

### 3. HTTP, REST và bảo mật

| Chủ đề | Chuỗi | Lượt hỏi | Chọn cuộc phỏng vấn |
|---|---:|---:|---|
| [Spring MVC & REST API](03-web/05-mvc-rest.md) | 2 | 17 | [C11 · Từ trình duyệt đến phản hồi JSON](03-web/05-mvc-rest.md#c11)<br>[C12 · Hợp đồng API quản lý đơn hàng](03-web/05-mvc-rest.md#c12) |
| [Spring Security](03-web/06-spring-security.md) | 2 | 15 | [C13 · Đã đăng nhập nhưng không xem được đơn](03-web/06-spring-security.md#c13)<br>[C14 · Phiên đăng nhập qua nhiều thiết bị](03-web/06-spring-security.md#c14) |

### 4. Dữ liệu, giao dịch và cache

| Chủ đề | Chuỗi | Lượt hỏi | Chọn cuộc phỏng vấn |
|---|---:|---:|---|
| [Spring Data JPA & Hibernate](04-data/07-jpa-hibernate.md) | 3 | 22 | [C15 · Sửa và xóa dòng đơn trong một giao dịch](04-data/07-jpa-hibernate.md#c15)<br>[C16 · Màn hình tra cứu và xuất dữ liệu lớn](04-data/07-jpa-hibernate.md#c16)<br>[C17 · Hai người giữ chiếc ghế cuối](04-data/07-jpa-hibernate.md#c17) |
| [Transaction Management](04-data/08-transaction.md) | 2 | 15 | [C18 · Ghi sổ, audit và hoàn tác từng phần](04-data/08-transaction.md#c18)<br>[C19 · Giao dịch qua ranh giới mạng](04-data/08-transaction.md#c19) |
| [Database & SQL](04-data/09-database-sql.md) | 1 | 9 | [C20 · Báo cáo doanh thu vừa sai vừa chậm](04-data/09-database-sql.md#c20) |
| [Caching](04-data/11-caching.md) | 1 | 7 | [C22 · Giá bán cũ sau chiến dịch giảm giá](04-data/11-caching.md#c22) |

### 5. Kiến trúc và hệ phân tán

| Chủ đề | Chuỗi | Lượt hỏi | Chọn cuộc phỏng vấn |
|---|---:|---:|---|
| [Microservices & Distributed Systems](05-distributed/12-microservices.md) | 1 | 10 | [C23 · Tách kho và thanh toán khỏi dịch vụ đơn](05-distributed/12-microservices.md#c23) |
| [System Design & Backend Architecture](05-distributed/15-system-design.md) | 2 | 14 | [C26 · Mở rộng API và thông báo sau mua hàng](05-distributed/15-system-design.md#c26)<br>[C27 · Dịch vụ nhập tệp và tra cứu tiến độ](05-distributed/15-system-design.md#c27) |

### 6. Kiểm thử và vận hành

| Chủ đề | Chuỗi | Lượt hỏi | Chọn cuộc phỏng vấn |
|---|---:|---:|---|
| [Testing trong Spring Boot](06-quality/13-testing.md) | 1 | 7 | [C24 · Test xanh nhưng đơn hàng không hoàn tất](06-quality/13-testing.md#c24) |
| [Logging, Monitoring & Production Troubleshooting](06-quality/14-production.md) | 1 | 8 | [C25 · Điều tra checkout chậm qua nhiều dịch vụ](06-quality/14-production.md#c25) |

## Lộ trình đề xuất

| Chặng | Chuỗi | Điều cần làm được sau khi luyện |
|---|---|---|
| 1 · Java | C01–C06 | Dự đoán output, vẽ đường tham chiếu và lập lịch xen kẽ giữa các luồng. |
| 2 · Spring | C07–C10 và C21 | Lần theo quá trình khởi tạo bean, cấu hình và lời gọi đi qua proxy. |
| 3 · Web | C11–C14 | Xác định request dừng ở tầng nào và bảo vệ đúng phạm vi dữ liệu. |
| 4 · Dữ liệu | C15–C20 và C22 | Dự đoán SQL, kết quả commit và trạng thái cache dưới tải đồng thời. |
| 5 · Hệ phân tán | C23, C26 và C27 | Đặt ranh giới xử lý lặp, tính công suất và thiết kế phục hồi. |
| 6 · Chứng minh | C24 và C25 | Viết phép thử có thể bác bỏ giả thuyết và đọc tín hiệu production. |

**Buổi thử đầu tiên** có thể bắt đầu ở [C15 · Sửa và xóa dòng đơn trong một giao dịch](04-data/07-jpa-hibernate.md#c15). Nếu ứng viên giải thích được dirty checking, chuyển sang [C18 · Ghi sổ, audit và hoàn tác từng phần](04-data/08-transaction.md#c18) và kết thúc ở [C24 · Test xanh nhưng đơn hàng không hoàn tất](06-quality/13-testing.md#c24) để kiểm chứng sự khác nhau giữa flush, commit và rollback trong test.

## Chạy ví dụ

[PhongVanJava.java](01-java/PhongVanJava.java) gồm 18 phép kiểm tra độc lập có mã C và Q tương ứng. Từ thư mục chứa file nguồn, chạy bằng JDK 21.

```powershell
java "-Dfile.encoding=UTF-8" interview-question-bank/01-java/PhongVanJava.java
```

Kết quả mong đợi là `Passed: 18`. C02 Q6 minh họa hành vi quan sát được trên OpenJDK 21 khi khóa bị sửa. Hợp đồng Map không bảo đảm kết quả sau khi thay đổi trạng thái dùng trong so sánh khóa.

Các đoạn Markdown dùng bối cảnh riêng của từng câu. Ví dụ có thể lược import, lớp bao, constructor, helper, repository hoặc các trường đã inject. Mã giả và luồng trạng thái dùng để thảo luận thiết kế. Java lấy mốc 21, Spring Boot 3.x với Spring Framework 6.x và Jakarta. Ví dụ @MockitoBean cần Framework 6.2. Với Spring MVC và AOP, giả định ứng dụng servlet và quản lý qua proxy nếu không ghi cách khác. SQL có RETURNING, ON CONFLICT, SKIP LOCKED hoặc tên hàm riêng dùng PostgreSQL 17. Các tham số như `:id` do tầng gọi bind.

18 phép kiểm tra Java đã chạy trên OpenJDK 21. Các ví dụ tích hợp Spring, PostgreSQL, Redis, broker và quan sát hệ thống cần hạ tầng riêng và chưa được chạy tích hợp ở đây.

## Tra cứu kỹ thuật

- Java SE 21 có mô tả [quy tắc nhận việc của ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html) và [ngữ nghĩa của CompletableFuture](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html).
- Spring mô tả [cơ chế proxy](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html), [transaction qua annotation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html), [propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html) và [MockitoBean](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-mockitobean.html). Boot có tài liệu về [cấu hình bên ngoài](https://docs.spring.io/spring-boot/3.5/reference/features/external-config.html) và [đăng ký auto-configuration](https://docs.spring.io/spring-boot/3.5/reference/features/developing-auto-configuration.html).
- Với Spring Security, tham khảo [chuỗi filter](https://docs.spring.io/spring-security/reference/servlet/architecture.html), [xác thực](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html), [lưu mật khẩu](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html), [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html), [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) và [method security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html). Xem thêm [OpenID Connect](https://openid.net/specs/openid-connect-core-1_0.html) và [thu hồi token OAuth](https://www.rfc-editor.org/rfc/rfc7009).
- Đối chiếu [EntityManager](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/entitymanager) ở C15. Sơ đồ rút gọn trong nguồn thiếu bước lấy lại entity managed trước khi remove. PostgreSQL mô tả [mức cô lập](https://www.postgresql.org/docs/17/transaction-iso.html) và [các mốc thời gian trong câu lệnh](https://www.postgresql.org/docs/17/functions-datetime.html).
