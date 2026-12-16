# Transaction Management

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c18"></a>

## Interview Chain 18 · Ghi sổ, audit và hoàn tác từng phần

**Mục tiêu** — Dự đoán chính xác dữ liệu còn lại sau từng đường lỗi.

**Kiến thức cần đánh giá** — ACID · @Transactional · Self-invocation · Quy tắc rollback · REQUIRED · REQUIRES_NEW · NESTED · Propagation bổ sung.

**Độ khó** — Junior → Middle → Senior

---

<a id="c18q1"></a>

### Q1. ACID

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối bốn tính chất ACID với bảo toàn tổng.

**Interviewer hỏi**

Một giao dịch chuyển điểm cần bảo đảm gì? Giả sử đã trừ 20 điểm ở A nhưng bước cộng cho B lỗi.

**Expected Answer**

Atomicity giữ hai bước cùng thành bại, consistency giữ ràng buộc, isolation kiểm soát tương tác đồng thời và durability bảo vệ kết quả đã commit. Rollback phải đưa cả hai số dư về ban đầu khi cùng giao dịch.

**Giải thích chi tiết**

Em sẽ bao hai cập nhật trong một transaction có kiểm tra số dư và số dòng bị ảnh hưởng.

**Ví dụ thực hành**

```java
@Transactional
public void move(long from, long to, long n) {
    if (n <= 0) throw new IllegalArgumentException();
    if (wallets.debitIfEnough(from, n) != 1) throw new InsufficientFunds();
    if (wallets.credit(to, n) != 1) throw new WalletMissing();
}
```

**Kiểm chứng** — Gây lỗi sau lệnh đầu, đọc lại từng ví và tổng điểm.

**Key Points**

- Bốn tính chất ACID
- Bảo toàn tổng

**Common Mistakes**

- Ghi bù bằng một câu lệnh rời sau lỗi. Tiến trình có thể dừng trước khi kịp bù.

**Góc nhìn khi triển khai** — Hai ngoại lệ ở đây kế thừa RuntimeException. debitIfEnough cần điều kiện balance >= n ngay trong UPDATE để tránh hai yêu cầu cùng dùng số dư cũ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được bảo toàn tổng, chuyển sang [Q2](#c18q2) để xét transaction interceptor.

---

<a id="c18q2"></a>

### Q2. @Transactional

**Level** — Junior

**Liên kết với Q1** — Hai lệnh cần dùng cùng transaction vật lý do Spring quản lý.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối transaction interceptor với ranh giới use case.

**Interviewer hỏi**

Spring mở và kết thúc giao dịch ở đâu? Giả sử controller gọi hai service mỗi bên tự mở và commit giao dịch riêng.

**Expected Answer**

Trong chế độ proxy, transaction interceptor dùng transaction manager lấy hoặc mở giao dịch rồi quyết định commit hay rollback theo kết quả. Lỗi ở service thứ hai không tự đảo commit đầu.

**Giải thích chi tiết**

Em sẽ đặt ranh giới ở service điều phối một use case và gọi qua proxy. Hai dependency trong ví dụ thuộc cùng database và tham gia cùng transaction manager. Spring dùng một aspect cho mối quan tâm giao dịch, thường triển khai bằng interceptor trên proxy. Chế độ AspectJ weaving có đường thực thi khác. REQUIRED tham gia giao dịch hiện tại hoặc mở mới khi chưa có.

**Ví dụ thực hành**

```java
@Service
class Checkout {
    @Transactional
    public void place(Order order) {
        inventory.reserve(order);
        orders.save(order);
    }
    // Hai dependency được inject qua constructor
}
```

**Kiểm chứng** — Ghi nhận transaction đang hoạt động ở cả hai repository rồi làm hỏng bước hai.

**Key Points**

- Transaction interceptor
- Ranh giới use case

**Common Mistakes**

- Đặt giao dịch ở mọi controller kể cả lúc gọi mạng. Thời gian giữ tài nguyên tăng và luồng gọi ngoài HTTP khó dùng lại.

**Góc nhìn khi triển khai** — Nếu inventory là API từ xa, rollback cục bộ không tự trả tồn kho.

**Follow-up Trigger** — Khi ứng viên đã giải thích được ranh giới use case, chuyển sang [Q3](#c18q3) để xét self-invocation.

---

<a id="c18q3"></a>

### Q3. Self-invocation

**Level** — Middle

**Liên kết với Q2** — Interceptor chỉ hoạt động khi đường gọi đi qua proxy.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối self-invocation với giao dịch tường minh.

**Interviewer hỏi**

Vì sao annotation trên phương thức nội bộ không mở giao dịch mới? Giả sử hàm ngoài không có transaction tự gọi hàm trong gắn REQUIRED.

**Expected Answer**

Lời gọi this đi thẳng đến target nên interceptor của proxy không có cơ hội áp dụng cấu hình riêng. Hàm trong có thể chạy mà không có giao dịch ở cấp service.

**Giải thích chi tiết**

Em sẽ tách phương thức sang bean cộng tác hoặc dùng TransactionTemplate cho ranh giới tường minh. TransactionTemplate xác định phạm vi ngay trong mã. Mặc định nó vẫn có thể tham gia giao dịch sẵn có.

**Ví dụ thực hành**

```java
public void importRow(Row row) {
    transactionTemplate.executeWithoutResult(status -> {
        validate(row);
        rows.save(row);
    });
}
```

**Kiểm chứng** — So trạng thái giao dịch khi gọi qua bean inject và khi tự gọi.

**Key Points**

- Self-invocation
- Giao dịch tường minh

**Common Mistakes**

- Đổi phương thức trong thành public rồi vẫn gọi this. Đường đi của lời gọi không đổi.

**Góc nhìn khi triển khai** — Muốn mỗi dòng độc lập phải cấu hình propagation tương ứng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giao dịch tường minh, chuyển sang [Q4](#c18q4) để xét quy tắc mặc định.

---

<a id="c18q4"></a>

### Q4. Quy tắc rollback

**Level** — Middle

**Liên kết với Q3** — Ngay cả khi qua proxy vẫn cần xét loại ngoại lệ thoát ra.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối quy tắc mặc định với rollbackFor.

**Interviewer hỏi**

Checked exception có tự rollback không? Giả sử sau khi ghi dữ liệu service ném IOException và không có rollbackFor.

**Expected Answer**

Mặc định thông thường của Spring là rollback với RuntimeException và Error, còn checked exception cần quy tắc phù hợp. Transaction vẫn có thể commit dù caller nhận lỗi.

**Giải thích chi tiết**

Em sẽ khai báo rollbackFor đúng kiểu ngoại lệ nghiệp vụ và cho lỗi đi qua ranh giới transaction. Nếu parse ném IOException, bản ghi start bị hoàn tác.

**Ví dụ thực hành**

```java
@Transactional(rollbackFor = IOException.class)
public void load(Path path) throws IOException {
    imports.start(path);
    rows.saveAll(parse(path));
}
```

**Kiểm chứng** — Đối chiếu dữ liệu sau IOException và RuntimeException trong hai lần chạy độc lập.

**Key Points**

- Quy tắc mặc định
- RollbackFor

**Common Mistakes**

- Bắt mọi lỗi rồi chỉ ghi log. Interceptor có thể thấy phương thức kết thúc bình thường.

**Góc nhìn khi triển khai** — Việc đọc file lớn trong giao dịch chỉ để minh họa lỗi, thực tế nên parse trước khi giữ kết nối.

**Follow-up Trigger** — Khi ứng viên đã giải thích được rollbackFor, chuyển sang [Q5](#c18q5) để xét phạm vi REQUIRED.

---

<a id="c18q5"></a>

### Q5. REQUIRED

**Level** — Middle

**Liên kết với Q4** — Ngoại lệ thoát khỏi bean trong nhưng lại được bean ngoài bắt.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phạm vi REQUIRED với cờ rollback-only.

**Interviewer hỏi**

Vì sao bắt lỗi bên trong rồi mà commit vẫn thất bại? Giả sử bean trong ném lỗi runtime qua proxy và bean ngoài bắt rồi trả thành công.

**Expected Answer**

Hai phạm vi REQUIRED có thể dùng chung một transaction vật lý đã bị đánh dấu rollback-only. Lúc commit ngoài có thể xuất hiện UnexpectedRollbackException.

**Giải thích chi tiết**

Em sẽ để lỗi truyền ra ngoài và xử lý việc cần tồn tại độc lập ở transaction riêng. Lời gọi qua stock đã đưa transaction vào rollback-only. Service trong phải thực sự được gọi qua proxy với quy tắc rollback khớp ngoại lệ. Nếu chỉ tự gọi nội bộ, interceptor bên trong không chạy và kết quả có thể khác.

**Ví dụ thực hành**

```java
@Transactional
public void checkout() {
    try { stock.reserve(); }
    catch (OutOfStock ex) { log.info("Hết hàng"); }
} // stock là bean REQUIRED, OutOfStock là lỗi runtime
```

**Kiểm chứng** — Kiểm tra cả ngoại lệ tại ranh giới ngoài và các bảng sau khi kết thúc.

**Key Points**

- Phạm vi REQUIRED
- Cờ rollback-only

**Common Mistakes**

- Tiếp tục ghi audit trong cùng giao dịch đã hỏng. Bản ghi audit cũng bị rollback theo.

**Góc nhìn khi triển khai** — Dòng log chạy được nhưng lúc phương thức ngoài kết thúc, caller vẫn có thể nhận lỗi commit.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cờ rollback-only, chuyển sang [Q6](#c18q6) để xét commit độc lập.

---

<a id="c18q6"></a>

### Q6. REQUIRES_NEW

**Level** — Middle

**Liên kết với Q5** — Audit phải tồn tại khi nghiệp vụ chính rollback.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối commit độc lập với nhu cầu kết nối bổ sung.

**Interviewer hỏi**

Giao dịch con độc lập có sống sót khi giao dịch ngoài lỗi không? Giả sử audit commit thành công rồi thao tác chính rollback.

**Expected Answer**

REQUIRES_NEW tạm ngưng giao dịch hiện tại và chạy trong giao dịch vật lý khác nếu hạ tầng hỗ trợ. Audit vẫn còn nên nội dung phải phản ánh lần thử thay vì khẳng định thành công.

**Giải thích chi tiết**

Em sẽ giới hạn đồng thời, tính nhu cầu pool và tách audit qua proxy khi thật sự cần commit độc lập. Bản ghi độc lập nên dùng mã lần thử đã có sẵn.

**Ví dụ thực hành**

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void recordAttempt(UUID attemptId) {
    audit.save(new Attempt(attemptId));
}
```

**Kiểm chứng** — Tạo tải đồng thời sát sức chứa rồi xem thời gian lấy kết nối và số dòng audit.

**Key Points**

- Commit độc lập
- Nhu cầu kết nối bổ sung

**Common Mistakes**

- Mở giao dịch con cho mọi dòng trong khi pool vừa đủ cho các giao dịch ngoài. Mỗi worker có thể giữ một kết nối rồi cùng đợi kết nối thứ hai.

**Góc nhìn khi triển khai** — Khóa ngoại trỏ tới đơn chưa commit bên ngoài có thể gây chờ hoặc lỗi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được nhu cầu kết nối bổ sung, chuyển sang [Q7](#c18q7) để xét savepoint.

---

<a id="c18q7"></a>

### Q7. NESTED

**Level** — Middle

**Liên kết với Q6** — Có khi lại muốn hoàn tác từng dòng nhưng vẫn phải tuân thủ commit của cha.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối savepoint với trạng thái JPA trong bộ nhớ.

**Interviewer hỏi**

Savepoint khác commit độc lập thế nào? Nếu bước con thành công nhưng giao dịch cha rollback, dữ liệu con còn không? Khi rollback về savepoint thì trạng thái entity Java có tự khôi phục theo không?

**Expected Answer**

Với JDBC và manager hỗ trợ, NESTED dùng savepoint trong cùng transaction nên có thể hoàn tác một đoạn. Dữ liệu của bước con cũng mất vì chưa có commit riêng.

**Giải thích chi tiết**

Em sẽ xác nhận khả năng hỗ trợ và dùng savepoint cho xử lý JDBC cục bộ có kiểm soát. Giả sử dùng DataSourceTransactionManager và driver hỗ trợ savepoint.

**Ví dụ thực hành**

```java
@Transactional(propagation = Propagation.NESTED)
public void insertLine(Line line) {
    jdbc.update("insert into lines(id) values (?)", line.id());
}
```

**Kiểm chứng** — Gây lỗi ở bước con rồi ở bước cha trong hai lần chạy và so dữ liệu.

**Key Points**

- Savepoint
- Trạng thái JPA trong bộ nhớ

**Common Mistakes**

- Mặc định mọi JPA provider đều khôi phục cả object trong bộ nhớ theo savepoint. Trạng thái persistence context có thể lệch với dữ liệu JDBC đã rollback.

**Góc nhìn khi triển khai** — Bean cha có thể bắt lỗi dòng sau khi proxy con đã rollback tới savepoint.

**Follow-up Trigger** — Khi ứng viên đã giải thích được trạng thái JPA trong bộ nhớ, chuyển sang [Q8](#c18q8) để xét MANDATORY và SUPPORTS.

---

<a id="c18q8"></a>

### Q8. Propagation bổ sung

**Level** — Senior

**Liên kết với Q7** — Đã chọn được ranh giới, cần ngăn bên gọi phá vỡ hợp đồng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối MANDATORY và SUPPORTS với NEVER và NOT_SUPPORTED.

**Interviewer hỏi**

Khi nào buộc caller phải mở sẵn giao dịch? Giả sử job gọi thẳng hàm ghi sổ bắt buộc đi cùng giao dịch tạo đơn.

**Expected Answer**

MANDATORY từ chối lời gọi không có giao dịch, còn SUPPORTS tham gia khi có và có thể chạy ngoài giao dịch khi thiếu. Nếu khai báo MANDATORY đúng chỗ, Spring phát hiện thiếu transaction trước khi ghi.

**Giải thích chi tiết**

Em sẽ dùng MANDATORY cho bước bắt buộc tham gia, NEVER để cấm giao dịch hoặc NOT_SUPPORTED để tạm ngưng giao dịch hiện có nếu được hỗ trợ. Khi không có transaction, lời gọi qua proxy sẽ gặp IllegalTransactionStateException.

**Ví dụ thực hành**

```java
@Transactional(propagation = Propagation.MANDATORY)
public void appendEntry(Entry entry) {
    ledger.save(entry);
}
```

**Kiểm chứng** — Gọi qua proxy từ cả luồng có và không có transaction, kiểm tra ngoại lệ và số dòng đã ghi.

**Key Points**

- MANDATORY và SUPPORTS
- NEVER và NOT_SUPPORTED

**Common Mistakes**

- Đổi sang SUPPORTS để hết ngoại lệ. Khi gọi độc lập, các bước ghi có thể không còn cùng ranh giới nguyên tử.

**Góc nhìn khi triển khai** — NEVER làm điều ngược lại khi phát hiện giao dịch đang hoạt động.

**Follow-up Trigger** — Khi ứng viên đã giải thích được NEVER và NOT_SUPPORTED, đưa dữ kiện ở [Q9](#c18q9) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c18q9"></a>

### Q9. Ca thực tế · Ghi sổ, audit và hoàn tác từng phần

**Level** — Senior

**Liên kết với Q8** — Đưa NEVER và NOT_SUPPORTED vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Nhập 100 dòng cần loại dòng sai và lưu audit kể cả khi tệp thất bại.

**Vấn đề và bằng chứng** — Dòng 42 sai, caller bắt lỗi nhưng cuối cùng nhận UnexpectedRollbackException. Pool có 10 kết nối cho 10 worker.

**Ràng buộc** — Không được commit từng dòng hợp lệ trước quyết định cuối của tệp.

**Interviewer hỏi**

Em chọn propagation nào cho từng nhiệm vụ?

**Expected Answer**

Em kiểm tra ngoại lệ đã đi qua proxy nào và transaction nào bị đánh dấu. REQUIRED chia sẻ rollback-only. REQUIRES_NEW từng dòng làm mất khả năng rollback cả tệp và có thể khiến 10 worker cùng chờ kết nối mới.

**Giải thích chi tiết · Phương án và đánh đổi**

Có thể validate trước rồi ghi một lần hoặc dùng JDBC savepoint với manager hỗ trợ NESTED. Audit độc lập có thể ghi sau khi giao dịch chính đã kết thúc, chấp nhận cần cơ chế bền nếu sợ mất audit giữa hai bước.

**Key Points**

- Rollback tới savepoint khác commit độc lập.
- Tính cả kết nối mà transaction cha đang giữ.

**Common Mistakes**

- Giả định sai — bắt exception sẽ xóa rollback-only.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Cho dòng 42 lỗi, cho cả tệp lỗi ở bước cuối rồi chạy 10 worker đồng thời. So dữ liệu, audit và thời gian lấy connection.

## Conditional Follow-ups · C18

Đặt điểm rẽ tại [Q2](#c18q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Hai service có hai annotation thì chắc chắn có hai commit riêng không?”

  **Đáp án phản biện** — Khi cả hai là REQUIRED qua cùng manager, chúng tham gia cùng transaction bên ngoài nếu có. Gọi độc lập từ controller không có transaction có thể tạo hai commit. Sau đó quay lại [Q2](#c18q2).

- **Trả lời thiếu** — “Nếu caller dùng new Checkout thay cho bean inject thì transaction interceptor nào chạy?”

  **Ý cần bổ sung** — Trong cấu hình proxy thông thường, đối tượng tự tạo không được bọc. Các bean repository bên trong vẫn có thể tự mở transaction riêng.

- **Trả lời đúng** — “Vì sao annotation trên phương thức nội bộ không mở giao dịch mới?” Đối chiếu lời giải và ví dụ tại [Q3](#c18q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q9](#c18q9). Hỏi “Em chọn propagation nào cho từng nhiệm vụ?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C18

### Junior

- Giải thích được bốn tính chất ACID và bảo toàn tổng.
- Dự đoán hành vi của ví dụ tại [Q2](#c18q2) theo transaction interceptor.

### Middle

- Lập luận được về self-invocation và rollbackFor khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Đối chiếu dữ liệu sau IOException và RuntimeException trong hai lần chạy độc lập.

### Senior

- Dự đoán chính xác dữ liệu còn lại sau từng đường lỗi.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Cho dòng 42 lỗi, cho cả tệp lỗi ở bước cuối rồi chạy 10 worker đồng thời. So dữ liệu, audit và thời gian lấy connection.

### Red Flags

- Đổi phương thức trong thành public rồi vẫn gọi this. Đường đi của lời gọi không đổi.
- Vẫn cho rằng bắt exception sẽ xóa rollback-only sau khi xem dữ kiện trái chiều.

<a id="c19"></a>

## Interview Chain 19 · Giao dịch qua ranh giới mạng

**Mục tiêu** — Xác định snapshot, thời gian giữ khóa và trách nhiệm khi hai hệ thống lệch nhau.

**Kiến thức cần đánh giá** — Isolation · Timeout và readOnly · Điều kiện tại nơi ghi · Điều kiện áp dụng 2PC · Chuyển trạng thái nguyên tử.

**Độ khó** — Junior → Middle → Senior

---

<a id="c19q1"></a>

### Q1. Isolation

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối các hiện tượng đọc với snapshot theo câu lệnh.

**Interviewer hỏi**

Đọc bẩn, đọc không lặp lại và phantom khác nhau ở đâu? Trong PostgreSQL READ COMMITTED, A đếm ghế trống hai lần. B chèn thêm một ghế trống và commit giữa hai lần đếm. Vì sao cùng một transaction mà hai SELECT có thể cho kết quả khác nhau?

**Expected Answer**

Dirty read thấy dữ liệu chưa commit, non-repeatable read thấy cùng dòng thay đổi còn phantom làm tập dòng khớp điều kiện thay đổi. Lần sau có thể thấy thêm ghế vì mỗi câu lệnh có snapshot mới.

**Giải thích chi tiết**

Em sẽ chọn snapshot phù hợp cho báo cáo và dùng ràng buộc hoặc cập nhật có điều kiện cho quyết định ghi. Nếu ban đầu có 5 ghế và không ai thay đổi gì khác, A có thể đọc 5 rồi 6. Trong SQL nói chung, isolation mô tả mức độ một giao dịch quan sát thay đổi từ giao dịch khác. PostgreSQL xử lý READ UNCOMMITTED như READ COMMITTED và REPEATABLE READ dùng snapshot ngăn cả phantom, mạnh hơn mức tối thiểu của chuẩn ở điểm này.

**Ví dụ thực hành**

```sql
-- Phiên A
BEGIN ISOLATION LEVEL READ COMMITTED;
SELECT count(*) FROM seats WHERE available;
-- Phiên B chèn một ghế available = true rồi COMMIT
SELECT count(*) FROM seats WHERE available;
COMMIT;
```

**Kiểm chứng** — Mở hai phiên, đặt điểm chờ sau SELECT đầu rồi so READ COMMITTED với REPEATABLE READ.

**Key Points**

- Các hiện tượng đọc
- Snapshot theo câu lệnh

**Common Mistakes**

- Tin rằng chỉ cần cùng transaction là hai SELECT luôn giống nhau. Điều này còn tùy mức cô lập và database.

**Góc nhìn khi triển khai** — Với PostgreSQL REPEATABLE READ trong cùng kịch bản, A sẽ đọc 5 cả hai lần.

**Follow-up Trigger** — Khi ứng viên đã giải thích được snapshot theo câu lệnh, chuyển sang [Q2](#c19q2) để xét readOnly và timeout.

---

<a id="c19q2"></a>

### Q2. Timeout và readOnly

**Level** — Middle

**Liên kết với Q1** — Kéo dài snapshot qua mạng làm tăng thời gian chiếm tài nguyên.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối readOnly và timeout với hạn riêng của HTTP.

**Interviewer hỏi**

readOnly và timeout có bảo đảm giao dịch không ghi và dừng đúng giờ không? Giả sử service gọi HTTP chậm trong lúc đang giữ khóa ghi.

**Expected Answer**

readOnly là chỉ dẫn có thể được tối ưu hoặc thực thi tùy hạ tầng. Timeout của transaction phụ thuộc manager và tài nguyên tham gia. Kết nối và khóa có thể bị giữ trong suốt thời gian chờ mạng.

**Giải thích chi tiết**

Em sẽ tách I/O mạng khỏi đoạn giữ khóa, đặt hạn cho client và xác minh lại trạng thái khi ghi.

**Ví dụ thực hành**

```java
Quote quote = partner.quote(itemId); // client có timeout riêng
transactionTemplate.executeWithoutResult(tx -> {
    Item item = items.lockById(itemId);
    item.applyIfCurrent(quote);
});
```

**Kiểm chứng** — Giả lập downstream chậm, theo dõi thời gian giữ khóa và đối chiếu kết quả khi mất phản hồi.

**Key Points**

- ReadOnly và timeout
- Hạn riêng của HTTP

**Common Mistakes**

- Chỉ đặt timeout trên @Transactional. HTTP client có cơ chế timeout riêng và không tự tham gia rollback database.

**Góc nhìn khi triển khai** — Kiểm tra lại phiên bản và hạn của báo giá trong applyIfCurrent vì dữ liệu có thể đã đổi trong lúc gọi mạng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được hạn riêng của HTTP, chuyển sang [Q3](#c19q3) để xét điều kiện tại nơi ghi.

---

<a id="c19q3"></a>

### Q3. Điều kiện tại nơi ghi

**Level** — Middle

**Liên kết với Q2** — Rút ngắn giao dịch đòi hỏi bước ghi tự bảo vệ điều kiện tồn kho.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối điều kiện tại nơi ghi với tính nguyên tử nhiều dòng.

**Interviewer hỏi**

Mình đã đưa lời gọi HTTP ra ngoài transaction. Nếu hai bên cùng mua một món cuối thì khóa ở đâu?

**Expected Answer**

Em xác lập quyền giữ hàng tại database sở hữu tồn kho bằng một cập nhật có điều kiện. Cùng transaction đó ghi nhận mã giữ hàng.

**Giải thích chi tiết**

Sau commit mới cho bên ngoài thực hiện thanh toán, còn bước xác nhận dùng lại mã giữ. Một lệnh cập nhật trên dòng có SKU duy nhất giữ được điều kiện cục bộ nếu tất cả đường ghi cùng tuân thủ. Với giỏ nhiều SKU, phải cập nhật theo thứ tự ổn định và rollback cả giỏ nếu thiếu hàng.

**Ví dụ thực hành**

```sql
UPDATE stock SET available = available - :qty
WHERE sku = :sku AND :qty > 0 AND available >= :qty;
```

**Kiểm chứng** — Dùng hai phiên đặt cùng SKU rồi một giỏ có dòng thứ hai thất bại. Không được âm kho hoặc sót giữ hàng một phần.

**Key Points**

- Điều kiện tại nơi ghi
- Tính nguyên tử nhiều dòng

**Common Mistakes**

- Kiểm tra đủ hàng ở ứng dụng rồi trừ vô điều kiện.

**Góc nhìn khi triển khai** — Khóa trên một JVM không đủ cho nhiều instance.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tính nguyên tử nhiều dòng, chuyển sang [Q4](#c19q4) để xét điều kiện áp dụng 2PC.

---

<a id="c19q4"></a>

### Q4. Điều kiện áp dụng 2PC

**Level** — Middle

**Liên kết với Q3** — Giữ hàng cục bộ xong không bảo đảm thanh toán bên khác cũng commit.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối điều kiện áp dụng 2PC với hành động bù của saga.

**Interviewer hỏi**

Tồn kho và thanh toán có database riêng. Có thể bọc cả hai bằng một @Transactional không?

**Expected Answer**

Một transaction manager cục bộ không điều khiển commit của API thanh toán. Giao dịch phân tán nguyên tử cần các bên tham gia một giao thức phối hợp tương thích.

**Giải thích chi tiết**

Khi đối tác chỉ cung cấp HTTP, em thiết kế các bước local có trạng thái bền và thao tác bù. Với tài nguyên có hỗ trợ XA, 2PC có thể phối hợp prepare và commit nhưng làm tăng phụ thuộc điều phối và chi phí giữ tài nguyên.

**Ví dụ thực hành**

```text
RESERVED → PAYMENT_PENDING → PAID → CONFIRMED
                          → DECLINED → RELEASED
                          → UNKNOWN → RECONCILING
```

**Kiểm chứng** — Ngắt tiến trình sau mỗi commit cục bộ và chứng minh có thể tiếp tục từ trạng thái đã lưu.

**Key Points**

- Điều kiện áp dụng 2PC
- Hành động bù của saga

**Common Mistakes**

- Cho rằng annotation trên caller điều khiển được commit của đối tác.

**Góc nhìn khi triển khai** — Với saga, hệ thống có thể tạm thời lệch trạng thái và cần xử lý lỗi ngay cả ở bước bù.

**Follow-up Trigger** — Khi ứng viên đã giải thích được hành động bù của saga, chuyển sang [Q5](#c19q5) để xét chuyển trạng thái nguyên tử.

---

<a id="c19q5"></a>

### Q5. Chuyển trạng thái nguyên tử

**Level** — Senior

**Liên kết với Q4** — Trạng thái đang đối soát có thể được hai tiến trình cùng cập nhật.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chuyển trạng thái nguyên tử với phát sự kiện bền.

**Interviewer hỏi**

Khi callback và job đối soát cùng kết luận đã trả tiền, ai được xác nhận đơn?

**Expected Answer**

Em dùng chuyển trạng thái có điều kiện và ghi sự kiện bên trong cùng giao dịch. Hai nguồn cùng báo thành công thì chỉ bên giành được chuyển trạng thái mới tạo tác động tiếp theo.

**Giải thích chi tiết**

Trước khi đổi trạng thái cần đối chiếu mã giao dịch đối tác, số tiền và đơn vị tiền. Khi UPDATE không trúng dòng, phải đọc trạng thái để phân biệt sự kiện đã xử lý với xung đột như đơn đã hủy.

**Ví dụ thực hành**

```sql
WITH won AS (
  UPDATE orders SET state = 'PAID'
  WHERE id = :id AND state IN ('PENDING', 'UNKNOWN')
  RETURNING id
)
INSERT INTO outbox(order_id, kind) SELECT id, 'PAID' FROM won;
```

**Kiểm chứng** — Gửi callback trùng lúc job chạy rồi kiểm tra trạng thái đơn, số dòng outbox và việc xử lý lại ở consumer.

**Key Points**

- Chuyển trạng thái nguyên tử
- Phát sự kiện bền

**Common Mistakes**

- Đánh dấu đã xử lý trước khi lưu kết quả nghiệp vụ.

**Góc nhìn khi triển khai** — Outbox vẫn có thể được phát nhiều lần.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phát sự kiện bền, đưa dữ kiện ở [Q6](#c19q6) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c19q6"></a>

### Q6. Ca thực tế · Giao dịch qua ranh giới mạng

**Level** — Senior

**Liên kết với Q5** — Đưa phát sự kiện bền vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Checkout đã trừ tồn và gửi yêu cầu thanh toán.

**Vấn đề và bằng chứng** — HTTP timeout sau 2 giây, dashboard đối tác báo thành công giây thứ 3, callback tới muộn 40 giây.

**Ràng buộc** — Không có XA và có job hoàn tồn khi quá hạn. Không thể bán cùng hàng hai lần.

**Interviewer hỏi**

Em quyết định chờ, thử lại hay bù trên cơ sở nào?

**Expected Answer**

Em truy mã yêu cầu ở cả hai bên, kiểm tra giao dịch giữ hàng đã commit chưa và phân biệt chưa rõ kết quả với từ chối xác định. Nếu chưa có kết luận, giữ trạng thái đối soát và ngăn job tự ý giải phóng khi còn khả năng thu tiền.

**Giải thích chi tiết · Phương án và đánh đổi**

Hỏi trạng thái bằng mã ổn định hoặc nhận callback rồi chuyển trạng thái có điều kiện. Chờ lâu làm giảm lượng hàng bán được, còn bù quá sớm có thể đòi hoàn tiền. Cần giới hạn chờ và đường chuyển xử lý thủ công.

**Key Points**

- Timeout không xác nhận kết quả thanh toán.
- Phối hợp tiến trình bù với callback đến muộn.

**Common Mistakes**

- Giả định sai — timeout nghĩa là đối tác chưa thu tiền.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Đảo thứ tự callback, job kiểm tra và tiến trình trả hàng, đối chiếu số dư cuối và lịch sử chuyển trạng thái.

## Conditional Follow-ups · C19

Đặt điểm rẽ tại [Q2](#c19q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “HTTP client treo 30 giây, transaction timeout 2 giây có tự ngắt socket ở giây thứ hai không?”

  **Đáp án phản biện** — Không có bảo đảm đó. Resource manager có thể áp hạn cho câu SQL hoặc phát hiện hết hạn ở bước sau, còn HTTP client cần deadline riêng. Sau đó quay lại [Q2](#c19q2).

- **Trả lời thiếu** — “readOnly có ngăn được mọi UPDATE trong mọi database không?”

  **Ý cần bổ sung** — Không nên dựa vào đó như cơ chế phân quyền. Tùy manager và driver, nó có thể chỉ thay đổi flush mode hoặc được thực thi bởi database.

- **Trả lời đúng** — “Mình đã đưa lời gọi HTTP ra ngoài transaction. Nếu hai bên cùng mua một món cuối thì khóa ở đâu?” Đối chiếu lời giải và ví dụ tại [Q3](#c19q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q6](#c19q6). Hỏi “Em quyết định chờ, thử lại hay bù trên cơ sở nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C19

### Junior

- Giải thích được các hiện tượng đọc và snapshot theo câu lệnh.
- Dự đoán hành vi của ví dụ tại [Q2](#c19q2) theo readOnly và timeout.

### Middle

- Lập luận được về điều kiện tại nơi ghi và hành động bù của saga khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Ngắt tiến trình sau mỗi commit cục bộ và chứng minh có thể tiếp tục từ trạng thái đã lưu.

### Senior

- Xác định snapshot, thời gian giữ khóa và trách nhiệm khi hai hệ thống lệch nhau.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Đảo thứ tự callback, job kiểm tra và tiến trình trả hàng, đối chiếu số dư cuối và lịch sử chuyển trạng thái.

### Red Flags

- Kiểm tra đủ hàng ở ứng dụng rồi trừ vô điều kiện.
- Vẫn cho rằng timeout nghĩa là đối tác chưa thu tiền sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
