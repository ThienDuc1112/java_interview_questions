# System Design & Backend Architecture

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c26"></a>

## Interview Chain 26 · Mở rộng API và thông báo sau mua hàng

**Mục tiêu** — Ước lượng tải và duy trì cam kết khi thành phần phụ gặp lỗi.

**Kiến thức cần đánh giá** — Phụ thuộc vào abstraction · Miền chịu lỗi · Lưu lượng và độ trễ · Khóa theo cửa sổ · Tách pool và deadline · Ý định checkout · Khóa theo lần giao.

**Độ khó** — Junior → Middle → Senior

---

<a id="c26q1"></a>

### Q1. Phụ thuộc vào abstraction

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phụ thuộc vào abstraction với Strategy theo kênh.

**Interviewer hỏi**

Thiết kế hệ thống thông báo qua email, SMS và push thế nào để thêm kênh mới dễ dàng?

**Expected Answer**

Em tách use case gửi thông báo khỏi SDK của từng nhà cung cấp. Trong kiến trúc phân lớp, controller nhận yêu cầu, service điều phối, adapter gọi bên ngoài. Theo hướng Clean hoặc Hexagonal, nghiệp vụ định nghĩa cổng cần dùng và adapter triển khai cổng đó.

**Giải thích chi tiết**

Đây là cách áp dụng nguyên tắc đảo ngược phụ thuộc trong SOLID. Mỗi sender là một Strategy. Khi thêm push, em đăng ký adapter mới ở bước cấu hình. Với gửi bất đồng bộ, em lưu yêu cầu bền, kiểm tra lựa chọn nhận tin và gắn khóa theo sự kiện, người nhận và kênh. Ở đây Single Responsibility tách điều phối và gửi, Open/Closed giúp thêm kênh, Liskov đòi các adapter giữ hợp đồng Receipt và lỗi. Interface Segregation tránh ép kênh không có tính năng theo dõi phải triển khai API theo dõi. Dependency Inversion để nghiệp vụ sở hữu Sender.

**Ví dụ thực hành**

```java
interface Sender {
    Channel channel();
    Receipt send(Notification message);
}

class Dispatch {
    private final Map<Channel, Sender> senders;
    Dispatch(Map<Channel, Sender> senders) { this.senders = Map.copyOf(senders); }
    Receipt run(Notification n) {
        Sender sender = senders.get(n.channel());
        if (sender == null) throw new IllegalArgumentException("Kênh chưa hỗ trợ");
        return sender.send(n);
    }
}
```

**Kiểm chứng** — Dùng sender giả để kiểm tra chọn đúng kênh, sau đó gửi lại một sự kiện và kiểm tra chỉ có một lần gửi hợp lệ.

**Key Points**

- Phụ thuộc vào abstraction
- Strategy theo kênh

**Common Mistakes**

- Đặt kiểm tra nhà cung cấp rải rác ở từng controller.

**Góc nhìn khi triển khai** — Receipt của nhà cung cấp có thể chỉ là đã nhận yêu cầu.

**Follow-up Trigger** — Khi ứng viên đã giải thích được Strategy theo kênh, chuyển sang [Q2](#c26q2) để xét miền chịu lỗi.

---

<a id="c26q2"></a>

### Q2. Miền chịu lỗi

**Level** — Junior

**Liên kết với Q1** — Tách hợp đồng trong mã và tách đơn vị triển khai có chi phí khác nhau.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối miền chịu lỗi với triển khai độc lập.

**Interviewer hỏi**

Đã tách được adapter gửi tin, có nên tách cả dịch vụ notification khỏi monolith không?

**Expected Answer**

Interface giúp thay nhà cung cấp, còn tách tiến trình chỉ đáng giá khi có nhu cầu triển khai, cách ly lỗi hoặc mở rộng độc lập. Em xem tốc độ gửi, yêu cầu retry, quy mô nhóm và chi phí vận hành hàng đợi trước khi chọn.

**Giải thích chi tiết**

Luồng đầu dễ theo dõi nhưng gọi đồng bộ có thể kéo dài checkout. Có thể dùng worker và outbox trong cùng dự án trước.

**Ví dụ thực hành**

```text
Trong một tiến trình   Order → NotificationPort → Sender
Tách tiến trình        Order + Outbox → Broker → Notification → Sender
```

**Kiểm chứng** — Giả lập nhà cung cấp chậm 30 giây và so độ trễ tạo đơn, tốc độ tiêu backlog và số tin lặp giữa hai mô hình.

**Key Points**

- Miền chịu lỗi
- Triển khai độc lập

**Common Mistakes**

- Cứ có một interface là phải tách service.

**Góc nhìn khi triển khai** — Luồng sau cô lập tốt hơn nhưng phải giám sát backlog, quản lý schema và chống gửi trùng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được triển khai độc lập, chuyển sang [Q3](#c26q3) để xét lưu lượng và độ trễ.

---

<a id="c26q3"></a>

### Q3. Lưu lượng và độ trễ

**Level** — Middle

**Liên kết với Q2** — Cần số liệu để quyết định tách thành phần nào và cần bao nhiêu máy.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối lưu lượng và độ trễ với dư địa công suất.

**Interviewer hỏi**

Có một triệu người dùng thì cần bao nhiêu instance Spring Boot?

**Expected Answer**

Em cần biết tải giờ cao điểm, thời gian phục vụ và mục tiêu độ trễ. Giả sử 100.000 người hoạt động trong một phút, mỗi người gửi ba request thì trung bình trong phút đó là 5.000 request mỗi giây.

**Giải thích chi tiết**

Nếu mỗi request mất trung bình 120 ms thì theo Little, số request đang xử lý trung bình khoảng 600 khi tải ổn định. Giả sử đã đo một instance đạt 800 RPS ở ngưỡng p95 yêu cầu và chọn dùng 70% mức đó, em ước lượng 9 instance. Con số này chưa bao gồm mất một vùng hay nút thắt database. Với API triệu tài khoản, em phân trang và giới hạn kích thước phản hồi, giữ pod stateless bằng cách đặt trạng thái phiên cần chia sẻ ở kho thích hợp và dùng readiness để loại máy lỗi. Tách tải đọc ghi và đo database trước khi suy từ năng lực một pod ra cả cụm.

**Ví dụ thực hành**

```python
from math import ceil
rps = 100_000 * 3 / 60
in_flight = rps * 0.120
replicas = ceil(rps / (800 * 0.70))
print(rps, in_flight, replicas)  # 5000.0 600.0 9
```

**Kiểm chứng** — Chạy tải với nhiều tỉ lệ đọc ghi, rút một instance và đo lại p95, tỷ lệ lỗi cùng số kết nối database.

**Key Points**

- Lưu lượng và độ trễ
- Dư địa công suất

**Common Mistakes**

- Lấy tổng số tài khoản làm số request đồng thời.

**Góc nhìn khi triển khai** — Tăng tài nguyên từng máy là scale dọc, thêm máy là scale ngang và cần tách trạng thái phiên ra khỏi máy.

**Follow-up Trigger** — Khi ứng viên đã giải thích được dư địa công suất, chuyển sang [Q4](#c26q4) để xét khóa theo cửa sổ.

---

<a id="c26q4"></a>

### Q4. Khóa theo cửa sổ

**Level** — Middle

**Liên kết với Q3** — Scale ngang thay đổi cách áp hạn mức toàn cục.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khóa theo cửa sổ với burst ở biên thời gian.

**Interviewer hỏi**

Làm sao giới hạn 100 yêu cầu mỗi phút trên nhiều instance?

**Expected Answer**

Em xác định khóa theo khách hàng và loại API. Nếu mỗi instance có bộ đếm riêng thì thêm năm máy có thể làm hạn mức tăng năm lần.

**Giải thích chi tiết**

Với cửa sổ cố định, các instance dùng chung khóa Redis gồm tenant, endpoint và số phút, thao tác tăng và đặt hạn chạy trong cùng script. TTL 120 giây dùng để thu dọn, còn việc đổi khóa theo phút xác định cửa sổ. Cách này cho phép dồn gần 200 request quanh biên phút. Nếu cần làm mượt lưu lượng, em cân nhắc token bucket.

**Ví dụ thực hành**

```lua
-- KEYS[1] chứa phút hiện tại, ARGV[1] là hạn mức
local n = redis.call('INCR', KEYS[1])
if n == 1 then redis.call('EXPIRE', KEYS[1], 120) end
if n > tonumber(ARGV[1]) then return 0 end
return 1
```

**Kiểm chứng** — Bắn 150 request qua ba máy trong cùng phút, kiểm tra chỉ 100 lần được phép rồi thử lại ngay sát biên phút.

**Key Points**

- Khóa theo cửa sổ
- Burst ở biên thời gian

**Common Mistakes**

- Nhân hạn mức theo số pod mà không nhận ra.

**Góc nhìn khi triển khai** — Khi từ chối, trả 429 kèm thời điểm thử lại thích hợp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được burst ở biên thời gian, chuyển sang [Q5](#c26q5) để xét tách pool và deadline.

---

<a id="c26q5"></a>

### Q5. Tách pool và deadline

**Level** — Middle

**Liên kết với Q4** — Đầu vào hợp lệ vẫn có thể làm sập cả trang khi dịch vụ phụ chậm.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tách pool và deadline với fallback theo nghiệp vụ.

**Interviewer hỏi**

Dịch vụ gợi ý sản phẩm ngừng hoạt động thì trang chi tiết nên phản hồi thế nào?

**Expected Answer**

Em chia dữ liệu bắt buộc và tùy chọn. Trang vẫn có thể trả sản phẩm chính khi thiếu gợi ý.

**Giải thích chi tiết**

Em giới hạn thời gian chờ, số luồng và hàng đợi dành cho gợi ý để một phần phụ không chiếm hết tài nguyên chung. orTimeout hoàn tất future bằng lỗi nhưng lời gọi mạng bên dưới có thể vẫn chạy. Em đặt timeout ở client, thêm circuit breaker khi cần và chạy nhiều instance ở các miền lỗi độc lập.

**Ví dụ thực hành**

```java
CompletableFuture<List<Item>> suggestions;
try {
    suggestions = CompletableFuture.supplyAsync(
        () -> client.suggest(id), recommendationPool)
        .orTimeout(100, TimeUnit.MILLISECONDS)
        .exceptionally(error -> { metrics.markFallback(); return List.of(); });
} catch (RejectedExecutionException busy) {
    metrics.markFallback();
    suggestions = CompletableFuture.completedFuture(List.of());
}
```

**Kiểm chứng** — Giả lập đối tác chậm 5 giây và hàng đợi đầy. Đo p99 của trang, số lần fallback và thời gian worker thật sự được giải phóng.

**Key Points**

- Tách pool và deadline
- Fallback theo nghiệp vụ

**Common Mistakes**

- Trả dữ liệu tùy ý cho cả giá bắt buộc.

**Góc nhìn khi triển khai** — Nếu phần thiếu là giá thanh toán thì phải xử lý khác vì dùng giá đoán có thể tạo đơn sai.

**Follow-up Trigger** — Khi ứng viên đã giải thích được fallback theo nghiệp vụ, chuyển sang [Q6](#c26q6) để xét ý định checkout.

---

<a id="c26q6"></a>

### Q6. Ý định checkout

**Level** — Middle

**Liên kết với Q5** — Nếu phần bắt buộc bị timeout thì client có thể gửi lại thao tác mua.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối ý định checkout với xử lý cạnh tranh bằng unique.

**Interviewer hỏi**

Hai thiết bị gửi lại cùng yêu cầu đặt hàng thì định nghĩa trùng ra sao?

**Expected Answer**

Em thống nhất trước thế nào là một ý định mua. Hai đơn có cùng giỏ và số tiền vẫn có thể là hai lần mua thật.

**Giải thích chi tiết**

Nếu muốn hai thiết bị cùng xác nhận một checkout, server cấp checkoutId dùng chung và chỉ cho phép một đơn trên mỗi checkout của người dùng. Hai cột khóa cần NOT NULL. Nếu không nhận ID, em đọc lại đơn đã commit và so dấu nội dung chuẩn hóa. Cùng nội dung thì trả kết quả cũ, khác nội dung thì báo xung đột.

**Ví dụ thực hành**

```sql
CREATE UNIQUE INDEX one_order_per_checkout
ON orders (customer_id, checkout_id);

INSERT INTO orders(customer_id, checkout_id, request_hash)
VALUES (:customer, :checkout, :hash)
ON CONFLICT (customer_id, checkout_id) DO NOTHING
RETURNING id;
```

**Kiểm chứng** — Gửi hai yêu cầu cùng lúc, làm mất một phản hồi rồi gửi lại. Đối chiếu số đơn, số lần thanh toán và phản hồi khi thay số lượng.

**Key Points**

- Ý định checkout
- Xử lý cạnh tranh bằng unique

**Common Mistakes**

- Dùng nội dung giỏ làm khóa vĩnh viễn.

**Góc nhìn khi triển khai** — Cổng thanh toán cũng cần nhận mã thao tác ổn định để tránh thu tiền hai lần.

**Follow-up Trigger** — Khi ứng viên đã giải thích được xử lý cạnh tranh bằng unique, chuyển sang [Q7](#c26q7) để xét khóa theo lần giao.

---

<a id="c26q7"></a>

### Q7. Khóa theo lần giao

**Level** — Senior

**Liên kết với Q6** — Chặn tạo đơn trùng chưa chặn được tác động gửi tin trùng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khóa theo lần giao với đối soát lỗi chưa rõ.

**Interviewer hỏi**

Đơn đã tạo đúng một lần nhưng SMS bị gửi hai lần. Chính sách retry cần đổi ở đâu?

**Expected Answer**

Em lần theo khóa từ đơn tới từng kênh gửi. Khóa tạo đơn chỉ bảo vệ bảng đơn. Mỗi lần gửi cần ID ổn định gắn với sự kiện, người nhận và kênh.

**Giải thích chi tiết**

Với timeout chưa rõ kết quả, em tra trạng thái hoặc dùng khả năng chống trùng của nhà cung cấp. Lỗi địa chỉ không hợp lệ không nên thử lại tự động. Với lỗi tạm thời, đặt trần số lượt và tổng thời gian, backoff có jitter rồi chuyển hàng lỗi để xử lý.

**Ví dụ thực hành**

```text
Lần 1    429             tôn trọng Retry-After trong ngân sách
Lần 2    timeout         tra trạng thái bằng deliveryId
Lần 3    đã gửi          ghi nhận và dừng
```

**Kiểm chứng** — Làm mất ACK sau khi bên gửi chấp nhận. Đếm số lần gọi thật, số tin đến và tình trạng hàng lỗi.

**Key Points**

- Khóa theo lần giao
- Đối soát lỗi chưa rõ

**Common Mistakes**

- Cấp ID khác nhau cho từng lần thử cùng một thông báo.

**Góc nhìn khi triển khai** — Nếu đối tác không cho tra trạng thái hay chống trùng, phải chốt chấp nhận nguy cơ gửi trùng hay bỏ sót.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đối soát lỗi chưa rõ, đưa dữ kiện ở [Q8](#c26q8) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c26q8"></a>

### Q8. Ca thực tế · Mở rộng API và thông báo sau mua hàng

**Level** — Senior

**Liên kết với Q7** — Đưa đối soát lỗi chưa rõ vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Đợt sale dự kiến 5.000 RPS, mỗi pod chịu 800 RPS tại ngưỡng p95 và mục tiêu dùng 70% ngưỡng đó.

**Vấn đề và bằng chứng** — Một miền lỗi có thể mất 3 pod, dịch vụ SMS chỉ nhận 100 tin mỗi giây. Mỗi giây có 250 đơn cần SMS trong 10 phút.

**Ràng buộc** — Checkout phải tiếp tục nhận đơn, tối đa một thông báo cho mỗi sự kiện và phải thấy được độ trễ gửi.

**Interviewer hỏi**

Em tính dung lượng dự phòng và kiểm soát backlog thế nào?

**Expected Answer**

Cần 9 pod còn hoạt động theo phép tính làm tròn lên, nên cần tối thiểu 12 nếu đúng 3 pod có thể mất và các thành phần khác đủ sức. SMS thiếu 150 lượt mỗi giây, tích 90.000 tin sau 600 giây. Em đo thêm các lần retry và số kết nối tối đa của database.

**Giải thích chi tiết · Phương án và đánh đổi**

Tách nhận đơn khỏi gửi SMS bằng lưu bền, giới hạn worker theo quota. Nếu sau sale không phát sinh tin mới thì mất ít nhất 900 giây để xả. Muốn nhanh hơn cần tăng quota hoặc thay đổi yêu cầu. Cam kết chống trùng bên ngoài cần đối tác hỗ trợ.

**Key Points**

- Dự phòng theo số pod có thể mất đồng thời.
- Đo tuổi tin chờ và năng lực xả sau cao điểm.

**Common Mistakes**

- Giả định sai — tăng số pod checkout sẽ làm biến mất giới hạn của SMS.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Thử mất ba pod trong khi tăng tải, đo độ trễ checkout, tuổi tin lâu nhất, số đơn đã commit và số tin được xác nhận theo delivery ID.

## Conditional Follow-ups · C26

Đặt điểm rẽ tại [Q2](#c26q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Đổi một adapter Java thành HTTP call có còn cùng cam kết khi lời gọi ném lỗi không?”

  **Đáp án phản biện** — Có thêm khả năng bên kia đã thực hiện nhưng phản hồi bị mất. Hợp đồng cần ID thao tác và trạng thái chưa rõ để đối soát. Sau đó quay lại [Q2](#c26q2).

- **Trả lời thiếu** — “Nếu nhóm vẫn muốn cách ly gửi tin nhưng chưa tách service, còn phương án nào?”

  **Ý cần bổ sung** — Ghi outbox trong transaction và chạy worker riêng cùng dự án. Giảm độ phức tạp triển khai nhưng vẫn cần đo backlog và xử lý lặp.

- **Trả lời đúng** — “Có một triệu người dùng thì cần bao nhiêu instance Spring Boot?” Đối chiếu lời giải và ví dụ tại [Q3](#c26q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q8](#c26q8). Hỏi “Em tính dung lượng dự phòng và kiểm soát backlog thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C26

### Junior

- Giải thích được phụ thuộc vào abstraction và Strategy theo kênh.
- Dự đoán hành vi của ví dụ tại [Q2](#c26q2) theo miền chịu lỗi.

### Middle

- Lập luận được về lưu lượng và độ trễ và burst ở biên thời gian khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Bắn 150 request qua ba máy trong cùng phút, kiểm tra chỉ 100 lần được phép rồi thử lại ngay sát biên phút.

### Senior

- Ước lượng tải và duy trì cam kết khi thành phần phụ gặp lỗi.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Thử mất ba pod trong khi tăng tải, đo độ trễ checkout, tuổi tin lâu nhất, số đơn đã commit và số tin được xác nhận theo delivery ID.

### Red Flags

- Lấy tổng số tài khoản làm số request đồng thời.
- Vẫn cho rằng tăng số pod checkout sẽ làm biến mất giới hạn của SMS sau khi xem dữ kiện trái chiều.

<a id="c27"></a>

## Interview Chain 27 · Dịch vụ nhập tệp và tra cứu tiến độ

**Mục tiêu** — Theo dõi một tệp qua upload, xử lý lại, cập nhật trạng thái và phục hồi.

**Kiến thức cần đánh giá** — Upload từng phần · Nhận việc nguyên tử · Checkpoint và khóa dòng · Mô hình đọc riêng · Replay theo partition.

**Độ khó** — Junior → Middle → Senior

---

<a id="c27q1"></a>

### Q1. Upload từng phần

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối upload từng phần với xác nhận manifest.

**Interviewer hỏi**

Thiết kế upload tệp 5 GB sao cho đứt mạng vẫn tiếp tục được?

**Expected Answer**

Em cho backend xác thực người dùng, cấp upload ID và quyền ngắn hạn cho từng phần. Client truyền trực tiếp lên object storage rồi lưu danh sách phần đã hoàn tất.

**Giải thích chi tiết**

Server kiểm tra quyền sở hữu và xác nhận manifest trước khi hoàn tất tệp. Khi kết nối lại, em đối chiếu với danh sách phía storage vì client có thể mất phản hồi. Nếu đọc ETag từ trình duyệt khác nguồn thì cần expose header phù hợp. ETag không phải lúc nào cũng là checksum toàn tệp.

**Ví dụ thực hành**

```javascript
// Mã giả phía client, xử lý tuần tự để giới hạn bộ nhớ
for (const part of missingParts) {
  const url = await api.sign(uploadId, part.number);
  const body = file.slice(part.start, part.endExclusive);
  const res = await fetch(url, { method: "PUT", body });
  if (!res.ok) throw new Error("Lỗi tải phần " + part.number);
  await api.remember(uploadId, part.number, res.headers.get("ETag"));
}
```

**Kiểm chứng** — Ngắt mạng sau khi storage đã nhận một phần nhưng trước remember, tải tiếp và đối chiếu kích thước cùng checksum cuối.

**Key Points**

- Upload từng phần
- Xác nhận manifest

**Common Mistakes**

- Tin hoàn toàn vào danh sách phần do client báo.

**Góc nhìn khi triển khai** — Em kiểm tra tính toàn vẹn riêng và dọn upload bỏ dở.

**Follow-up Trigger** — Khi ứng viên đã giải thích được xác nhận manifest, chuyển sang [Q2](#c27q2) để xét nhận việc nguyên tử.

---

<a id="c27q2"></a>

### Q2. Nhận việc nguyên tử

**Level** — Middle

**Liên kết với Q1** — Sau khi ghép tệp, nhiều worker cùng thấy job sẵn sàng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối nhận việc nguyên tử với lease token.

**Interviewer hỏi**

Nhiều worker lấy job từ PostgreSQL thì tránh xử lý trùng thế nào?

**Expected Answer**

Em nhận việc trong giao dịch ngắn bằng khóa dòng và SKIP LOCKED. Worker ghi hạn thuê rồi commit trước khi bắt đầu công việc dài.

**Giải thích chi tiết**

Mỗi lượt nhận có token riêng để worker cũ không ghi đè kết quả nếu job được giao lại. Khi hoàn tất, UPDATE phải kèm WHERE id = :id AND lease_token = :token AND state = 'RUNNING'. Job dài cần gia hạn.

**Ví dụ thực hành**

```sql
WITH chosen AS (
  SELECT id FROM jobs
  WHERE (state = 'READY' AND run_at <= now())
     OR (state = 'RUNNING' AND lease_until < now())
  ORDER BY run_at, id LIMIT 1 FOR UPDATE SKIP LOCKED
)
UPDATE jobs j SET state = 'RUNNING', lease_token = :token,
    lease_until = now() + interval '2 minutes'
FROM chosen WHERE j.id = chosen.id RETURNING j.*;
```

**Kiểm chứng** — Dừng worker A sau khi nhận, cho B nhận sau hết hạn rồi để A quay lại. Lệnh kết thúc của A phải cập nhật 0 dòng.

**Key Points**

- Nhận việc nguyên tử
- Lease token

**Common Mistakes**

- Giữ transaction mở suốt thời gian nhập tệp.

**Góc nhìn khi triển khai** — Token bảo vệ bản ghi job, còn tác động bên ngoài như tạo hóa đơn vẫn cần khóa idempotency ổn định qua các lần nhận.

**Follow-up Trigger** — Khi ứng viên đã giải thích được lease token, chuyển sang [Q3](#c27q3) để xét checkpoint và khóa dòng.

---

<a id="c27q3"></a>

### Q3. Checkpoint và khóa dòng

**Level** — Middle

**Liên kết với Q2** — Có lease vẫn có thể chết ngay sau khi ghi một lô.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối checkpoint và khóa dòng với phát lại an toàn.

**Interviewer hỏi**

Worker nhập xong một phần tệp rồi chết trước khi cập nhật tiến độ. Lần chạy sau bắt đầu từ đâu?

**Expected Answer**

Em xác định phần nhỏ nhất có thể ghi và phát lại an toàn, chẳng hạn một lô 500 dòng. Mỗi dòng có khóa theo file ID và số dòng gốc.

**Giải thích chi tiết**

Dữ liệu, mốc tiến độ và bản ghi sự kiện được commit cùng giao dịch nếu dùng chung database. Ví dụ rút gọn cho một dòng xử lý tuần tự với ràng buộc duy nhất. Để phát sự kiện bền, thêm INSERT outbox cùng transaction.

**Ví dụ thực hành**

```sql
BEGIN;
INSERT INTO imports(file_id, line_no, value) VALUES (:f, :n, :v)
ON CONFLICT (file_id, line_no) DO NOTHING;
UPDATE jobs SET last_line = :n WHERE id = :job AND lease_token = :token;
-- Ứng dụng phải rollback nếu UPDATE không trúng đúng một dòng
-- Chỉ COMMIT sau khi đã kiểm tra số dòng cập nhật.
```

**Kiểm chứng** — Dừng tiến trình trước và sau commit của một lô. Phát lại rồi kiểm tra không thiếu dòng và tổng số liệu không tăng hai lần.

**Key Points**

- Checkpoint và khóa dòng
- Phát lại an toàn

**Common Mistakes**

- Dùng dòng lớn nhất đã ghi làm checkpoint mặc dù các lô hoàn tất không theo thứ tự.

**Góc nhìn khi triển khai** — Khi chạy song song không được dùng số dòng cao nhất làm mốc nếu còn lỗ hổng, cần theo dõi từng phần hoàn tất.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phát lại an toàn, chuyển sang [Q4](#c27q4) để xét mô hình đọc riêng.

---

<a id="c27q4"></a>

### Q4. Mô hình đọc riêng

**Level** — Middle

**Liên kết với Q3** — Các mốc tiến độ cần được tra cứu mà không làm chậm quá trình ghi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối mô hình đọc riêng với phiên bản snapshot.

**Interviewer hỏi**

Đọc lịch sử đơn quá chậm, khi nào em dùng CQRS?

**Expected Answer**

Đầu tiên em xem index, query và projection. Nếu phần đọc phải tổng hợp nhiều nguồn, có tải khác hẳn phần ghi và chấp nhận trễ, em cân nhắc tách mô hình đọc.

**Giải thích chi tiết**

Một consumer dựng bảng tóm tắt từ sự kiện chứa đủ snapshot của đơn. Nếu phiên bản 8 đến trước 7, điều kiện giữ lại bản 8. Cách bỏ sự kiện cũ chỉ an toàn ở đây vì payload chứa trạng thái đầy đủ. Với sự kiện cộng hoặc trừ tiền, bỏ bản 7 có thể mất dữ liệu.

**Ví dụ thực hành**

```sql
INSERT INTO order_view(id, status, version) VALUES (:id, :status, :v)
ON CONFLICT (id) DO UPDATE
SET status = EXCLUDED.status, version = EXCLUDED.version
WHERE order_view.version < EXCLUDED.version;
```

**Kiểm chứng** — Phát các phiên bản 8, 7, 8 rồi kiểm tra view vẫn ở 8. Đo độ trễ từ commit tới lúc tra cứu được.

**Key Points**

- Mô hình đọc riêng
- Phiên bản snapshot

**Common Mistakes**

- Bỏ qua sự kiện cũ dù payload chỉ mang phần chênh lệch.

**Góc nhìn khi triển khai** — Sau khi tạo đơn, có thể tạm đọc từ nguồn ghi để người dùng thấy thao tác vừa làm.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phiên bản snapshot, chuyển sang [Q5](#c27q5) để xét replay theo partition.

---

<a id="c27q5"></a>

### Q5. Replay theo partition

**Level** — Senior

**Liên kết với Q4** — Mô hình đọc là dữ liệu dẫn xuất, nên cần chứng minh có thể dựng lại.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối replay theo partition với cô lập side effect.

**Interviewer hỏi**

Nếu bảng tiến độ bị mất, em phục hồi từ sự kiện thế nào mà không gửi lại email hoàn tất?

**Expected Answer**

Em tách consumer dựng mô hình đọc khỏi consumer tạo tác động bên ngoài. Replay vào bảng bóng, dùng phiên bản từng job để kiểm tra thứ tự.

**Giải thích chi tiết**

Nếu sự kiện không giữ đủ lâu, cần snapshot nhất quán có mốc để đọc tiếp phần sau. Offset chỉ so được trong cùng partition, nên thực tế giữ mốc cho từng partition. Trong khi rebuild vẫn nhận sự kiện mới.

**Ví dụ thực hành**

```text
snapshot tại offset 800 → phát lại 801..950 → đối chiếu
tiếp tục nhận 951..N → bắt kịp → chuyển truy vấn sang bảng mới
```

**Kiểm chứng** — So tổng job theo trạng thái, version từng job và số thông báo đã gửi trước sau replay. Thử thêm sự kiện đến muộn.

**Key Points**

- Replay theo partition
- Cô lập side effect

**Common Mistakes**

- Phát lại toàn bộ consumer kể cả consumer gửi email.

**Góc nhìn khi triển khai** — Em kiểm tra model mới bắt kịp trước khi đổi tuyến đọc và giữ bảng cũ cho phương án quay lui.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cô lập side effect, đưa dữ kiện ở [Q6](#c27q6) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c27q6"></a>

### Q6. Ca thực tế · Dịch vụ nhập tệp và tra cứu tiến độ

**Level** — Senior

**Liên kết với Q5** — Đưa cô lập side effect vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Một tệp có 100 lô, mỗi lô 500 dòng. Bảng tiến độ có thể xây lại từ sự kiện.

**Vấn đề và bằng chứng** — Worker A mất lease sau lô 48, B nhận lại từ lô 47, giao diện đứng ở 96% dù có email hoàn tất.

**Ràng buộc** — Không được ghi trùng, không được phát lại email, dữ liệu sự kiện chỉ lưu bảy ngày.

**Interviewer hỏi**

Em chứng minh đã đủ dòng trước khi sửa phần trăm hiển thị thế nào?

**Expected Answer**

Em kiểm tra manifest theo file và ID lô, đối chiếu số dòng phân biệt, lỗi từng lô, sequence và offset của consumer. Đủ 50.000 bản ghi thô vẫn có thể gồm dòng thiếu và dòng trùng. Email chỉ là một tín hiệu.

**Giải thích chi tiết · Phương án và đánh đổi**

Nếu dữ liệu gốc đủ, dựng view mới từ snapshot và sự kiện còn lại. Nếu thiếu, chạy lại đúng lô bị thiếu bằng khóa ổn định rồi cập nhật trạng thái. Replay tách kênh gửi để tránh tác động cũ.

**Key Points**

- Đối soát theo tập khóa và checksum, không chỉ tổng dòng.
- Cô lập việc dựng lại view khỏi thao tác gửi tin.

**Common Mistakes**

- Giả định sai — có email hoàn tất là cơ sở để gán tiến độ thành 100%.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — So đủ bộ khóa từng lô, checksum cuối, số email và version giao diện sau khi replay ngược thứ tự và giành lease lại.

## Conditional Follow-ups · C27

Đặt điểm rẽ tại [Q2](#c27q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “A hết lease, B nhận lại job. A quay về ghi DONE theo mỗi ID thì điều gì ngăn nó ghi đè B?”

  **Đáp án phản biện** — Nếu thiếu điều kiện token thì không có gì ngăn ghi muộn. UPDATE phải kiểm tra token sở hữu hiện tại và xác nhận số dòng thay đổi. Sau đó quay lại [Q2](#c27q2).

- **Trả lời thiếu** — “Token chặn cập nhật job có chặn luôn email A đã gửi không?”

  **Ý cần bổ sung** — Không. Cần khóa riêng cho tác động bên ngoài hoặc outbox và bên nhận chống trùng.

- **Trả lời đúng** — “Worker nhập xong một phần tệp rồi chết trước khi cập nhật tiến độ. Lần chạy sau bắt đầu từ đâu?” Đối chiếu lời giải và ví dụ tại [Q3](#c27q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q6](#c27q6). Hỏi “Em chứng minh đã đủ dòng trước khi sửa phần trăm hiển thị thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C27

### Junior

- Giải thích được upload từng phần và xác nhận manifest.
- Dự đoán hành vi của ví dụ tại [Q2](#c27q2) theo nhận việc nguyên tử.

### Middle

- Lập luận được về checkpoint và khóa dòng và phiên bản snapshot khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Phát các phiên bản 8, 7, 8 rồi kiểm tra view vẫn ở 8. Đo độ trễ từ commit tới lúc tra cứu được.

### Senior

- Theo dõi một tệp qua upload, xử lý lại, cập nhật trạng thái và phục hồi.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. So đủ bộ khóa từng lô, checksum cuối, số email và version giao diện sau khi replay ngược thứ tự và giành lease lại.

### Red Flags

- Dùng dòng lớn nhất đã ghi làm checkpoint mặc dù các lô hoàn tất không theo thứ tự.
- Vẫn cho rằng có email hoàn tất là cơ sở để gán tiến độ thành 100% sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
