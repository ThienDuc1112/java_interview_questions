# Microservices & Distributed Systems

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c23"></a>

## Interview Chain 23 · Tách kho và thanh toán khỏi dịch vụ đơn

**Mục tiêu** — Thiết kế ranh giới, theo dấu timeout và khôi phục sau giao nhận lặp.

**Kiến thức cần đánh giá** — Ràng buộc module · Giao tiếp đồng bộ · Discovery và gateway · Số lần gọi nhân lên · Tốc độ vào · Trace và span · Transaction cục bộ · Khoảng trống dual write · Khóa consumer và sự kiện.

**Độ khó** — Junior → Middle → Senior

---

<a id="c23q1"></a>

### Q1. Ràng buộc module

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối ràng buộc module với chi phí tách tiến trình.

**Interviewer hỏi**

Một nhóm sáu người phát triển hệ thống bán hàng, em có tách microservice ngay không?

**Expected Answer**

Em hỏi phần nào cần triển khai độc lập, phần nào có tải khác hẳn và ai sẽ chịu trách nhiệm vận hành. Nếu đơn hàng và kho thường đổi cùng nhau thì em bắt đầu bằng monolith chia module, giữ giao diện rõ để sau này tách được.

**Giải thích chi tiết**

Khi kho thành service riêng, một lời gọi Java trở thành giao tiếp có thể timeout dù bên kho đã giữ hàng. Hợp đồng cần thêm mã thao tác, cách tra trạng thái và xử lý lặp.

**Ví dụ thực hành**

```java
interface Inventory {
    Reservation reserve(OrderId order, List<Item> items);
    void release(ReservationId id);
}
```

**Kiểm chứng** — Mô phỏng kho không phản hồi sau khi giữ hàng và xem luồng đặt đơn có phục hồi được hay không.

**Key Points**

- Ràng buộc module
- Chi phí tách tiến trình

**Common Mistakes**

- Chọn microservices theo số lượng bảng mà bỏ qua phụ thuộc.

**Góc nhìn khi triển khai** — Đây là chi phí thật của việc tách.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chi phí tách tiến trình, chuyển sang [Q2](#c23q2) để xét giao tiếp đồng bộ.

---

<a id="c23q2"></a>

### Q2. Giao tiếp đồng bộ

**Level** — Junior

**Liên kết với Q1** — Khi đã tách kho, lời gọi Java cần một hợp đồng từ xa.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối giao tiếp đồng bộ với hợp đồng sự kiện.

**Interviewer hỏi**

Khi nào chọn REST, gRPC hay hàng đợi cho giao tiếp giữa các service?

**Expected Answer**

Em xem bên gọi có cần kết quả ngay không. Trang xem đơn cần phản hồi trực tiếp, REST dễ tích hợp qua HTTP. Giao tiếp nội bộ có kiểu chặt và lưu lượng lớn có thể dùng gRPC.

**Giải thích chi tiết**

Gửi email sau khi tạo đơn thường tách qua message được. Check chỉ là ảnh chụp tồn kho, không cam kết giữ được hàng. Kafka phù hợp khi cần lưu và đọc lại dòng sự kiện theo partition. Kafka lưu thứ tự trong từng partition, nên thường chọn khóa theo aggregate nếu yêu cầu thứ tự cho một đơn. Với RabbitMQ, nhiều consumer hoặc redelivery có thể làm thứ tự hoàn tất khác thứ tự đưa vào hàng.

**Ví dụ thực hành**

```protobuf
syntax = "proto3";
service Stock {
  rpc Check (StockRequest) returns (StockReply);
}
message StockRequest { int64 sku = 1; }
message StockReply { int32 available = 1; }
```

**Kiểm chứng** — Cho hai checkout cùng kiểm tra một sản phẩm còn một chiếc. Bước giữ hàng phải chỉ chấp nhận một bên.

**Key Points**

- Giao tiếp đồng bộ
- Hợp đồng sự kiện

**Common Mistakes**

- Coi RPC như gọi nội bộ và bỏ qua deadline.

**Góc nhìn khi triển khai** — RabbitMQ thuận tiện khi cần định tuyến công việc tới hàng đợi và xác nhận xử lý.

**Follow-up Trigger** — Khi ứng viên đã giải thích được hợp đồng sự kiện, chuyển sang [Q3](#c23q3) để xét discovery và gateway.

---

<a id="c23q3"></a>

### Q3. Discovery và gateway

**Level** — Middle

**Liên kết với Q2** — Hợp đồng chỉ dùng được khi client tìm tới instance còn sẵn sàng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối discovery và gateway với cân bằng tải.

**Interviewer hỏi**

Gateway, service discovery và load balancing giải quyết ba việc gì?

**Expected Answer**

Gateway nhận yêu cầu ngoài, định tuyến và áp dụng chính sách chung. Discovery cho biết các instance hiện có, còn load balancer chọn nơi nhận một request.

**Giải thích chi tiết**

Ba vai trò có thể nằm ở các thành phần khác nhau. Đây là một phần tử route khi đã có tích hợp discovery và load balancer. orders là tên logic.

**Ví dụ thực hành**

```yaml
# Minh họa tuyến Spring Cloud Gateway dùng service discovery
id: order-api
uri: lb://orders
predicates:
  - Path=/orders/**
```

**Kiểm chứng** — Đưa một instance ra khỏi danh sách sẵn sàng rồi kiểm tra request mới và request đang chạy.

**Key Points**

- Discovery và gateway
- Cân bằng tải

**Common Mistakes**

- Cho rằng gateway tự giải quyết lỗi của mọi downstream.

**Góc nhìn khi triển khai** — Nếu tất cả instance đều không sẵn sàng, gateway vẫn cần giới hạn thời gian chờ và trả lỗi phù hợp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cân bằng tải, chuyển sang [Q4](#c23q4) để xét số lần gọi nhân lên.

---

<a id="c23q4"></a>

### Q4. Số lần gọi nhân lên

**Level** — Middle

**Liên kết với Q3** — Thêm gateway cũng có thể thêm một tầng thử lại.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối số lần gọi nhân lên với ngân sách retry.

**Interviewer hỏi**

Ba tầng cùng retry ba lần thì downstream nhận bao nhiêu request?

**Expected Answer**

Em làm rõ ba lần là tổng số lần gọi hay ba lần thử lại sau lần đầu. Nếu mỗi tầng gọi tối đa ba lần tính cả lần đầu, khi lỗi kéo dài có thể thành 3 × 3 × 3 bằng 27 lần.

**Giải thích chi tiết**

Nếu thêm ba lần sau lần đầu thì thành 64. Ví dụ đồng bộ chỉ thử lại lỗi tạm thời ở một tầng. Em còn đặt timeout cho từng lần và kiểm tra ngân sách thời gian tổng.

**Ví dụ thực hành**

```java
for (int attempt = 1; ; attempt++) {
    try { return client.lookup(id); }
    catch (TransientFailure e) {
        if (attempt == 3) throw e;
        long cap = 100L << (attempt - 1);
        Thread.sleep(ThreadLocalRandom.current().nextLong(cap + 1));
    }
}
```

**Kiểm chứng** — Giả lập hai lần lỗi rồi thành công và lỗi kéo dài. Đếm số lần gọi, đồng thời kiểm tra lỗi nghiệp vụ không kích hoạt retry.

**Key Points**

- Số lần gọi nhân lên
- Ngân sách retry

**Common Mistakes**

- Cấu hình retry độc lập ở từng tầng.

**Góc nhìn khi triển khai** — Với yêu cầu ghi phải có cơ chế nhận diện yêu cầu trùng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được ngân sách retry, chuyển sang [Q5](#c23q5) để xét tốc độ vào.

---

<a id="c23q5"></a>

### Q5. Tốc độ vào

**Level** — Middle

**Liên kết với Q4** — Giới hạn lần thử chưa ngăn tất cả client cùng gọi nơi đang lỗi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tốc độ vào với trạng thái circuit breaker.

**Interviewer hỏi**

Circuit breaker khác rate limiter thế nào khi đối tác đang chậm?

**Expected Answer**

Rate limiter giới hạn lượng yêu cầu trong một khoảng thời gian. Circuit breaker nhìn vào kết quả gần đây để tạm ngừng gọi đối tác đang lỗi, rồi cho một số lượt thăm dò ở trạng thái half-open.

**Giải thích chi tiết**

Timeout giới hạn riêng từng lần gọi. Không nên trả giá 0 để che lỗi vì hệ thống có thể bán sai. Với trang tham khảo, có thể dùng giá cũ kèm thời điểm cập nhật nếu nghiệp vụ cho phép.

**Ví dụ thực hành**

```java
// Mã giả cho dịch vụ báo giá
if (!limiter.tryAcquire()) return tooManyRequests();
if (!breaker.allowCall()) return unavailable();
try {
    Quote q = partner.quoteWithTimeout(item);
    breaker.success();
    return ok(q);
} catch (PartnerFailure ex) {
    breaker.failure();
    return unavailable();
}
```

**Kiểm chứng** — Làm đối tác chậm, kiểm tra số lần gọi giảm khi circuit mở rồi quan sát lượt thăm dò sau phục hồi.

**Key Points**

- Tốc độ vào
- Trạng thái circuit breaker

**Common Mistakes**

- Coi circuit breaker là timeout của từng request.

**Góc nhìn khi triển khai** — Thanh toán phải xác minh lại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được trạng thái circuit breaker, chuyển sang [Q6](#c23q6) để xét trace và span.

---

<a id="c23q6"></a>

### Q6. Trace và span

**Level** — Middle

**Liên kết với Q5** — Một số lời gọi bị cắt ở phía client nhưng việc phía kho có thể vẫn chạy.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối trace và span với mã nghiệp vụ qua lần thử.

**Interviewer hỏi**

Checkout báo timeout nhưng kho lại ghi nhận thành công. Em nối hai sự kiện đó bằng cách nào?

**Expected Answer**

Em truyền trace context qua HTTP bằng instrumentation tương thích, tạo span cho lần gọi logic và từng attempt. Trace ID nối các dịch vụ trong cùng luồng, còn mã giữ kho ổn định nối ý định nghiệp vụ qua các lần retry hoặc những trace tách rời.

**Giải thích chi tiết**

Thời gian giả định cùng mốc để minh họa. Khi máy lệch đồng hồ, em xem quan hệ parent hoặc link, thời lượng đo tại chỗ và log transaction.

**Ví dụ thực hành**

```text
trace T1   checkout      0–500 ms   TIMEOUT
trace T1     kho        15–620 ms   COMMIT
trace T2   retry       550–700 ms   cùng reservationId
```

**Kiểm chứng** — Giữ phản hồi sau khi commit rồi đối chiếu trace, số bản ghi kho và metric timeout với cùng mã nghiệp vụ.

**Key Points**

- Trace và span
- Mã nghiệp vụ qua lần thử

**Common Mistakes**

- Dựa vào một trace bị thiếu để kết luận chưa có dữ liệu.

**Góc nhìn khi triển khai** — Trace có thể bị sampling, nên không dùng sự vắng mặt của span làm bằng chứng chưa commit.

**Follow-up Trigger** — Khi ứng viên đã giải thích được mã nghiệp vụ qua lần thử, chuyển sang [Q7](#c23q7) để xét transaction cục bộ.

---

<a id="c23q7"></a>

### Q7. Transaction cục bộ

**Level** — Middle

**Liên kết với Q6** — Đã tìm thấy thao tác thành công muộn, cần xử lý đơn đang lệch trạng thái.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối transaction cục bộ với đối soát và hành động bù.

**Interviewer hỏi**

Saga xử lý thế nào khi giữ hàng thành công nhưng thanh toán chưa rõ kết quả?

**Expected Answer**

Mỗi service commit dữ liệu của mình. Saga lưu tiến độ và dùng hành động bù khi có thất bại xác định. Timeout chỉ nói rằng bên gọi chưa có kết quả.

**Giải thích chi tiết**

Em đưa đơn vào trạng thái chờ đối soát để tránh vừa trả hàng vừa thu tiền. Đây là eventual consistency. Trong lúc chờ, giao diện cho thấy đang xác minh. Bộ điều phối phải lưu trạng thái bền và quy định cách xử lý khi giữ chỗ sắp hết hạn. Giao dịch phân tán trải qua nhiều tài nguyên hoặc dịch vụ độc lập. Giao thức commit phối hợp cần tài nguyên hỗ trợ và mất công vận hành. Saga chọn các commit cục bộ và bù bằng thao tác nghiệp vụ mới, không khôi phục lịch sử như rollback database.

**Ví dụ thực hành**

```java
switch (payment.status()) {
    case PAID -> confirm(orderId);
    case DECLINED -> releaseReservation(orderId);
    case UNKNOWN -> scheduleReconciliation(orderId, payment.id());
}
```

**Kiểm chứng** — Phát callback thành công muộn và lặp hai lần. Chỉ được xác nhận đơn một lần và không hoàn tồn sai.

**Key Points**

- Transaction cục bộ
- Đối soát và hành động bù

**Common Mistakes**

- Hoàn tồn ngay khi timeout mà chưa xác minh thanh toán.

**Góc nhìn khi triển khai** — Hành động bù cũng có thể lỗi và cần thử lại an toàn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đối soát và hành động bù, chuyển sang [Q8](#c23q8) để xét khoảng trống dual write.

---

<a id="c23q8"></a>

### Q8. Khoảng trống dual write

**Level** — Middle

**Liên kết với Q7** — Mỗi bước saga phải vừa ghi dữ liệu vừa thông báo tiến độ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khoảng trống dual write với ghi sự kiện cùng transaction.

**Interviewer hỏi**

Outbox giải quyết khoảng trống nào giữa database và broker?

**Expected Answer**

Nếu commit đơn rồi mới gửi message, ứng dụng có thể dừng giữa hai bước. Nếu gửi trước thì consumer có thể nhận sự kiện của đơn bị rollback.

**Giải thích chi tiết**

Em ghi đơn và bản ghi outbox trong cùng giao dịch cục bộ. Một tiến trình chuyển tiếp đọc outbox và gửi lên broker. Nếu đã gửi nhưng chưa kịp đánh dấu thì sự kiện có thể được gửi lại.

**Ví dụ thực hành**

```sql
BEGIN;
INSERT INTO orders(id, status) VALUES (:id, 'NEW');
INSERT INTO outbox(event_id, aggregate_id, event_type, payload)
VALUES (:event_id, :id, 'OrderCreated', :payload);
COMMIT;
```

**Kiểm chứng** — Dừng tiến trình ở hai mốc sau commit và sau publish. Khi chạy lại, kiểm tra không mất sự kiện và consumer chịu được bản lặp.

**Key Points**

- Khoảng trống dual write
- Ghi sự kiện cùng transaction

**Common Mistakes**

- Cho rằng relay luôn phát đúng một lần.

**Góc nhìn khi triển khai** — Event ID phải ổn định qua các lần đó.

**Follow-up Trigger** — Khi ứng viên đã giải thích được ghi sự kiện cùng transaction, chuyển sang [Q9](#c23q9) để xét khóa consumer và sự kiện.

---

<a id="c23q9"></a>

### Q9. Khóa consumer và sự kiện

**Level** — Senior

**Liên kết với Q8** — Relay có thể phát lại sau sự cố nên bên nhận phải tự bảo vệ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khóa consumer và sự kiện với tính nguyên tử của ghi dấu.

**Interviewer hỏi**

Consumer đã ghi database nhưng chưa ACK thì làm sao tránh cộng điểm hai lần?

**Expected Answer**

Em lưu dấu xử lý theo cặp tên consumer và event ID với ràng buộc duy nhất. Việc ghi dấu và cộng điểm phải cùng giao dịch.

**Giải thích chi tiết**

Bản giao lại gặp khóa cũ thì bỏ qua tác động nghiệp vụ. PostgreSQL trả (1, 1) khi cộng lần đầu, (0, 0) khi gặp bản lặp. Nếu nhận (1, 0) thì khách không tồn tại, ứng dụng phải rollback thay vì commit. ACK hoặc commit offset chỉ sau khi database commit.

**Ví dụ thực hành**

```sql
BEGIN;
WITH accepted AS (
    INSERT INTO processed(consumer_name, event_id)
    VALUES ('rewards', :event_id)
    ON CONFLICT (consumer_name, event_id) DO NOTHING
    RETURNING event_id
), credited AS (
    UPDATE customers SET points = points + :delta
    WHERE id = :id AND EXISTS (SELECT 1 FROM accepted)
    RETURNING id
)
SELECT (SELECT count(*) FROM accepted) AS received,
       (SELECT count(*) FROM credited) AS updated;
-- Chỉ COMMIT nếu received = updated, nếu lệch thì ROLLBACK.
-- Chọn COMMIT hoặc ROLLBACK ở tầng gọi sau khi đọc kết quả.
```

**Kiểm chứng** — Phát cùng event ở hai worker, gây lỗi ngay trước ACK rồi phát lại. Điểm chỉ tăng đúng một lần.

**Key Points**

- Khóa consumer và sự kiện
- Tính nguyên tử của ghi dấu

**Common Mistakes**

- ACK trước khi commit dữ liệu.

**Góc nhìn khi triển khai** — Với tác động bên ngoài như email, cần thêm khóa idempotency ở nơi gửi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tính nguyên tử của ghi dấu, đưa dữ kiện ở [Q10](#c23q10) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c23q10"></a>

### Q10. Ca thực tế · Tách kho và thanh toán khỏi dịch vụ đơn

**Level** — Senior

**Liên kết với Q9** — Đưa tính nguyên tử của ghi dấu vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Một đơn có hai lần gọi thanh toán nhưng chỉ được thu tiền một lần.

**Vấn đề và bằng chứng** — Gateway trả 504 sau 800 ms, kho commit giây thứ nhất. Relay khởi động lại và cùng event ID xuất hiện hai lần.

**Ràng buộc** — Broker giao ít nhất một lần, không có giao dịch chung với đối tác và trace chỉ được lấy mẫu.

**Interviewer hỏi**

Em khôi phục trạng thái đơn và xác định có thu hai lần thật hay không như thế nào?

**Expected Answer**

Em tách mã ý định, mã thao tác thanh toán và event ID. So log bền của đơn với sổ giao dịch đối tác theo mã thao tác. Hai lần giao message chưa chứng minh hai khoản thu. Nếu chưa rõ, giữ trạng thái chờ và chặn retry bằng mã mới.

**Giải thích chi tiết · Phương án và đánh đổi**

Dùng outbox cho chuyển trạng thái và inbox cho tác động nội bộ. Với khoản thu thật, cần khóa ở nhà cung cấp hoặc đối soát. Khi xác nhận hai khoản thu mới bù khoản dư theo mã riêng và theo dõi đến kết quả cuối.

**Key Points**

- Tách nhận diện yêu cầu, lần thu tiền và sự kiện.
- Đối soát bằng bằng chứng bền khi thiếu trace.

**Common Mistakes**

- Giả định sai — giao message hai lần chắc chắn tương ứng với hai khoản thu.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Dừng relay ngay sau gửi, giao lại cùng ID và đảo thứ tự callback. Đối chiếu tiền thu ròng, tồn giữ, số bút toán và tuổi đơn chờ.

## Conditional Follow-ups · C23

Đặt điểm rẽ tại [Q2](#c23q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Hai người gọi Check và đều thấy còn một chiếc. Giao tiếp gRPC có bảo đảm chỉ một bên được mua không?”

  **Đáp án phản biện** — Lời gọi chỉ đọc không cấp quyền giữ hàng. Cần một thao tác reserve nguyên tử với ID yêu cầu để nhận diện gửi lại. Sau đó quay lại [Q2](#c23q2).

- **Trả lời thiếu** — “Nếu chuyển sang sự kiện, nhận thành công từ broker cho biết đã giữ hàng chưa?”

  **Ý cần bổ sung** — Broker xác nhận mức tiếp nhận theo cấu hình, không chứng minh consumer đã commit. Cần phản hồi nghiệp vụ hoặc truy vấn trạng thái.

- **Trả lời đúng** — “Gateway, service discovery và load balancing giải quyết ba việc gì?” Đối chiếu lời giải và ví dụ tại [Q3](#c23q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q10](#c23q10). Hỏi “Em khôi phục trạng thái đơn và xác định có thu hai lần thật hay không như thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C23

### Junior

- Giải thích được ràng buộc module và chi phí tách tiến trình.
- Dự đoán hành vi của ví dụ tại [Q2](#c23q2) theo giao tiếp đồng bộ.

### Middle

- Lập luận được về discovery và gateway và ngân sách retry khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Giả lập hai lần lỗi rồi thành công và lỗi kéo dài. Đếm số lần gọi, đồng thời kiểm tra lỗi nghiệp vụ không kích hoạt retry.

### Senior

- Thiết kế ranh giới, theo dấu timeout và khôi phục sau giao nhận lặp.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Dừng relay ngay sau gửi, giao lại cùng ID và đảo thứ tự callback. Đối chiếu tiền thu ròng, tồn giữ, số bút toán và tuổi đơn chờ.

### Red Flags

- Cho rằng gateway tự giải quyết lỗi của mọi downstream.
- Vẫn cho rằng giao message hai lần chắc chắn tương ứng với hai khoản thu sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
