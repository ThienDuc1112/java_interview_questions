# Database & SQL

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c20"></a>

## Interview Chain 20 · Báo cáo doanh thu vừa sai vừa chậm

**Mục tiêu** — Kiểm tra đúng tập dữ liệu trước khi tối ưu đường đọc và tranh chấp khi ghi.

**Kiến thức cần đánh giá** — Ngữ nghĩa LEFT JOIN · NOT EXISTS · Chuẩn hóa dữ liệu hiện tại · Tiền tố B-tree · Chi phí bỏ dòng · Ước lượng và số dòng thực · Thời gian giữ kết nối · Vòng khóa database.

**Độ khó** — Junior → Middle → Senior

---

<a id="c20q1"></a>

### Q1. Ngữ nghĩa LEFT JOIN

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối ngữ nghĩa LEFT JOIN với đếm giá trị khác null.

**Interviewer hỏi**

Vì sao đếm đơn bằng LEFT JOIN lại cho khách chưa mua hàng kết quả bằng 1?

**Expected Answer**

Khách không có đơn vẫn được giữ lại bằng một dòng có các cột đơn là null. COUNT(*) đếm dòng đó, còn COUNT(o.id) chỉ đếm ID khác null.

**Giải thích chi tiết**

Em cũng đặt điều kiện PAID trong ON để giữ khách chưa có đơn thanh toán. Nếu chuyển điều kiện trạng thái xuống WHERE thì dòng có status null bị loại.

**Ví dụ thực hành**

```sql
SELECT c.id, COUNT(o.id) AS paid_count
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id AND o.status = 'PAID'
GROUP BY c.id;
```

**Kiểm chứng** — Dùng ba khách có lần lượt 0 đơn, 1 đơn chờ và 2 đơn đã trả. Kết quả mong đợi là 0, 0, 2.

**Key Points**

- Ngữ nghĩa LEFT JOIN
- Đếm giá trị khác null

**Common Mistakes**

- Đưa điều kiện trạng thái xuống WHERE rồi tưởng khách không có đơn vẫn còn.

**Góc nhìn khi triển khai** — Khi nối thêm bảng order_lines, một đơn có thể xuất hiện nhiều lần và cần gom trước khi đếm.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đếm giá trị khác null, chuyển sang [Q2](#c20q2) để xét NOT EXISTS.

---

<a id="c20q2"></a>

### Q2. NOT EXISTS

**Level** — Junior

**Liên kết với Q1** — Từ khách có số đơn bằng không, cần nhận diện nhóm chưa mua gì.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối NOT EXISTS với logic ba giá trị với null.

**Interviewer hỏi**

Khi cần tìm khách chưa từng mua hàng, em dùng JOIN hay subquery?

**Expected Answer**

Em chọn NOT EXISTS vì yêu cầu là không có bản ghi phù hợp. Cách này đặc biệt dễ giải thích nếu có đơn khách vãng lai mang customer_id null.

**Giải thích chi tiết**

NOT IN có thể cho kết quả UNKNOWN khi tập con chứa null. SELECT 1 chỉ thể hiện việc tìm sự tồn tại. Optimizer có thể chọn anti join nên không thể kết luận subquery luôn chạy chậm hơn. JOIN phù hợp nếu cần cột ở cả hai phía. Với kiểm tra tồn tại, một phép join thông thường có thể nhân số dòng cha khi có nhiều bản ghi con.

**Ví dụ thực hành**

```sql
SELECT c.id FROM customers c
WHERE NOT EXISTS (
    SELECT 1 FROM orders o WHERE o.customer_id = c.id
);
```

**Kiểm chứng** — Tạo khách A có đơn, B chưa có đơn và thêm một đơn không gắn khách. Truy vấn phải trả B.

**Key Points**

- NOT EXISTS
- Logic ba giá trị với null

**Common Mistakes**

- So sánh NOT IN với danh sách có null như phép trừ tập thông thường.

**Góc nhìn khi triển khai** — Index trên orders(customer_id) đáng thử khi tập khách lọc nhỏ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được logic ba giá trị với null, chuyển sang [Q3](#c20q3) để xét chuẩn hóa dữ liệu hiện tại.

---

<a id="c20q3"></a>

### Q3. Chuẩn hóa dữ liệu hiện tại

**Level** — Middle

**Liên kết với Q2** — Lọc đúng người rồi vẫn phải xác định giá trị nào thuộc thời điểm bán.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chuẩn hóa dữ liệu hiện tại với snapshot lịch sử.

**Interviewer hỏi**

Sản phẩm đổi tên thì hóa đơn cũ có nên đổi theo không?

**Expected Answer**

Nếu hóa đơn phải thể hiện đúng nội dung lúc mua thì em lưu snapshot tên và đơn giá trên dòng đơn. Danh mục hiện tại vẫn là nguồn tra sản phẩm.

**Giải thích chi tiết**

Đây là chủ đích lưu lịch sử, nên không đồng bộ tên cũ mỗi lần sửa danh mục. Với bảng lớn, em thêm cột nullable trước rồi triển khai mã ghi mới. Dữ liệu cũ chỉ nên được bổ sung từ nguồn lịch sử đáng tin. Chuẩn hóa tách thông tin hiện tại về sản phẩm ra bảng danh mục, giúp tránh sửa cùng thuộc tính ở nhiều nơi. Lưu bản sao để tăng tốc đọc là denormalization có chi phí đồng bộ. Còn tên tại thời điểm mua là một sự kiện lịch sử có ý nghĩa riêng.

**Ví dụ thực hành**

```sql
ALTER TABLE order_lines ADD COLUMN name_at_purchase text;

INSERT INTO order_lines(order_id, product_id, name_at_purchase)
SELECT :order_id, id, name FROM products WHERE id = :product_id;
```

**Kiểm chứng** — Mua một sản phẩm, đổi tên danh mục rồi mở lại hóa đơn. Kiểm tra thêm cách hiển thị cho đơn cũ thiếu snapshot.

**Key Points**

- Chuẩn hóa dữ liệu hiện tại
- Snapshot lịch sử

**Common Mistakes**

- Lấy tên hôm nay ghi đè lịch sử không có bằng chứng.

**Góc nhìn khi triển khai** — Nếu không có lịch sử, không thể khẳng định tên hiện tại chính là tên lúc mua.

**Follow-up Trigger** — Khi ứng viên đã giải thích được snapshot lịch sử, chuyển sang [Q4](#c20q4) để xét tiền tố B-tree.

---

<a id="c20q4"></a>

### Q4. Tiền tố B-tree

**Level** — Middle

**Liên kết với Q3** — Đã thống nhất dữ liệu cần hiển thị, có thể thiết kế đường truy cập cho từng shop.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tiền tố B-tree với thứ tự cột và sắp xếp.

**Interviewer hỏi**

Tìm 20 đơn đã thanh toán mới nhất của một shop thì đặt thứ tự cột trong index ra sao?

**Expected Answer**

Em bắt đầu từ điều kiện lọc và thứ tự trả kết quả. B-tree giữ các khóa theo thứ tự, nên nếu cố định shop và trạng thái ở phần đầu, database có thể đi tiếp theo thời gian rồi dừng sớm sau 20 dòng.

**Giải thích chi tiết**

ID giúp thứ tự ổn định khi nhiều đơn cùng thời điểm. Nếu màn hình thường lấy mọi trạng thái, cột status ở giữa lại cản trở việc đọc theo thời gian chung.

**Ví dụ thực hành**

```sql
CREATE INDEX idx_orders_feed
ON orders (shop_id, status, created_at DESC, id DESC);

SELECT id, created_at FROM orders
WHERE shop_id = 8 AND status = 'PAID'
ORDER BY created_at DESC, id DESC LIMIT 20;
```

**Kiểm chứng** — So kế hoạch của cả hai kiểu lọc với dữ liệu có phân bố gần thực tế.

**Key Points**

- Tiền tố B-tree
- Thứ tự cột và sắp xếp

**Common Mistakes**

- Đặt cột theo độ phân biệt giảm dần mà bỏ qua điều kiện truy vấn.

**Góc nhìn khi triển khai** — Em cân nhắc thêm index khác dựa trên tần suất đọc và chi phí ghi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thứ tự cột và sắp xếp, chuyển sang [Q5](#c20q5) để xét chi phí bỏ dòng.

---

<a id="c20q5"></a>

### Q5. Chi phí bỏ dòng

**Level** — Middle

**Liên kết với Q4** — Index đã khớp thứ tự, nhưng trang sâu vẫn có thể phải đọc nhiều dòng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chi phí bỏ dòng với mốc cursor.

**Interviewer hỏi**

Khi nào phân trang bằng OFFSET vẫn là lựa chọn hợp lý?

**Expected Answer**

Nếu người quản trị cần nhảy tới trang 7 của bảng nhỏ, OFFSET đơn giản và đáp ứng đúng nhu cầu. Ở danh sách dài, truy vấn phải bỏ qua nhiều bản ghi, còn việc chèn mới ở đầu có thể làm trang kế lặp lại dòng đã thấy.

**Giải thích chi tiết**

Câu đầu lấy trang thứ ba khi mỗi trang 10 dòng. Câu sau lấy 10 dòng tiếp theo sau ID 81 bất kể đã có bao nhiêu dòng mới ở đầu.

**Ví dụ thực hành**

```sql
SELECT id FROM orders ORDER BY id DESC LIMIT 10 OFFSET 20;
-- Nếu trang cũ kết thúc tại ID 81
SELECT id FROM orders WHERE id < 81 ORDER BY id DESC LIMIT 10;
```

**Kiểm chứng** — Chèn ID 101 vào danh sách từ 100 xuống 1 sau khi đọc hai trang đầu. OFFSET có thể lặp ID 81, còn cursor bắt đầu ở 80.

**Key Points**

- Chi phí bỏ dòng
- Mốc cursor

**Common Mistakes**

- Giả định cursor tự tạo snapshot bất biến.

**Góc nhìn khi triển khai** — Cursor không cung cấp khả năng nhảy thẳng tới trang tùy ý một cách tự nhiên.

**Follow-up Trigger** — Khi ứng viên đã giải thích được mốc cursor, chuyển sang [Q6](#c20q6) để xét ước lượng và số dòng thực.

---

<a id="c20q6"></a>

### Q6. Ước lượng và số dòng thực

**Level** — Middle

**Liên kết với Q5** — Đổi cách phân trang chưa lý giải vì sao báo cáo một ngày vẫn đọc cả bảng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối ước lượng và số dòng thực với chi phí đọc block.

**Interviewer hỏi**

Có index trên created_at mà báo cáo ngày vẫn quét toàn bảng. Em điều tra thế nào?

**Expected Answer**

Em xem truy vấn có áp dụng hàm lên cột được đánh index hay không. Với ngày cụ thể, khoảng nửa kín giữ cột nguyên dạng và không bỏ sót phần giây ở sát nửa đêm.

**Giải thích chi tiết**

Trong PostgreSQL em so rows dự đoán và thực tế, số vòng lặp và số block đọc. Nếu ngày đó chiếm phần lớn bảng thì sequential scan có thể rẻ hơn.

**Ví dụ thực hành**

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM orders
WHERE created_at >= TIMESTAMPTZ '2026-08-01 00:00:00+07'
  AND created_at <  TIMESTAMPTZ '2026-08-02 00:00:00+07';
```

**Kiểm chứng** — Thử một ngày ít đơn và một ngày cao điểm. Đặt thêm bản ghi đúng nửa đêm hôm sau để kiểm tra biên.

**Key Points**

- Ước lượng và số dòng thực
- Chi phí đọc block

**Common Mistakes**

- Coi sequential scan luôn là lỗi.

**Góc nhìn khi triển khai** — ANALYZE thực thi câu lệnh thật, nên em dùng truy vấn đọc trong ví dụ này.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chi phí đọc block, chuyển sang [Q7](#c20q7) để xét thời gian giữ kết nối.

---

<a id="c20q7"></a>

### Q7. Thời gian giữ kết nối

**Level** — Middle

**Liên kết với Q6** — Kế hoạch SQL tốt vẫn có thể đi kèm request chậm nếu thời gian nằm trước câu lệnh.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thời gian giữ kết nối với nhu cầu pool theo tải.

**Interviewer hỏi**

Pool 20 kết nối đã đầy nhưng CPU database thấp. Có nên tăng lên 100?

**Expected Answer**

Em xem mỗi request giữ connection trong bao lâu và có bao nhiêu request đang chờ lấy. Nếu 100 request mỗi giây giữ kết nối trung bình 200 ms thì trung bình đã cần 20 kết nối, chưa kể lúc tải tăng.

**Giải thích chi tiết**

Chờ API bên ngoài trong transaction có thể gây đúng hiện tượng này. Pool tái sử dụng kết nối để tránh chi phí thiết lập lặp lại và giới hạn tải lên database.

**Ví dụ thực hành**

```sql
SELECT state, wait_event_type, count(*) AS sessions,
       max(now() - xact_start) AS oldest_transaction
FROM pg_stat_activity
WHERE datname = current_database()
GROUP BY state, wait_event_type;
```

**Kiểm chứng** — Tách lời gọi HTTP ra khỏi transaction và đo lại p95 thời gian chờ connection với cùng tải.

**Key Points**

- Thời gian giữ kết nối
- Nhu cầu pool theo tải

**Common Mistakes**

- Tăng pool trên từng pod mà bỏ qua giới hạn database.

**Góc nhìn khi triển khai** — Em so số phiên idle in transaction với thời gian lấy kết nối của ứng dụng, rồi xử lý lý do giữ lâu trước khi tăng pool trên mọi instance.

**Follow-up Trigger** — Khi ứng viên đã giải thích được nhu cầu pool theo tải, chuyển sang [Q8](#c20q8) để xét vòng khóa database.

---

<a id="c20q8"></a>

### Q8. Vòng khóa database

**Level** — Senior

**Liên kết với Q7** — Một phần kết nối bị giữ lâu do hai giao dịch ghi chờ tài nguyên của nhau.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối vòng khóa database với thử lại cả giao dịch.

**Interviewer hỏi**

Hai giao dịch cập nhật hai ví theo hai chiều ngược nhau có thể deadlock ra sao?

**Expected Answer**

A khóa ví 1 rồi đợi ví 2 trong khi B giữ ví 2 và đợi ví 1. Database có thể hủy một giao dịch để phá vòng chờ.

**Giải thích chi tiết**

Em chuẩn hóa thứ tự lấy khóa cho mọi luồng ghi và giữ giao dịch ngắn. Kể cả đã sắp xếp, khóa từ bảng khác vẫn có thể gây deadlock. Atomicity và durability nằm ở commit của cả giao dịch. Isolation phối hợp các giao dịch chồng lấn, còn consistency cần thêm điều kiện số dư và ràng buộc dữ liệu. READ COMMITTED không tự ngăn mọi lỗi kiểm tra rồi ghi.

**Ví dụ thực hành**

```sql
BEGIN;
SELECT id, balance FROM wallet
WHERE id IN (:from_id, :to_id) ORDER BY id FOR UPDATE;
-- Kiểm tra đủ hai ví, số dư và cập nhật trong cùng giao dịch
COMMIT;
```

**Kiểm chứng** — Dùng hai kết nối chuyển ngược chiều, kiểm tra tổng tiền và số lần ghi sổ sau khi retry.

**Key Points**

- Vòng khóa database
- Thử lại cả giao dịch

**Common Mistakes**

- Chỉ retry lệnh cuối trong transaction đã bị hủy.

**Góc nhìn khi triển khai** — Trong PostgreSQL, khi nhận SQLSTATE 40P01, em rollback rồi thử lại toàn giao dịch với giới hạn và khoảng chờ ngẫu nhiên nếu thao tác cho phép.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thử lại cả giao dịch, đưa dữ kiện ở [Q9](#c20q9) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c20q9"></a>

### Q9. Ca thực tế · Báo cáo doanh thu vừa sai vừa chậm

**Level** — Senior

**Liên kết với Q8** — Đưa thử lại cả giao dịch vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Báo cáo shop có 20 triệu dòng và cửa hàng lớn chiếm 60%.

**Vấn đề và bằng chứng** — Trang đầu 25 ms, trang 20.000 mất 4 giây, khi ghi nhiều thì pool cũng chờ 900 ms.

**Ràng buộc** — Chưa được thêm index tùy ý vì thông lượng ghi đang sát giới hạn. Khách chủ yếu bấm trang tiếp.

**Interviewer hỏi**

Em tách chi phí SQL và thời gian chờ ra sao?

**Expected Answer**

Em đo riêng lấy connection, thực thi, đọc kết quả và mapping. So plan thực tế ở hai độ sâu và ở shop lớn với shop nhỏ. Nếu số dòng bị bỏ tăng theo trang thì OFFSET là ứng viên, nhưng wait event có thể cho thấy khóa hoặc pool chiếm phần lớn thời gian.

**Giải thích chi tiết · Phương án và đánh đổi**

Thử cursor trên thứ tự có sẵn trước. Nếu cần index bổ sung, đo chi phí ghi và dung lượng. Nếu connection bị giữ qua API mạng thì tối ưu SQL đơn thuần chưa giải quyết được hàng đợi.

**Key Points**

- Tách độ trễ trước SQL và trong SQL.
- Đánh giá chi phí ghi trước khi thêm index.

**Common Mistakes**

- Giả định sai — cứ tăng pool là trang sâu sẽ nhanh hơn.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Chạy lại tải hỗn hợp, so p95 từng chặng, số block đọc, số đơn thiếu hoặc trùng và throughput ghi.

## Conditional Follow-ups · C20

Đặt điểm rẽ tại [Q2](#c20q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Có một đơn vãng lai với customer_id null. Vì sao B chưa từng mua vẫn biến mất khi dùng NOT IN?”

  **Đáp án phản biện** — So sánh với null có thể đưa kết quả về UNKNOWN, và WHERE chỉ giữ TRUE. NOT EXISTS kiểm tra sự tồn tại của dòng khớp trực tiếp. Sau đó quay lại [Q2](#c20q2).

- **Trả lời thiếu** — “Nếu chỉ cần biết có đơn, dùng INNER JOIN rồi SELECT tên khách có giữ đúng một dòng mỗi người không?”

  **Ý cần bổ sung** — Một khách nhiều đơn có thể xuất hiện nhiều lần. Dùng EXISTS hoặc xử lý trùng theo đúng khóa khách.

- **Trả lời đúng** — “Sản phẩm đổi tên thì hóa đơn cũ có nên đổi theo không?” Đối chiếu lời giải và ví dụ tại [Q3](#c20q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q9](#c20q9). Hỏi “Em tách chi phí SQL và thời gian chờ ra sao?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C20

### Junior

- Giải thích được ngữ nghĩa LEFT JOIN và đếm giá trị khác null.
- Dự đoán hành vi của ví dụ tại [Q2](#c20q2) theo NOT EXISTS.

### Middle

- Lập luận được về chuẩn hóa dữ liệu hiện tại và thứ tự cột và sắp xếp khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. So kế hoạch của cả hai kiểu lọc với dữ liệu có phân bố gần thực tế.

### Senior

- Kiểm tra đúng tập dữ liệu trước khi tối ưu đường đọc và tranh chấp khi ghi.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Chạy lại tải hỗn hợp, so p95 từng chặng, số block đọc, số đơn thiếu hoặc trùng và throughput ghi.

### Red Flags

- Lấy tên hôm nay ghi đè lịch sử không có bằng chứng.
- Vẫn cho rằng cứ tăng pool là trang sâu sẽ nhanh hơn sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
