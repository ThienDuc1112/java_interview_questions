# Logging, Monitoring & Production Troubleshooting

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c25"></a>

## Interview Chain 25 · Điều tra checkout chậm qua nhiều dịch vụ

**Mục tiêu** — Dùng tín hiệu quan sát để thu hẹp giả thuyết và kiểm chứng kết luận.

**Kiến thức cần đánh giá** — Mức log và cấu trúc · MDC theo luồng · Trace context · Histogram và p95 · Thread dump và chủ khóa · Lấy mẫu CPU · Heap sau GC.

**Độ khó** — Junior → Middle → Senior

---

<a id="c25q1"></a>

### Q1. Mức log và cấu trúc

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối mức log và cấu trúc với giới hạn dữ liệu được ghi.

**Interviewer hỏi**

Khách báo thanh toán lỗi nhưng không nhớ giờ chính xác. Em cần log gì để lần ra?

**Expected Answer**

Em bắt đầu bằng mã đơn hoặc mã tra cứu khách được phép cung cấp. SLF4J là API ghi log, Logback có thể làm backend định dạng và chuyển log.

**Giải thích chi tiết**

Em dùng INFO cho mốc nghiệp vụ đáng lưu, WARN cho bất thường còn xử lý được, ERROR cho thất bại cần can thiệp và DEBUG cho chi tiết điều tra. Với SLF4J 2, cần encoder hỗ trợ cặp khóa và giá trị để tìm theo trường. Em tránh ghi nguyên body, token hoặc chi tiết thẻ.

**Ví dụ thực hành**

```java
log.atWarn()
   .addKeyValue("orderId", orderId)
   .addKeyValue("provider", providerName)
   .addKeyValue("attempt", attempt)
   .log("Chưa nhận được kết quả thanh toán");
```

**Kiểm chứng** — Tìm theo một orderId ở log đã thu thập, kiểm tra đủ số lượt thử và không có thông tin xác thực.

**Key Points**

- Mức log và cấu trúc
- Giới hạn dữ liệu được ghi

**Common Mistakes**

- Ghi toàn bộ payload để tiện tra cứu.

**Góc nhìn khi triển khai** — Timeout chỉ cho thấy kết quả chưa rõ, vì vậy log không khẳng định đã thất bại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giới hạn dữ liệu được ghi, chuyển sang [Q2](#c25q2) để xét MDC theo luồng.

---

<a id="c25q2"></a>

### Q2. MDC theo luồng

**Level** — Junior

**Liên kết với Q1** — Log có cấu trúc chỉ đáng tin khi mã gắn đúng request.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối MDC theo luồng với dọn và chuyển ngữ cảnh.

**Interviewer hỏi**

Tại sao hai request khác nhau lại có cùng mã trên log?

**Expected Answer**

MDC thường đi theo luồng xử lý. Worker trong pool phục vụ nhiều request nên nếu không dọn, dữ liệu cũ có thể xuất hiện ở lần sau.

**Giải thích chi tiết**

Em đặt context ở biên request và khôi phục khi rời phạm vi. Cách này áp dụng trên cùng luồng. Khi chuyển qua executor, em chuyển context phù hợp rồi dọn ở worker.

**Ví dụ thực hành**

```java
String previous = MDC.get("requestId");
try {
    MDC.put("requestId", requestId);
    chain.doFilter(request, response);
} finally {
    if (previous == null) MDC.remove("requestId");
    else MDC.put("requestId", previous);
}
```

**Kiểm chứng** — Dùng một worker xử lý hai yêu cầu, yêu cầu đầu ném ngoại lệ. Dòng log thứ hai chỉ được mang ID mới.

**Key Points**

- MDC theo luồng
- Dọn và chuyển ngữ cảnh

**Common Mistakes**

- Coi MDC tự đi theo mọi executor.

**Góc nhìn khi triển khai** — Không dùng requestId làm nhãn metric vì số giá trị khác nhau tăng theo lượng request.

**Follow-up Trigger** — Khi ứng viên đã giải thích được dọn và chuyển ngữ cảnh, chuyển sang [Q3](#c25q3) để xét trace context.

---

<a id="c25q3"></a>

### Q3. Trace context

**Level** — Middle

**Liên kết với Q2** — Mã log ở một máy chưa đo được thời gian qua nhiều dịch vụ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối trace context với đường thực thi quyết định độ trễ.

**Interviewer hỏi**

Làm sao biết 900 ms của một request đã tiêu ở service nào?

**Expected Answer**

Em xem trace end-to-end, so các span của gateway, ứng dụng và database. Trace ID liên kết cả hành trình còn span ID định danh từng thao tác.

**Giải thích chi tiết**

Với các nhánh chạy song song, tổng thời lượng span con có thể vượt thời gian người dùng chờ. Ví dụ OpenTelemetry tạo span con trong context hiện tại. Để nối qua mạng, HTTP client cần inject và server cần extract trace context, có thể qua instrumentation.

**Ví dụ thực hành**

```java
Span span = tracer.spanBuilder("stock.reserve").startSpan();
try (Scope scope = span.makeCurrent()) {
    stock.reserve(items);
} catch (RuntimeException e) {
    span.recordException(e);
    span.setStatus(StatusCode.ERROR);
    throw e;
} finally { span.end(); }
```

**Kiểm chứng** — Theo một trace mẫu qua hai service, đối chiếu parent ID và khoảng thời gian chồng lấn.

**Key Points**

- Trace context
- Đường thực thi quyết định độ trễ

**Common Mistakes**

- Cộng cơ học thời lượng của các span song song.

**Góc nhìn khi triển khai** — Em kiểm tra trước khi tạo thêm span để tránh ghi trùng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đường thực thi quyết định độ trễ, chuyển sang [Q4](#c25q4) để xét histogram và p95.

---

<a id="c25q4"></a>

### Q4. Histogram và p95

**Level** — Middle

**Liên kết với Q3** — Một trace chậm có thể là ngoại lệ nên phải đối chiếu phân bố trên dashboard.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối histogram và p95 với nhãn metric và lưu lượng.

**Interviewer hỏi**

Dashboard báo p95 tăng nhưng trung bình vẫn thấp. Em đọc Prometheus thế nào?

**Expected Answer**

Một nhóm nhỏ request chậm có thể kéo p95 lên trong khi phần lớn vẫn nhanh. Em tách theo route mẫu, xem đồng thời số request, tỷ lệ lỗi và độ trễ.

**Giải thích chi tiết**

Với histogram cổ điển, em cộng tốc độ tăng của bucket trước khi lấy phân vị. Truy vấn giả định Actuator và Micrometer đã xuất histogram với tên và nhãn trên. le giữ biên bucket, kết quả tính bằng giây. Trong Grafana, em đối chiếu với thời điểm deploy và tải thực tế. Actuator cung cấp các endpoint phục vụ quan sát như health, metrics và thông tin ứng dụng khi được bật. Để Prometheus thu thập cần registry tương ứng và endpoint prometheus được expose trong phạm vi phù hợp. Grafana truy vấn dữ liệu lưu ở Prometheus.

**Ví dụ thực hành**

```promql
histogram_quantile(
  0.95,
  sum by (le, uri) (
    rate(http_server_requests_seconds_bucket{job="shop"}[5m])
  )
)
```

**Kiểm chứng** — Đọc tên metric tại endpoint Prometheus nội bộ, kiểm tra bucket quanh ngưỡng cần đo và thử một route có độ trễ đã biết.

**Key Points**

- Histogram và p95
- Nhãn metric và lưu lượng

**Common Mistakes**

- Lấy trung bình p95 của từng pod.

**Góc nhìn khi triển khai** — Không lấy trung bình p95 của từng pod.

**Follow-up Trigger** — Khi ứng viên đã giải thích được nhãn metric và lưu lượng, chuyển sang [Q5](#c25q5) để xét thread dump và chủ khóa.

---

<a id="c25q5"></a>

### Q5. Thread dump và chủ khóa

**Level** — Middle

**Liên kết với Q4** — Đã khoanh được thời điểm chậm, cần biết các worker đang chờ gì.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thread dump và chủ khóa với cạn pool và vòng chờ.

**Interviewer hỏi**

Ứng dụng đứng, CPU thấp, em tìm deadlock hay cạn pool bằng cách nào?

**Expected Answer**

Em lấy vài thread dump cách nhau một khoảng ngắn. Nếu nhiều luồng chờ cùng pool, em tìm bên đang giữ tài nguyên.

**Giải thích chi tiết**

Nếu có vòng A giữ khóa X chờ Y và B giữ Y chờ X thì đó là dấu hiệu deadlock. 1234 là PID minh họa. Em so chủ khóa và stack giữa các lần chụp. WAITING đơn lẻ có thể chỉ là worker đang rảnh.

**Ví dụ thực hành**

```shell
jcmd 1234 Thread.print -l
```

**Kiểm chứng** — Đối chiếu thời điểm request ngừng tiến triển với active connections, pending threads và stack giữ tài nguyên.

**Key Points**

- Thread dump và chủ khóa
- Cạn pool và vòng chờ

**Common Mistakes**

- Đếm số thread WAITING mà không xem stack.

**Góc nhìn khi triển khai** — Deadlock ở database cần xem thêm thông tin khóa và phiên của database.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cạn pool và vòng chờ, chuyển sang [Q6](#c25q6) để xét lấy mẫu CPU.

---

<a id="c25q6"></a>

### Q6. Lấy mẫu CPU

**Level** — Middle

**Liên kết với Q5** — Nếu worker không chờ mà chiếm CPU, cần quan sát theo thời gian.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối lấy mẫu CPU với chuẩn hóa theo tải.

**Interviewer hỏi**

CPU lên cao sau khi deploy, vì sao em chưa tăng số pod ngay?

**Expected Answer**

Nếu người dùng bị ảnh hưởng em có thể giảm tải hoặc rollback trước. Để tìm nguyên nhân, em so CPU theo lưu lượng, GC, số lượt retry và lấy mẫu stack trong giai đoạn tải cao.

**Giải thích chi tiết**

Một thread dump duy nhất khó phân biệt đoạn mã nóng với đoạn tình cờ đang chạy. Em mở bản ghi trong JDK Mission Control, xem phương thức chiếm nhiều mẫu CPU rồi đối chiếu allocation và GC.

**Ví dụ thực hành**

```shell
jcmd 1234 JFR.start name=cpu settings=profile duration=60s filename=cpu.jfr
```

**Kiểm chứng** — Đo CPU trên mỗi request với cùng bộ tải trước và sau khi sửa, kèm p95 và tỷ lệ lỗi.

**Key Points**

- Lấy mẫu CPU
- Chuẩn hóa theo tải

**Common Mistakes**

- Chỉ nhìn một stack tại một thời điểm để kết luận hotspot.

**Góc nhìn khi triển khai** — Nếu phần lớn CPU nằm ở serialize JSON, tăng pod chỉ xử lý tải tạm thời và cần kiểm tra kích thước phản hồi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chuẩn hóa theo tải, chuyển sang [Q7](#c25q7) để xét heap sau GC.

---

<a id="c25q7"></a>

### Q7. Heap sau GC

**Level** — Senior

**Liên kết với Q6** — Profiler cho thấy GC bận, cần phân biệt cấp phát tạm thời với dữ liệu bị giữ sống.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối heap sau GC với đường tới GC roots.

**Interviewer hỏi**

Heap tăng từ 40% lên 85% đã đủ kết luận rò bộ nhớ chưa?

**Expected Answer**

Chưa đủ. Em xem mức bộ nhớ còn sống sau các đợt GC tương đương dưới cùng tải. Cache đang làm nóng có thể tăng rồi ổn định.

**Giải thích chi tiết**

Nếu đường nền tiếp tục lên, em xem lớp nào tăng và đối tượng nào giữ chúng sống. Thread dump cho biết luồng đang làm gì, heap dump cho biết đối tượng và đường tham chiếu. Em xem retained size và đường tới GC roots.

**Ví dụ thực hành**

```shell
jcmd 1234 GC.class_histogram
jcmd 1234 GC.heap_dump /diagnostics/shop-01.hprof
```

**Kiểm chứng** — Sau khi giới hạn cache hoặc dọn ThreadLocal, chạy lại tải đủ lâu và so nền heap sau GC cùng số đối tượng bị giữ.

**Key Points**

- Heap sau GC
- Đường tới GC roots

**Common Mistakes**

- Kết luận memory leak chỉ từ đỉnh heap.

**Góc nhìn khi triển khai** — Heap dump có thể gây pause, tốn đĩa và chứa dữ liệu nhạy cảm nên chọn instance phù hợp và nơi lưu hạn chế truy cập.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đường tới GC roots, đưa dữ kiện ở [Q8](#c25q8) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c25q8"></a>

### Q8. Ca thực tế · Điều tra checkout chậm qua nhiều dịch vụ

**Level** — Senior

**Liên kết với Q7** — Đưa đường tới GC roots vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Checkout chậm sau deploy, khách nhận lỗi không đều.

**Vấn đề và bằng chứng** — p95 tăng từ 180 ms lên 2,4 giây, CPU 35%, pool chờ tăng. Một trace cho thấy truy vấn 15 ms, heap đỉnh tăng gấp đôi.

**Ràng buộc** — Chỉ có thể lấy mẫu trên một pod và không ghi payload khách. Cần giảm ảnh hưởng trong 10 phút.

**Interviewer hỏi**

Em ưu tiên điều tra gì và khi nào quyết định quay lui?

**Expected Answer**

Em đối chiếu phiên bản mới và cũ cùng tải, tách thời gian lấy kết nối khỏi SQL, xem nhiều thread dump và trace giao dịch dài. Một truy vấn nhanh không loại trừ truy vấn khác chậm. Heap đỉnh cao cũng chưa chứng minh leak.

**Giải thích chi tiết · Phương án và đánh đổi**

Nếu pod mới làm tăng lỗi rõ rệt và tương thích schema, giảm traffic hoặc rollback trước. Nếu cả hai cùng bị, kiểm tra tài nguyên dùng chung và chặn tải dư. Dùng JFR khi cần thay vì lấy heap dump nặng ngay trên đường phục vụ.

**Key Points**

- So sánh hai phiên bản dưới cùng mức tải.
- Chọn biện pháp giảm ảnh hưởng có thể kiểm chứng.

**Common Mistakes**

- Giả định sai — một trace có SQL nhanh loại trừ mọi vấn đề database.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Theo dõi p95, lỗi, thời gian chờ pool và nền heap sau GC qua cùng khoảng tải, xác nhận các đơn chưa rõ trạng thái được đối soát.

## Conditional Follow-ups · C25

Đặt điểm rẽ tại [Q2](#c25q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu request thứ hai không hề gán requestId, vì sao log vẫn mang ID của request trước?”

  **Đáp án phản biện** — Worker có thể được dùng lại và MDC chưa dọn. Ghi đè ở đầu lượt không đủ nếu có đường đi bỏ qua gán hoặc ném lỗi. Sau đó quay lại [Q2](#c25q2).

- **Trả lời thiếu** — “Trong callback lồng nhau, remove vô điều kiện có an toàn không?”

  **Ý cần bổ sung** — Nếu context bên ngoài còn cần ID, phải lưu và khôi phục giá trị cũ trong finally. Chỉ remove khi không có giá trị trước đó.

- **Trả lời đúng** — “Làm sao biết 900 ms của một request đã tiêu ở service nào?” Đối chiếu lời giải và ví dụ tại [Q3](#c25q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q8](#c25q8). Hỏi “Em ưu tiên điều tra gì và khi nào quyết định quay lui?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C25

### Junior

- Giải thích được mức log và cấu trúc và giới hạn dữ liệu được ghi.
- Dự đoán hành vi của ví dụ tại [Q2](#c25q2) theo MDC theo luồng.

### Middle

- Lập luận được về trace context và nhãn metric và lưu lượng khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Đọc tên metric tại endpoint Prometheus nội bộ, kiểm tra bucket quanh ngưỡng cần đo và thử một route có độ trễ đã biết.

### Senior

- Dùng tín hiệu quan sát để thu hẹp giả thuyết và kiểm chứng kết luận.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Theo dõi p95, lỗi, thời gian chờ pool và nền heap sau GC qua cùng khoảng tải, xác nhận các đơn chưa rõ trạng thái được đối soát.

### Red Flags

- Cộng cơ học thời lượng của các span song song.
- Vẫn cho rằng một trace có SQL nhanh loại trừ mọi vấn đề database sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
