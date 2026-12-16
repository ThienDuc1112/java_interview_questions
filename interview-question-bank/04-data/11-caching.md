# Caching

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c22"></a>

## Interview Chain 22 · Giá bán cũ sau chiến dịch giảm giá

**Mục tiêu** — Bảo vệ tính đúng của cache trong lúc ghi và khi tăng tải.

**Kiến thức cần đánh giá** — Cache-aside · Ranh giới tenant · CachePut và CacheEvict · Cuộc đua đọc lại · Gộp lần nạp · Chi phí mạng và chia sẻ.

**Độ khó** — Junior → Middle → Senior

---

<a id="c22q1"></a>

### Q1. Cache-aside

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối cache-aside với điều kiện ghi kết quả.

**Interviewer hỏi**

Đọc một sản phẩm bằng @Cacheable thì database được gọi khi nào?

**Expected Answer**

Với cache-aside, ứng dụng tìm trong cache trước. Khi thiếu, Spring gọi phương thức thật rồi lưu kết quả đủ điều kiện.

**Giải thích chi tiết**

Lần sau cùng khóa có thể nhận ngay dữ liệu đã lưu nếu gọi qua proxy và đã bật caching. #p0 chỉ tham số đầu tiên. Ở đây em không lưu null để sản phẩm vừa được tạo có thể tìm thấy ngay. Cache abstraction của Spring định nghĩa thao tác và điểm chặn qua proxy. CacheManager tìm cache tương ứng, còn TTL, giới hạn bộ nhớ và hỗ trợ đồng bộ phụ thuộc provider. Lời gọi this.find trong cùng bean thường bỏ qua interceptor.

**Ví dụ thực hành**

```java
@Cacheable(cacheNames = "products", key = "#p0", unless = "#result == null")
public ProductView find(long id) {
    return repository.findView(id).orElse(null);
}
```

**Kiểm chứng** — Gọi cùng ID hai lần qua bean thật rồi kiểm tra repository chỉ chạy một lần với sản phẩm có tồn tại.

**Key Points**

- Cache-aside
- Điều kiện ghi kết quả

**Common Mistakes**

- Kỳ vọng phương thức thật luôn chạy để kiểm tra giá trên cache hit.

**Góc nhìn khi triển khai** — Đổi lại, truy vấn mã không tồn tại lặp lại sẽ tiếp tục xuống database.

**Follow-up Trigger** — Khi ứng viên đã giải thích được điều kiện ghi kết quả, chuyển sang [Q2](#c22q2) để xét ranh giới tenant.

---

<a id="c22q2"></a>

### Q2. Ranh giới tenant

**Level** — Middle

**Liên kết với Q1** — Khi bỏ qua lần đọc thật, kết quả phải đúng cho mọi biến thể của khóa.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối ranh giới tenant với thuộc tính làm đổi kết quả.

**Interviewer hỏi**

Cùng ID nhưng hai cửa hàng thấy giá của nhau. Em sửa khóa cache thế nào?

**Expected Answer**

Khóa phải chứa mọi đầu vào có thể làm thay đổi kết quả. Nếu mã hàng chỉ duy nhất trong từng shop thì khóa chỉ có mã hàng sẽ gây va chạm.

**Giải thích chi tiết**

Tiền tệ và nhóm giá cũng có thể quan trọng. Shop và tier lấy từ ngữ cảnh đã kiểm tra quyền.

**Ví dụ thực hành**

```java
record PriceKey(long shopId, long productId, String currency, String tier) {}

@Cacheable(cacheNames = "prices", key = "#p0")
public Money price(PriceKey key) { return pricing.lookup(key); }
```

**Kiểm chứng** — Giữ productId cố định rồi thay từng yếu tố của khóa. Mỗi tổ hợp phải trả đúng mức giá riêng.

**Key Points**

- Ranh giới tenant
- Thuộc tính làm đổi kết quả

**Common Mistakes**

- Dùng mỗi productId dù giá khác theo kênh.

**Góc nhìn khi triển khai** — Khi dùng Redis, cần thống nhất cách chuyển PriceKey thành chuỗi ổn định giữa các phiên bản ứng dụng và tránh chứa thông tin bí mật.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thuộc tính làm đổi kết quả, chuyển sang [Q3](#c22q3) để xét CachePut và CacheEvict.

---

<a id="c22q3"></a>

### Q3. CachePut và CacheEvict

**Level** — Middle

**Liên kết với Q2** — Khóa đọc đã đúng, bước ghi cũng phải cập nhật cùng phạm vi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối CachePut và CacheEvict với phạm vi vô hiệu hóa.

**Interviewer hỏi**

Đã cập nhật giá rồi mà khách vẫn thấy giá cũ. Dùng CachePut hay CacheEvict?

**Expected Answer**

Nếu kết quả cập nhật đã là biểu diễn chính xác mà màn hình đọc cần thì CachePut luôn chạy method rồi ghi kết quả vào cache. Nếu thay đổi làm nhiều biểu diễn mất hiệu lực, em thường xóa khóa liên quan để lần đọc sau nạp lại.

**Giải thích chi tiết**

Xóa cache chi tiết sản phẩm chưa xử lý cache trang danh sách hoặc giá theo vùng. Mặc định việc eviction qua annotation diễn ra sau khi phương thức hoàn thành thành công, nhưng mốc đó có thể nằm trước commit nếu còn transaction bên ngoài. Đặt beforeInvocation làm thay đổi cả cách xử lý khi có ngoại lệ.

**Ví dụ thực hành**

```java
@CachePut(cacheNames = "products", key = "#p0")
public ProductView change(long id, Price price) {
    return catalog.changeAndRead(id, price);
}

@CacheEvict(cacheNames = "products", key = "#p0")
public void delete(long id) { catalog.delete(id); }
```

**Kiểm chứng** — Đọc chi tiết và danh sách trước khi đổi giá, sau đó kiểm tra cả hai đường đọc trên hai instance.

**Key Points**

- CachePut và CacheEvict
- Phạm vi vô hiệu hóa

**Common Mistakes**

- Xóa một khóa chi tiết rồi bỏ sót danh sách và giá theo nhóm.

**Góc nhìn khi triển khai** — Em lập danh sách các dạng dữ liệu bị ảnh hưởng trước khi chọn phạm vi xóa.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phạm vi vô hiệu hóa, chuyển sang [Q4](#c22q4) để xét cuộc đua đọc lại.

---

<a id="c22q4"></a>

### Q4. Cuộc đua đọc lại

**Level** — Middle

**Liên kết với Q3** — Ngay cả khi tìm đúng khóa, thứ tự giữa commit và eviction vẫn có thể sai.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối cuộc đua đọc lại với ranh giới sau commit.

**Interviewer hỏi**

Vì sao xóa cache ngay sau UPDATE vẫn có thể để lại dữ liệu cũ?

**Expected Answer**

Giao dịch A đã UPDATE nhưng chưa commit và xóa khóa. B đọc cache trống, đọc database thấy bản cũ rồi lưu lại. Khi A commit, cache vẫn giữ bản đó.

**Giải thích chi tiết**

Em chuyển việc xóa ra sau commit để giảm cửa sổ này. Sự kiện cần được phát trong transaction và cache phải được cấu hình sẵn. Cách trên vẫn có thể mất sự kiện khi tiến trình dừng, hoặc có lần đọc cũ ghi muộn.

**Ví dụ thực hành**

```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void onPriceChanged(PriceChanged e) {
    cacheManager.getCache("products").evict(e.id());
}
```

**Kiểm chứng** — Dùng hai luồng dừng ở các mốc đọc cũ, commit và ghi cache. Kiểm tra thời gian tồn tại của bản cũ.

**Key Points**

- Cuộc đua đọc lại
- Ranh giới sau commit

**Common Mistakes**

- Coi xóa cache là thao tác nguyên tử cùng commit database.

**Góc nhìn khi triển khai** — Em dùng TTL làm giới hạn phụ, cân nhắc outbox và kiểm tra phiên bản khi yêu cầu chặt hơn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được ranh giới sau commit, chuyển sang [Q5](#c22q5) để xét gộp lần nạp.

---

<a id="c22q5"></a>

### Q5. Gộp lần nạp

**Level** — Middle

**Liên kết với Q4** — Nếu nhiều yêu cầu cùng đọc lại khóa bị xóa, tải database có thể tăng đột biến.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối gộp lần nạp với phạm vi đồng bộ của provider.

**Interviewer hỏi**

Một khóa nóng hết hạn làm database nhận hàng nghìn truy vấn. Em xử lý thế nào?

**Expected Answer**

Đây là cache stampede. Em gộp các lần nạp cùng khóa để một bên đọc database còn các bên khác chờ kết quả có giới hạn.

**Giải thích chi tiết**

Spring có tùy chọn sync nhưng khả năng đồng bộ phụ thuộc cache provider. Với cache cục bộ, 10 instance vẫn có thể tải 10 lần.

**Ví dụ thực hành**

```java
@Cacheable(cacheNames = "hot", key = "#p0", sync = true)
public ProductView load(long id) { return repository.requireView(id); }
```

**Kiểm chứng** — Xóa khóa rồi phát đồng thời 100 lượt đọc, đếm truy vấn theo từng instance và đo thời gian chờ khi lần nạp đầu thất bại.

**Key Points**

- Gộp lần nạp
- Phạm vi đồng bộ của provider

**Common Mistakes**

- Dùng TTL ngẫu nhiên như lời giải duy nhất cho một khóa cực nóng.

**Góc nhìn khi triển khai** — Thêm độ lệch ngẫu nhiên vào TTL hữu ích khi nhiều khóa cùng hết hạn, còn một khóa cực nóng có thể cần làm mới sớm.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phạm vi đồng bộ của provider, chuyển sang [Q6](#c22q6) để xét chi phí mạng và chia sẻ.

---

<a id="c22q6"></a>

### Q6. Chi phí mạng và chia sẻ

**Level** — Senior

**Liên kết với Q5** — Đồng bộ trong một tiến trình chưa giải quyết việc nhiều máy cùng cache.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chi phí mạng và chia sẻ với TTL và eviction do thiếu bộ nhớ.

**Interviewer hỏi**

Cache trong JVM hay Redis phù hợp hơn khi chạy nhiều bản ứng dụng?

**Expected Answer**

Cache local đọc nhanh và không phụ thuộc mạng nhưng mỗi JVM có bản riêng. Redis giúp chia sẻ dữ liệu, đổi lại có độ trễ mạng, tuần tự hóa và khả năng lỗi kết nối.

**Giải thích chi tiết**

Em chọn theo mức chấp nhận dữ liệu cũ và chi phí khi miss. EX đặt hạn 60 giây. Redis vẫn có thể loại khóa sớm khi thiếu bộ nhớ tùy eviction policy. LRU ưu tiên loại khóa lâu chưa dùng, LFU dựa vào tần suất.

**Ví dụ thực hành**

```redis
SET product:8:v2 "price=120000" EX 60
TTL product:8:v2
DEL product:8:v2
```

**Kiểm chứng** — Theo dõi hit rate, số khóa bị loại, p99 và tải database khi giả lập Redis chậm trong môi trường thử.

**Key Points**

- Chi phí mạng và chia sẻ
- TTL và eviction do thiếu bộ nhớ

**Common Mistakes**

- Coi Redis luôn giữ khóa đến hết TTL.

**Góc nhìn khi triển khai** — Khi Redis lỗi, đọc thẳng database không giới hạn có thể làm sập luôn tầng dữ liệu.

**Follow-up Trigger** — Khi ứng viên đã giải thích được TTL và eviction do thiếu bộ nhớ, đưa dữ kiện ở [Q7](#c22q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c22q7"></a>

### Q7. Ca thực tế · Giá bán cũ sau chiến dịch giảm giá

**Level** — Senior

**Liên kết với Q6** — Đưa TTL và eviction do thiếu bộ nhớ vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Cửa hàng có 8 instance và một khóa giá khuyến mại nhận 2.000 lượt đọc mỗi giây.

**Vấn đề và bằng chứng** — Sau cập nhật, 2 máy giữ giá cũ 60 giây. Khi hết hạn database tăng từ 50 lên 900 truy vấn mỗi giây.

**Ràng buộc** — Giá thanh toán phải đúng tại thời điểm xác nhận. Màn hình được phép trễ tối đa 5 giây.

**Interviewer hỏi**

Em giải quyết dữ liệu cũ và tải đột biến bằng cùng cơ chế được không?

**Expected Answer**

Em kiểm tra version ở từng lớp cache, thời điểm commit, thời điểm gỡ khóa và lúc ghi trở lại. Cần tách mất sự kiện invalidation khỏi hiện tượng nhiều request đồng thời miss. Đo số lần nạp cho cùng khóa theo từng máy.

**Giải thích chi tiết · Phương án và đánh đổi**

Xác minh giá ở nguồn có thẩm quyền khi thanh toán. Với màn hình, giới hạn tuổi bản dùng được và từ chối phục vụ giá quá hạn nếu chưa xác minh. Gộp lần nạp bảo vệ database, còn kiểm tra version ngăn giá cũ ghi đè. Đổi lại có thêm truy cập và trạng thái phối hợp.

**Key Points**

- Kiểm soát tuổi dữ liệu và số lần nạp bằng hai cơ chế riêng.
- Giá xác nhận cần nguồn có thẩm quyền.

**Common Mistakes**

- Giả định sai — TTL ngắn tự bảo đảm vừa nhất quán vừa không quá tải.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Phát cập nhật khi một lần đọc cũ đang dở, làm mất một thông báo rồi tạo burst. Đo độ cũ lớn nhất và số truy vấn thực.

## Conditional Follow-ups · C22

Đặt điểm rẽ tại [Q2](#c22q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Khách thuộc hai shop cùng hỏi SKU 12, hai giá khác nhau có cùng cache key được không?”

  **Đáp án phản biện** — Không thể dùng chung một value nếu kết quả phụ thuộc shop. Cần lấy tenant tin cậy và đưa nó vào phạm vi cache. Sau đó quay lại [Q2](#c22q2).

- **Trả lời thiếu** — “Thêm mọi header của request vào key có giải quyết tối ưu không?”

  **Ý cần bổ sung** — Các trường thừa làm tăng số khóa và giảm hit rate. Chỉ giữ chiều thay đổi kết quả và chuẩn hóa chúng.

- **Trả lời đúng** — “Đã cập nhật giá rồi mà khách vẫn thấy giá cũ. Dùng CachePut hay CacheEvict?” Đối chiếu lời giải và ví dụ tại [Q3](#c22q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c22q7). Hỏi “Em giải quyết dữ liệu cũ và tải đột biến bằng cùng cơ chế được không?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C22

### Junior

- Giải thích được cache-aside và điều kiện ghi kết quả.
- Dự đoán hành vi của ví dụ tại [Q2](#c22q2) theo ranh giới tenant.

### Middle

- Lập luận được về CachePut và CacheEvict và ranh giới sau commit khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Dùng hai luồng dừng ở các mốc đọc cũ, commit và ghi cache. Kiểm tra thời gian tồn tại của bản cũ.

### Senior

- Bảo vệ tính đúng của cache trong lúc ghi và khi tăng tải.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Phát cập nhật khi một lần đọc cũ đang dở, làm mất một thông báo rồi tạo burst. Đo độ cũ lớn nhất và số truy vấn thực.

### Red Flags

- Xóa một khóa chi tiết rồi bỏ sót danh sách và giá theo nhóm.
- Vẫn cho rằng TTL ngắn tự bảo đảm vừa nhất quán vừa không quá tải sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
