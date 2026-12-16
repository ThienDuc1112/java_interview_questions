# Spring Data JPA & Hibernate

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c15"></a>

## Interview Chain 15 · Sửa và xóa dòng đơn trong một giao dịch

**Mục tiêu** — Xác định đối tượng nào đang được theo dõi và bao giờ dữ liệu bền.

**Kiến thức cần đánh giá** — JPA và Hibernate · Persistence context · Dirty checking · save và merge · Entity lifecycle · Quan hệ hai chiều · Orphan removal · Flush và commit.

**Độ khó** — Junior → Middle → Senior

---

<a id="c15q1"></a>

### Q1. JPA và Hibernate

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối hợp đồng JPA và provider với tên trong JPQL và SQL.

**Interviewer hỏi**

Spring Data JPA, JPA và Hibernate liên hệ thế nào? Giả sử repository gọi truy vấn JPQL dùng tên bảng thay tên entity.

**Expected Answer**

JPA định nghĩa API và quy tắc ORM. Hibernate là một provider thực thi chúng còn Spring Data cung cấp abstraction repository. Provider có thể báo không nhận ra entity trong truy vấn.

**Giải thích chi tiết**

Em sẽ viết JPQL theo entity và thuộc tính, dùng native SQL khi cần đặc tính riêng của database. Native SQL tương ứng có thể dùng SELECT * FROM orders WHERE customer_id = ?. ORM ánh xạ đối tượng, thuộc tính và quan hệ sang bảng, cột và khóa. Để dùng native SQL trong Spring Data JPA, có thể khai báo @Query với nativeQuery = true rồi kiểm tra kiểu kết quả khớp projection.

**Ví dụ thực hành**

```java
@Entity(name = "Purchase")
@Table(name = "orders")
class Purchase {
    @Id Long id;
    @Column(name = "customer_id") Long customerId;
}
// JPQL
// select p from Purchase p where p.customerId = :id
```

**Kiểm chứng** — Chạy truy vấn trên entity có tên khác bảng và kiểm tra SQL sinh ra.

**Key Points**

- Hợp đồng JPA và provider
- Tên trong JPQL và SQL

**Common Mistakes**

- Đổi tên bảng vật lý cho giống mọi class. Tên thuộc tính và quan hệ trong mô hình vẫn có thể khác cột.

**Góc nhìn khi triển khai** — Hai lớp tên khác nhau giúp mô hình Java độc lập hơn với cách đặt tên trong bảng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tên trong JPQL và SQL, chuyển sang [Q2](#c15q2) để xét định danh theo context.

---

<a id="c15q2"></a>

### Q2. Persistence context

**Level** — Junior

**Liên kết với Q1** — Khi truy vấn đã trả entity, cần xác định lần tìm lại lấy đối tượng ở đâu.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối định danh theo context với cache cấp một.

**Interviewer hỏi**

Hai lần find cùng ID có trả hai đối tượng không? Đổi tên khách rồi find lại trong cùng transaction mà chưa clear. Nếu lần thứ hai thấy tên mới, điều đó có chứng minh database đã commit chưa?

**Expected Answer**

Trong cùng context, mỗi danh tính entity có một instance managed đại diện nhờ cache cấp một. Đối tượng thứ hai thường chính là instance đó nên thấy tên mới.

**Giải thích chi tiết**

Em sẽ đọc bằng context mới sau commit nếu cần xác minh dữ liệu bền.

**Ví dụ thực hành**

```java
Customer a = em.find(Customer.class, 7L);
a.setName("Mai");
Customer b = em.find(Customer.class, 7L);
assertSame(a, b);
assertEquals("Mai", b.getName());
```

**Kiểm chứng** — So tham chiếu trong cùng context rồi đọc lại bằng giao dịch độc lập.

**Key Points**

- Định danh theo context
- Cache cấp một

**Common Mistakes**

- Coi lần find sau là bằng chứng database đã commit. Kết quả có thể đến từ bộ nhớ mà không đọc database.

**Góc nhìn khi triển khai** — Giả sử khách 7 đã tồn tại. assertSame xác nhận cùng đối tượng Java, không chứng minh bất kỳ lệnh UPDATE nào đã chạy.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cache cấp một, chuyển sang [Q3](#c15q3) để xét dirty checking.

---

<a id="c15q3"></a>

### Q3. Dirty checking

**Level** — Middle

**Liên kết với Q2** — Hai biến cùng chỉ tới một bản managed, nên thay đổi có thể được theo dõi tự động.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối dirty checking với trạng thái sau clear.

**Interviewer hỏi**

Vì sao không gọi save mà dữ liệu vẫn thay đổi? Giả sử đổi email sau khi đã clear context.

**Expected Answer**

Hibernate có thể phát hiện thay đổi trên entity managed khi flush rồi sinh UPDATE trong transaction ghi. Đối tượng không còn được theo dõi nên thay đổi này không tự xuống database.

**Giải thích chi tiết**

Em sẽ tải bản managed trong giao dịch và sửa đúng trường được phép. Nếu email có thay đổi, Hibernate có thể ghi khi flush lúc commit.

**Ví dụ thực hành**

```java
@Transactional
public void changeEmail(long id, String email) {
    Customer c = em.find(Customer.class, id);
    if (c == null) throw new CustomerNotFound();
    c.changeEmail(email);
}
```

**Kiểm chứng** — So SQL khi sửa trước và sau detach rồi đọc lại bằng context mới.

**Key Points**

- Dirty checking
- Trạng thái sau clear

**Common Mistakes**

- Gọi flush nhiều lần trên context đã clear. Flush chỉ đồng bộ trạng thái đang được quản lý.

**Góc nhìn khi triển khai** — Gọi save thêm trên entity managed thường không cần cho cơ chế dirty checking này.

**Follow-up Trigger** — Khi ứng viên đã giải thích được trạng thái sau clear, chuyển sang [Q4](#c15q4) để xét nhận diện entity mới.

---

<a id="c15q4"></a>

### Q4. save và merge

**Level** — Middle

**Liên kết với Q3** — Khi rời context, điều cần làm rõ là save sẽ quản lý bản nào.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối nhận diện entity mới với giá trị trả về của merge.

**Interviewer hỏi**

Spring Data JPA chọn persist hay merge thế nào? Giả sử merge một đối tượng detached rồi sửa tiếp trên bản đầu vào.

**Expected Answer**

save dựa vào cơ chế nhận biết entity mới, thường xét version nullable hoặc ID, để gọi persist hoặc merge. Bản gốc vẫn detached nên sửa đổi sau merge có thể mất.

**Giải thích chi tiết**

Em sẽ tiếp tục thao tác với kết quả trả về trong transaction và định nghĩa isNew phù hợp cho ID tự gán.

**Ví dụ thực hành**

```java
Customer managed = em.merge(detached);
managed.changeEmail("new@example.org");
assertTrue(em.contains(managed));
assertFalse(em.contains(detached));
```

**Kiểm chứng** — So entityManager.contains của hai bản và kiểm tra dữ liệu sau commit.

**Key Points**

- Nhận diện entity mới
- Giá trị trả về của merge

**Common Mistakes**

- Bỏ qua giá trị trả về của save trong mọi trường hợp. merge trả về bản managed có thể khác tham chiếu truyền vào.

**Góc nhìn khi triển khai** — Giả sử detached thật sự đã rời context. merge sao chép trạng thái sang bản được quản lý nên thay đổi tiếp theo phải đặt ở managed.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giá trị trả về của merge, chuyển sang [Q5](#c15q5) để xét bốn trạng thái entity.

---

<a id="c15q5"></a>

### Q5. Entity lifecycle

**Level** — Middle

**Liên kết với Q4** — Bản gốc sau merge vẫn có thể detached, điều này ảnh hưởng cả thao tác xóa.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối bốn trạng thái entity với điều kiện gọi remove.

**Interviewer hỏi**

Có thể gọi remove trên entity đã detach không? Giả sử EntityManager.remove nhận một entity detached.

**Expected Answer**

Entity mới là transient, persist làm nó managed. Sau detach nó rời persistence context nên remove trực tiếp không hợp lệ theo JPA. Có thể gặp IllegalArgumentException hoặc lỗi khi đồng bộ giao dịch.

**Giải thích chi tiết**

Em sẽ tìm lại entity managed theo ID trong transaction, kiểm tra quyền rồi remove để chuyển sang removed. Sau remove, entity ở trạng thái removed. DELETE thường được đồng bộ khi flush. Trạng thái đúng là mới → managed qua persist, managed → detached qua detach hoặc clear, managed → removed qua remove. Sơ đồ nguồn đã rút gọn thiếu bước lấy lại bản managed trước khi xóa.

**Ví dụ thực hành**

```java
@Transactional
public void cancel(long id) {
    Purchase p = em.find(Purchase.class, id);
    if (p == null) throw new OrderNotFound();
    checkOwner(p);
    em.remove(p);
}
```

**Kiểm chứng** — Flush, clear rồi tìm theo ID và kiểm tra trường hợp bản ghi đã biến mất.

**Key Points**

- Bốn trạng thái entity
- Điều kiện gọi remove

**Common Mistakes**

- Persist lại bản ghi đã tồn tại. Provider có thể coi đây là thao tác tạo trùng.

**Góc nhìn khi triển khai** — Nếu transaction rollback thì dữ liệu trong bảng vẫn còn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được điều kiện gọi remove, chuyển sang [Q6](#c15q6) để xét owning side.

---

<a id="c15q6"></a>

### Q6. Quan hệ hai chiều

**Level** — Middle

**Liên kết với Q5** — Xóa một dòng đơn còn phải tính tới phía nào thực sự ghi khóa ngoại.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối owning side với đồng bộ hai phía.

**Interviewer hỏi**

Bên nào quyết định giá trị khóa ngoại trong cặp Order và Line? Giả sử chỉ thêm dòng vào Order.lines và không đặt Line.order.

**Expected Answer**

Ở mapping thông dụng Line.order với @ManyToOne là bên sở hữu còn Order.lines có mappedBy là bên ngược. Khóa ngoại có thể vẫn null hoặc gây lỗi ràng buộc.

**Giải thích chi tiết**

Em sẽ viết addLine và removeLine duy trì cả hai phía của quan hệ. mappedBy trỏ tới tên field order trong Line.

**Ví dụ thực hành**

```java
@OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
private List<Line> lines = new ArrayList<>();

void addLine(Line line) {
    lines.add(line);
    line.setOrder(this);
}
```

**Kiểm chứng** — Flush rồi clear và đọc lại khóa ngoại cùng danh sách dòng đơn.

**Key Points**

- Owning side
- Đồng bộ hai phía

**Common Mistakes**

- Bật cascade ALL để tự đồng bộ hai phía. Cascade lan truyền thao tác vòng đời chứ không tự gán tham chiếu Java còn thiếu.

**Góc nhìn khi triển khai** — Tham chiếu line.order là dữ liệu Hibernate dùng để ghi cột order_id.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đồng bộ hai phía, chuyển sang [Q7](#c15q7) để xét cascade thao tác.

---

<a id="c15q7"></a>

### Q7. Orphan removal

**Level** — Middle

**Liên kết với Q6** — Khi bỏ dòng khỏi quan hệ, cần quyết định vòng đời của bản ghi con.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối cascade thao tác với quyền sở hữu vòng đời.

**Interviewer hỏi**

Bỏ con khỏi collection có xóa dòng con không? Giả sử chỉ có cascade REMOVE và người dùng bỏ một dòng khỏi đơn vẫn tồn tại.

**Expected Answer**

orphanRemoval quản lý việc xóa con thuộc sở hữu riêng khi quan hệ bị cắt. Cascade REMOVE lan truyền khi xóa cha. Dòng con không mặc nhiên bị DELETE do cascade đó.

**Giải thích chi tiết**

Em sẽ dùng orphanRemoval cho dòng đơn phụ thuộc vòng đời và quản lý sản phẩm độc lập.

**Ví dụ thực hành**

```java
@OneToMany(mappedBy = "order", orphanRemoval = true)
private List<Line> lines = new ArrayList<>();

void removeLine(Line line) {
    if (lines.remove(line)) line.setOrder(null);
}
```

**Kiểm chứng** — Thử bỏ một dòng rồi xóa cả đơn, kiểm tra sản phẩm vẫn còn.

**Key Points**

- Cascade thao tác
- Quyền sở hữu vòng đời

**Common Mistakes**

- Bật xóa lan truyền cho cả sản phẩm nhiều đơn cùng tham chiếu. Xóa đơn có thể tác động đến dữ liệu dùng chung.

**Góc nhìn khi triển khai** — Với một dòng con managed đã tồn tại và thuộc riêng đơn này, Hibernate sẽ lên lịch xóa khi đồng bộ quan hệ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được quyền sở hữu vòng đời, chuyển sang [Q8](#c15q8) để xét đồng bộ SQL.

---

<a id="c15q8"></a>

### Q8. Flush và commit

**Level** — Senior

**Liên kết với Q7** — Lệnh xóa đã xuất hiện trong log SQL nhưng người dùng vẫn có thể gặp rollback.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối đồng bộ SQL với độ bền sau commit.

**Interviewer hỏi**

Khi nào SQL đã chạy mà giao dịch vẫn có thể thất bại? Giả sử saveAndFlush thành công rồi service ném RuntimeException gây rollback.

**Expected Answer**

Flush đẩy thay đổi xuống database trong giao dịch hiện tại, còn commit mới hoàn tất giao dịch thành công. Bản ghi vừa INSERT có thể không còn sau rollback.

**Giải thích chi tiết**

Em sẽ dùng hook sau commit cho việc có thể mất hoặc outbox cho sự kiện cần giao bền. Gọi qua proxy rồi bắt lỗi ở bên ngoài.

**Ví dụ thực hành**

```java
@Transactional
public void place(Purchase order) {
    orders.saveAndFlush(order);
    throw new IllegalStateException("Giả lập lỗi sau flush");
}
```

**Kiểm chứng** — Ép rollback sau flush rồi đọc bằng kết nối khác và kiểm tra thông báo.

**Key Points**

- Đồng bộ SQL
- Độ bền sau commit

**Common Mistakes**

- Gửi thông báo thành công ngay sau flush. Người nhận có thể thấy thông báo về dữ liệu chưa được xác nhận.

**Góc nhìn khi triển khai** — Một truy vấn độc lập sau đó phải không tìm thấy đơn vừa tạo, với giả định INSERT và rollback cùng tài nguyên giao dịch.

**Follow-up Trigger** — Khi ứng viên đã giải thích được độ bền sau commit, đưa dữ kiện ở [Q9](#c15q9) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c15q9"></a>

### Q9. Ca thực tế · Sửa và xóa dòng đơn trong một giao dịch

**Level** — Senior

**Liên kết với Q8** — Đưa độ bền sau commit vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Một đơn có ba dòng và người dùng xóa dòng thứ hai.

**Vấn đề và bằng chứng** — Giao diện chỉ còn hai dòng nhưng sau tải lại vẫn có ba. Log có UPDATE đơn và không có DELETE dòng.

**Ràng buộc** — DTO đi qua hai request và từng có lỗi do detached entity. Không được xóa sản phẩm dùng chung.

**Interviewer hỏi**

Em dựng lại vòng đời nào trước khi sửa cascade?

**Expected Answer**

Em kiểm tra transaction thứ hai có tìm đúng bản managed, collection nào bị sửa, phía sở hữu và SQL lúc flush. Nếu chỉ sửa DTO hoặc bản detached, bật orphanRemoval sẽ không tự áp thay đổi đó.

**Giải thích chi tiết · Phương án và đánh đổi**

Tải lại aggregate theo ID, đối chiếu quyền và version, gọi removeLine đồng bộ hai phía. Dùng orphanRemoval khi dòng thuộc riêng đơn. Lệnh DELETE trực tiếp nhanh nhưng có thể bỏ qua callback và để context cũ.

**Key Points**

- Kiểm tra đúng entity managed và phía ghi khóa ngoại.
- Bảo vệ dữ liệu dùng chung khi xóa con.

**Common Mistakes**

- Giả định sai — xóa trong danh sách Java luôn dẫn đến DELETE.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Sau commit đọc bằng context mới, kiểm tra còn đúng hai dòng và sản phẩm vẫn tồn tại. Lặp lại với rollback.

## Conditional Follow-ups · C15

Đặt điểm rẽ tại [Q2](#c15q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu hai lần find trả đúng cùng một đối tượng còn chưa flush, làm sao lần hai chứng minh đã commit?”

  **Đáp án phản biện** — Nó chỉ cho thấy trạng thái trong persistence context. Kiểm tra SQL và đọc từ giao dịch mới sau commit để chứng minh độ bền. Sau đó quay lại [Q2](#c15q2).

- **Trả lời thiếu** — “Dùng JPQL tìm theo tên thì cache cấp một có loại mọi SELECT không?”

  **Ý cần bổ sung** — Truy vấn theo điều kiện thường vẫn cần database để xác định tập kết quả. Danh tính entity trong context và cache kết quả truy vấn là hai việc khác nhau.

- **Trả lời đúng** — “Vì sao không gọi save mà dữ liệu vẫn thay đổi?” Đối chiếu lời giải và ví dụ tại [Q3](#c15q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q9](#c15q9). Hỏi “Em dựng lại vòng đời nào trước khi sửa cascade?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C15

### Junior

- Giải thích được hợp đồng JPA và provider và tên trong JPQL và SQL.
- Dự đoán hành vi của ví dụ tại [Q2](#c15q2) theo định danh theo context.

### Middle

- Lập luận được về dirty checking và giá trị trả về của merge khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. So entityManager.contains của hai bản và kiểm tra dữ liệu sau commit.

### Senior

- Xác định đối tượng nào đang được theo dõi và bao giờ dữ liệu bền.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Sau commit đọc bằng context mới, kiểm tra còn đúng hai dòng và sản phẩm vẫn tồn tại. Lặp lại với rollback.

### Red Flags

- Gọi flush nhiều lần trên context đã clear. Flush chỉ đồng bộ trạng thái đang được quản lý.
- Vẫn cho rằng xóa trong danh sách Java luôn dẫn đến DELETE sau khi xem dữ kiện trái chiều.

<a id="c16"></a>

## Interview Chain 16 · Màn hình tra cứu và xuất dữ liệu lớn

**Mục tiêu** — Điều khiển lượng dữ liệu đọc, số truy vấn và bộ nhớ của ORM.

**Kiến thức cần đánh giá** — Lazy và eager · N+1 query · Fetch join và phân trang · Criteria và Specification · Cache cấp hai · Batch processing.

**Độ khó** — Junior → Middle → Senior

---

<a id="c16q1"></a>

### Q1. Lazy và eager

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thời điểm nạp với session lúc serialize.

**Interviewer hỏi**

Tại sao serialize entity sau khi trả khỏi service có thể lỗi? Giả sử Jackson chạm collection chưa tải sau khi Hibernate session đã đóng.

**Expected Answer**

Lazy cho phép trì hoãn nạp quan hệ còn eager yêu cầu dữ liệu sẵn khi entity được trả về, không nhất thiết bằng một JOIN. Hibernate có thể ném LazyInitializationException ngay lúc ghi response.

**Giải thích chi tiết**

Em sẽ chọn DTO projection hoặc nạp quan hệ cần thiết và ánh xạ DTO trong transaction. Đọc tên khách trong giao dịch giúp DTO không giữ proxy lazy.

**Ví dụ thực hành**

```java
@Transactional(readOnly = true)
public OrderView view(long id) {
    Purchase p = orders.findById(id).orElseThrow();
    return new OrderView(p.getId(), p.getCustomer().getName());
}
```

**Kiểm chứng** — Đóng context trước khi serialize DTO rồi đếm số SQL phát sinh.

**Key Points**

- Thời điểm nạp
- Session lúc serialize

**Common Mistakes**

- Đổi toàn bộ quan hệ thành eager. Màn hình nhỏ cũng có thể tải đồ thị dữ liệu lớn và phát sinh truy vấn phụ.

**Góc nhìn khi triển khai** — Khi chuyển từ một đơn sang danh sách phải xem lại số truy vấn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được session lúc serialize, chuyển sang [Q2](#c16q2) để xét mẫu N+1.

---

<a id="c16q2"></a>

### Q2. N+1 query

**Level** — Middle

**Liên kết với Q1** — Đưa bước ánh xạ vào transaction tránh lỗi lazy nhưng có thể tăng số lượt đọc.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối mẫu N+1 với kế hoạch fetch.

**Interviewer hỏi**

Vì sao lấy 50 đơn hàng lại chạy 51 truy vấn? Giả sử 50 đơn tham chiếu 50 khách khác nhau, không batch hay cache sẵn và đều đọc tên khách.

**Expected Answer**

Một truy vấn lấy danh sách cha rồi mỗi lần chạm một quan hệ chưa tải có thể sinh thêm một SELECT. Có thể có một truy vấn đơn và 50 truy vấn khách.

**Giải thích chi tiết**

Em sẽ dùng join fetch quan hệ to-one hoặc projection chỉ lấy tên cần hiển thị. Một JOIN lấy cả khách cho các đơn phù hợp.

**Ví dụ thực hành**

```java
@Query("select p from Purchase p join fetch p.customer where p.status = :s")
List<Purchase> byStatus(@Param("s") Status status);
```

**Kiểm chứng** — Đếm SQL ở trang 5 và 50 đơn, giữ nguyên số khách khác nhau tương ứng.

**Key Points**

- Mẫu N+1
- Kế hoạch fetch

**Common Mistakes**

- Chỉ thêm index vào khóa ngoại. Từng truy vấn có thể nhanh hơn nhưng vẫn còn chi phí 50 lượt đi về.

**Góc nhìn khi triển khai** — Nếu quan hệ có thể null và vẫn cần giữ đơn không có khách, dùng left join fetch.

**Follow-up Trigger** — Khi ứng viên đã giải thích được kế hoạch fetch, chuyển sang [Q3](#c16q3) để xét số dòng SQL.

---

<a id="c16q3"></a>

### Q3. Fetch join và phân trang

**Level** — Middle

**Liên kết với Q2** — Join fetch cho một khách không có cùng chi phí với join nhiều dòng con.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối số dòng SQL với thứ tự phân trang cha.

**Interviewer hỏi**

Vì sao phân trang kèm collection fetch join dễ tốn bộ nhớ? Giả sử lấy 20 đơn có hàng trăm dòng con mỗi đơn.

**Expected Answer**

Một cha sinh nhiều dòng SQL nên giới hạn dòng không tương ứng số cha cần lấy. Hibernate có thể phải phân trang trong bộ nhớ hoặc báo lỗi tùy cấu hình.

**Giải thích chi tiết**

Em sẽ lấy trang ID cha theo thứ tự ổn định rồi truy vấn chi tiết theo ID và khôi phục thứ tự. fetchLines là truy vấn left join fetch theo danh sách ID. IN không hứa giữ thứ tự.

**Ví dụ thực hành**

```java
List<Long> ids = orders.pageIds(pageable);
if (ids.isEmpty()) return List.of();
Map<Long, Purchase> byId = orders.fetchLines(ids).stream()
    .collect(Collectors.toMap(Purchase::getId, p -> p, (a, b) -> a));
return ids.stream().map(byId::get).filter(Objects::nonNull).toList();
```

**Kiểm chứng** — So số cha, số con đầy đủ và số dòng đọc khi kích thước collection tăng.

**Key Points**

- Số dòng SQL
- Thứ tự phân trang cha

**Common Mistakes**

- Chỉ thêm DISTINCT vào truy vấn. Loại trùng entity không loại được chi phí truyền và xử lý các dòng con.

**Góc nhìn khi triển khai** — Dữ liệu có thể thay đổi giữa hai truy vấn nên ở đây chấp nhận bỏ qua đơn đã biến mất.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thứ tự phân trang cha, chuyển sang [Q4](#c16q4) để xét predicate động.

---

<a id="c16q4"></a>

### Q4. Criteria và Specification

**Level** — Middle

**Liên kết với Q3** — Bước lấy ID trang phải dùng đúng tập bộ lọc và tenant.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối predicate động với điều kiện bắt buộc.

**Interviewer hỏi**

Thiết kế truy vấn có nhiều bộ lọc tùy chọn thế nào? Giả sử người dùng bỏ trống cả trạng thái lẫn ngày bắt đầu.

**Expected Answer**

Criteria API dựng truy vấn từ biểu thức còn Specification cho phép ghép các điều kiện dùng lại trong repository. Chỉ các điều kiện bắt buộc như phạm vi tenant cần được giữ.

**Giải thích chi tiết**

Em sẽ ghép predicate cho bộ lọc có giá trị và luôn thêm ràng buộc phạm vi dữ liệu.

**Ví dụ thực hành**

```java
Specification<Purchase> spec = (root, query, cb) ->
    cb.equal(root.get("tenantId"), tenantId);
if (status != null) {
    spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
}
return orders.findAll(spec, pageable);
```

**Kiểm chứng** — Thử không lọc, từng bộ lọc và kết hợp nhiều điều kiện trên hai tenant.

**Key Points**

- Predicate động
- Điều kiện bắt buộc

**Common Mistakes**

- Nối giá trị đầu vào vào chuỗi JPQL. Cách này dễ sai kiểu, sai dấu nháy và khó quản lý điều kiện.

**Góc nhìn khi triển khai** — Repository cần triển khai `JpaSpecificationExecutor<Purchase>`. tenantId lấy từ ngữ cảnh xác thực và luôn xuất hiện dù status trống.

**Follow-up Trigger** — Khi ứng viên đã giải thích được điều kiện bắt buộc, chuyển sang [Q5](#c16q5) để xét phạm vi cache.

---

<a id="c16q5"></a>

### Q5. Cache cấp hai

**Level** — Middle

**Liên kết với Q4** — Dù bộ lọc đúng, dữ liệu cũ có thể đến từ vùng nhớ dùng chung.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phạm vi cache với evict sau ghi ngoài ORM.

**Interviewer hỏi**

Cache cấp hai khác persistence context ở đâu? Giả sử một script SQL ngoài ứng dụng cập nhật danh mục đang cache.

**Expected Answer**

Cache cấp một gắn với từng context, còn cache cấp hai khi bật có thể chia sẻ dữ liệu entity giữa nhiều context của cùng factory. Context mới vẫn có thể nhận dữ liệu cũ từ cache cấp hai.

**Giải thích chi tiết**

Em sẽ chọn cache cho dữ liệu ít đổi và lên kế hoạch evict khi có cập nhật ngoài ORM. clear tách mọi entity trong context nên cần xử lý thay đổi đang chờ trước.

**Ví dụ thực hành**

```java
em.clear();
em.getEntityManagerFactory().getCache().evict(Product.class, id);
Product fresh = em.find(Product.class, id);
```

**Kiểm chứng** — Đọc từ hai context trước và sau SQL trực tiếp rồi lặp lại sau khi evict.

**Key Points**

- Phạm vi cache
- Evict sau ghi ngoài ORM

**Common Mistakes**

- Chỉ gọi clear trên EntityManager. Thao tác này chỉ dọn context hiện tại.

**Góc nhìn khi triển khai** — Muốn thấy commit bên ngoài còn phải xét mức cô lập của transaction hiện tại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được evict sau ghi ngoài ORM, chuyển sang [Q6](#c16q6) để xét batch JDBC.

---

<a id="c16q6"></a>

### Q6. Batch processing

**Level** — Senior

**Liên kết với Q5** — Giới hạn cache dùng chung chưa giải quyết các bản managed tích lũy trong một job.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối batch JDBC với flush và clear theo lô.

**Interviewer hỏi**

Vì sao import lớn làm heap tăng dù đã bật JDBC batching? Một đợt nhập có một triệu bản ghi. Có thể gọi clear sau mỗi 100 dòng rồi chỉ flush một lần ở cuối không?

**Expected Answer**

Batching gom lệnh gửi database nhưng persistence context vẫn có thể giữ tất cả entity managed. Chi phí giữ trạng thái và dirty checking có thể tăng theo số dòng.

**Giải thích chi tiết**

Em sẽ ghi theo lô, flush trước clear và xác định ranh giới commit theo yêu cầu khôi phục. Đây là cách giới hạn số entity managed. Muốn giảm lượt gửi JDBC, còn cần cấu hình batch size và chiến lược ID tương thích.

**Ví dụ thực hành**

```java
int n = 0;
for (Row row : rows) {
    em.persist(toEntity(row));
    if (++n % 100 == 0) { em.flush(); em.clear(); }
}
em.flush();
em.clear();
```

**Kiểm chứng** — Theo dõi heap sau từng lô và đối chiếu số dòng sau lỗi ở giữa đợt nhập.

**Key Points**

- Batch JDBC
- Flush và clear theo lô

**Common Mistakes**

- Chỉ gọi clear trước khi flush. Thay đổi chưa đồng bộ có thể bị bỏ mất.

**Góc nhìn khi triển khai** — Nguồn rows cũng nên được đọc tuần tự.

**Follow-up Trigger** — Khi ứng viên đã giải thích được flush và clear theo lô, đưa dữ kiện ở [Q7](#c16q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c16q7"></a>

### Q7. Ca thực tế · Màn hình tra cứu và xuất dữ liệu lớn

**Level** — Senior

**Liên kết với Q6** — Đưa flush và clear theo lô vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Trang 50 đơn cần đầy đủ dòng hàng và tên khách.

**Vấn đề và bằng chứng** — Có 101 truy vấn mỗi trang. Thử join chung còn 1 truy vấn nhưng đọc 80.000 dòng và heap tăng 300 MiB.

**Ràng buộc** — Ngân sách p95 là 250 ms. Số dòng con mỗi đơn khác nhau rất lớn.

**Interviewer hỏi**

Em chọn fetch plan theo tiêu chí nào?

**Expected Answer**

Em phân nhóm SQL lặp để biết quan hệ nào sinh truy vấn, đếm số cha phân biệt và kích thước đồ thị. Một truy vấn vẫn có thể nhân dòng khi ghép nhiều collection. Em kiểm tra cả serialization và bộ nhớ giữ bởi context.

**Giải thích chi tiết · Phương án và đánh đổi**

Phân trang ID rồi tải theo lô các quan hệ cần thiết, ghép đúng thứ tự trang. Nếu màn hình chỉ cần tổng, projection rẻ hơn nhưng không đủ chi tiết. Có thể tách trang chi tiết riêng nếu cho phép đổi hợp đồng.

**Key Points**

- Theo dõi số dòng trả về bên cạnh số statement.
- Đo cùng phân bố quan hệ và kích thước trang.

**Common Mistakes**

- Giả định sai — ít truy vấn hơn luôn nhanh hơn.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — So số cha, số dòng con, lượt SQL, byte truyền, heap và p95 trên cùng phân bố dữ liệu.

## Conditional Follow-ups · C16

Đặt điểm rẽ tại [Q2](#c16q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu 50 đơn cùng một khách thì chắc chắn phải phát sinh 51 SELECT không?”

  **Đáp án phản biện** — Không. Trong một context thông thường, sau khi khách đã được nạp, nhiều đơn có thể dùng lại cùng entity. Còn phải xét batch, cache và fetch plan. Sau đó quay lại [Q2](#c16q2).

- **Trả lời thiếu** — “Đổi toàn bộ thành EAGER có bảo đảm đúng một JOIN không?”

  **Ý cần bổ sung** — EAGER đặt yêu cầu về thời điểm có dữ liệu, không bắt buộc một hình dạng SQL cụ thể. Cần đo số statement.

- **Trả lời đúng** — “Vì sao phân trang kèm collection fetch join dễ tốn bộ nhớ?” Đối chiếu lời giải và ví dụ tại [Q3](#c16q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c16q7). Hỏi “Em chọn fetch plan theo tiêu chí nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C16

### Junior

- Giải thích được thời điểm nạp và session lúc serialize.
- Dự đoán hành vi của ví dụ tại [Q2](#c16q2) theo mẫu N+1.

### Middle

- Lập luận được về số dòng SQL và điều kiện bắt buộc khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Thử không lọc, từng bộ lọc và kết hợp nhiều điều kiện trên hai tenant.

### Senior

- Điều khiển lượng dữ liệu đọc, số truy vấn và bộ nhớ của ORM.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. So số cha, số dòng con, lượt SQL, byte truyền, heap và p95 trên cùng phân bố dữ liệu.

### Red Flags

- Chỉ thêm DISTINCT vào truy vấn. Loại trùng entity không loại được chi phí truyền và xử lý các dòng con.
- Vẫn cho rằng ít truy vấn hơn luôn nhanh hơn sau khi xem dữ kiện trái chiều.

<a id="c17"></a>

## Interview Chain 17 · Hai người giữ chiếc ghế cuối

**Mục tiêu** — So sánh các chiến lược tranh chấp và xử lý xung đột khi ghi.

**Kiến thức cần đánh giá** — Optimistic locking · Pessimistic locking · UPDATE có điều kiện · Lỗi đã rollback · Định danh lượt giữ.

**Độ khó** — Junior → Middle → Senior

---

<a id="c17q1"></a>

### Q1. Optimistic locking

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phiên bản mong đợi với số dòng cập nhật.

**Interviewer hỏi**

@Version ngăn mất cập nhật bằng cách nào? Giả sử hai người cùng sửa phiên bản 3 và người thứ nhất commit trước.

**Expected Answer**

UPDATE kèm phiên bản đã đọc nên chỉ thành công nếu không có ai đổi bản ghi từ lúc đó. Lần ghi còn lại có thể gặp OptimisticLockException lúc flush hoặc commit.

**Giải thích chi tiết**

Em sẽ trả xung đột kèm dữ liệu mới để hợp nhất hoặc đọc lại và tính lại thao tác an toàn. Về ý tưởng, SQL có điều kiện WHERE id = ? AND version = 3 và tăng version khi ghi. Khi cạnh tranh hiếm, optimistic locking tránh giữ khóa trong lúc người dùng suy nghĩ. Khi xung đột liên tục, tính lại nhiều lần có thể tốn hơn chờ một đoạn khóa ngắn.

**Ví dụ thực hành**

```java
@Entity
class Seat {
    @Id Long id;
    @Version Long version;
    String owner;
}
```

**Kiểm chứng** — Dùng hai EntityManager đọc cùng phiên bản rồi lần lượt commit.

**Key Points**

- Phiên bản mong đợi
- Số dòng cập nhật

**Common Mistakes**

- Tự động ghi đè bằng toàn bộ form cũ. Những trường người khác vừa đổi có thể bị mất.

**Góc nhìn khi triển khai** — Nếu số dòng cập nhật là 0 thì không được báo lưu thành công.

**Follow-up Trigger** — Khi ứng viên đã giải thích được số dòng cập nhật, chuyển sang [Q2](#c17q2) để xét khóa trước khi sửa.

---

<a id="c17q2"></a>

### Q2. Pessimistic locking

**Level** — Middle

**Liên kết với Q1** — Tỷ lệ xung đột cao khiến chi phí tính lại trở nên đáng kể.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khóa trước khi sửa với thời gian giữ khóa.

**Interviewer hỏi**

Khi nào em khóa bản ghi ngay từ lúc đọc? Giả sử hai giao dịch cùng xin khóa ghi cho ghế cuối.

**Expected Answer**

Với tranh chấp cao và vùng xử lý ngắn, PESSIMISTIC_WRITE có thể tuần tự hóa các bên cần cập nhật cùng dòng. Bên sau thường phải chờ hoặc gặp lỗi theo chính sách chờ khóa.

**Giải thích chi tiết**

Em sẽ ghi trạng thái giữ chỗ có hạn trong transaction ngắn và khóa lại khi xác nhận.

**Ví dụ thực hành**

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select s from Seat s where s.id = :id")
Optional<Seat> lockSeat(@Param("id") long id);
```

**Kiểm chứng** — Chạy hai người đặt cùng ghế và kiểm tra chỉ một lượt giữ hợp lệ tại một thời điểm.

**Key Points**

- Khóa trước khi sửa
- Thời gian giữ khóa

**Common Mistakes**

- Giữ khóa trong lúc đợi khách nhập mã xác nhận. Các yêu cầu khác có thể kẹt hàng phút và làm cạn pool.

**Góc nhìn khi triển khai** — Service gọi phương thức trong transaction ghi, kiểm tra lại trạng thái ghế sau khi lấy khóa rồi cập nhật trước khi commit.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thời gian giữ khóa, chuyển sang [Q3](#c17q3) để xét UPDATE có điều kiện.

---

<a id="c17q3"></a>

### Q3. UPDATE có điều kiện

**Level** — Middle

**Liên kết với Q2** — Vùng khóa chỉ còn một điều kiện và một phép ghi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối UPDATE có điều kiện với độ mới của persistence context.

**Interviewer hỏi**

Nếu chỉ có một phép giữ ghế, có cách nào tránh đọc rồi mới ghi không?

**Expected Answer**

Em đưa điều kiện còn trống thẳng vào UPDATE. Hai bên cùng gửi yêu cầu thì database chịu trách nhiệm đồng bộ thay đổi trên dòng.

**Giải thích chi tiết**

Ứng dụng chỉ công nhận thành công sau khi đúng một dòng thay đổi và transaction đã commit. Ở PostgreSQL READ COMMITTED, bên chờ sẽ đánh giá lại điều kiện trên dòng vừa được cập nhật nếu bên trước commit. Kết quả rỗng có thể do ID không tồn tại hoặc ghế đã có chủ.

**Ví dụ thực hành**

```sql
UPDATE seat SET owner_id = :user_id, version = version + 1
WHERE id = :id AND owner_id IS NULL
RETURNING id, version;
```

**Kiểm chứng** — Cho hai kết nối giữ cùng ID rồi kiểm tra số người thắng sau commit, cả khi bên thứ nhất rollback.

**Key Points**

- UPDATE có điều kiện
- Độ mới của persistence context

**Common Mistakes**

- Coi không cập nhật được dòng nào luôn có nghĩa ghế đã bán.

**Góc nhìn khi triển khai** — Native UPDATE cũng có thể khiến entity đang managed bị cũ, cần bố trí flush và refresh phù hợp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được độ mới của persistence context, chuyển sang [Q4](#c17q4) để xét lỗi đã rollback.

---

<a id="c17q4"></a>

### Q4. Lỗi đã rollback

**Level** — Middle

**Liên kết với Q3** — Kết quả của câu SQL và kết quả cuối của transaction có thể khác nhau.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối lỗi đã rollback với kết quả commit chưa rõ.

**Interviewer hỏi**

UPDATE trả về một dòng nhưng ứng dụng bị lỗi commit. Có nên báo khách đã giữ ghế không?

**Expected Answer**

Em chỉ xác nhận sau khi biết kết quả cuối. Nếu PostgreSQL báo serialization failure thì giao dịch đó phải chạy lại từ đầu khi đủ điều kiện.

**Giải thích chi tiết**

Nếu mất kết nối ngay lúc commit thì kết quả chưa rõ, nên tra cứu theo mã yêu cầu trước khi quyết định thử lại. Cần lưu bản ghi yêu cầu và thay đổi ghế cùng giao dịch, đặt unique cho cặp khóa tra cứu. Đọc từ replica chậm ngay sau sự cố có thể khiến hệ thống tưởng chưa có đơn.

**Ví dụ thực hành**

```sql
SELECT seat_id, state FROM reservations
WHERE customer_id = :customer AND request_id = :request;
```

**Kiểm chứng** — Giả lập mất phản hồi sau commit và so với lỗi rollback xác định. Cả hai luồng chỉ được có một lượt giữ hợp lệ.

**Key Points**

- Lỗi đã rollback
- Kết quả commit chưa rõ

**Common Mistakes**

- Thử lại với mã yêu cầu mới khi chưa biết kết quả cũ.

**Góc nhìn khi triển khai** — Em dùng nguồn đọc đáp ứng yêu cầu nhất quán và giữ nguyên khóa khi thử lại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được kết quả commit chưa rõ, chuyển sang [Q5](#c17q5) để xét định danh lượt giữ.

---

<a id="c17q5"></a>

### Q5. Định danh lượt giữ

**Level** — Senior

**Liên kết với Q4** — Có mã để đối soát rồi, giờ còn phải giới hạn hiệu lực của lượt giữ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối định danh lượt giữ với mốc thời gian kiểm tra.

**Interviewer hỏi**

Người giữ chỗ đã hết hạn nhưng callback thanh toán mới đến. Làm sao bảo vệ người đặt sau?

**Expected Answer**

Mỗi lượt giữ có mã riêng và thời hạn theo cùng nguồn thời gian. Khi xác nhận phải kiểm tra mã, trạng thái lẫn thời hạn ngay trong thao tác ghi.

**Giải thích chi tiết**

Callback đến sau không tự động có quyền trên ghế đã được cấp lại. Ví dụ PostgreSQL chọn mốc bắt đầu câu lệnh. Nếu chính sách yêu cầu thời điểm lấy được khóa, em khóa dòng trước rồi kiểm tra giờ thực trong lệnh tiếp theo.

**Ví dụ thực hành**

```sql
UPDATE seat SET state = 'SOLD', version = version + 1
WHERE id = :id AND state = 'HELD' AND hold_id = :hold
  AND expires_at > statement_timestamp() RETURNING id;
```

**Kiểm chứng** — Thử callback lặp, callback sau khi đổi chủ và một lệnh phải đợi khóa qua thời điểm hết hạn.

**Key Points**

- Định danh lượt giữ
- Mốc thời gian kiểm tra

**Common Mistakes**

- Xác nhận theo mỗi ID ghế khi chủ giữ đã đổi.

**Góc nhìn khi triển khai** — Khi không cập nhật được, tra lịch sử để phân biệt callback lặp với việc đã thu tiền cho lượt giữ hết hạn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được mốc thời gian kiểm tra, đưa dữ kiện ở [Q6](#c17q6) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c17q6"></a>

### Q6. Ca thực tế · Hai người giữ chiếc ghế cuối

**Level** — Senior

**Liên kết với Q5** — Đưa mốc thời gian kiểm tra vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Hệ thống giữ ghế trong 5 phút, mỗi lượt có mã riêng.

**Vấn đề và bằng chứng** — A đã trả tiền nhưng phản hồi chậm 7 phút. B vừa giữ cùng ghế, lịch sử có hai callback cho A.

**Ràng buộc** — Không được thu tiền hai lần và không được âm thầm hủy ghế của B.

**Interviewer hỏi**

Em xác định ai có quyền nhận ghế và xử lý A ra sao?

**Expected Answer**

Em tra lịch sử theo hold ID, thời điểm xác nhận và trạng thái phía thanh toán. Phải phân biệt callback lặp của một khoản thu với hai khoản thu thật. Không thể chỉ dựa vào thời điểm nhận HTTP.

**Giải thích chi tiết · Phương án và đánh đổi**

Bảo vệ chuyển trạng thái bằng mã giữ và thời hạn theo chính sách. Nếu lượt A đã hết hiệu lực thì đối soát để đổi ghế hoặc hoàn theo quy trình có mã chống lặp. Kéo dài thời gian giữ giảm tranh chấp nhưng giảm số ghế sẵn có.

**Key Points**

- Định danh quyền giữ ghế độc lập với ID ghế.
- Đối chiếu khoản thu thật trước khi hoàn.

**Common Mistakes**

- Giả định sai — callback đến cuối luôn được ưu tiên.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Phát hai callback A đảo thứ tự quanh lúc B giữ ghế. So chủ sở hữu, sổ tiền và số yêu cầu bù.

## Conditional Follow-ups · C17

Đặt điểm rẽ tại [Q2](#c17q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu lấy khóa ghi rồi trả entity ra khỏi transaction để chờ khách xác nhận, ai còn giữ khóa sau commit?”

  **Đáp án phản biện** — Khóa theo transaction đã được giải phóng. Muốn giữ quyền qua nhiều request phải ghi trạng thái giữ chỗ có thời hạn. Sau đó quay lại [Q2](#c17q2).

- **Trả lời thiếu** — “Nếu hai giao dịch xin cùng khóa thì bên thứ hai có luôn đợi mãi không?”

  **Ý cần bổ sung** — Không. Có thể chờ, hết hạn, bị hủy hoặc nhận lỗi không chờ tùy database và tùy chính sách khóa.

- **Trả lời đúng** — “Nếu chỉ có một phép giữ ghế, có cách nào tránh đọc rồi mới ghi không?” Đối chiếu lời giải và ví dụ tại [Q3](#c17q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q6](#c17q6). Hỏi “Em xác định ai có quyền nhận ghế và xử lý A ra sao?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C17

### Junior

- Giải thích được phiên bản mong đợi và số dòng cập nhật.
- Dự đoán hành vi của ví dụ tại [Q2](#c17q2) theo khóa trước khi sửa.

### Middle

- Lập luận được về UPDATE có điều kiện và kết quả commit chưa rõ khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Giả lập mất phản hồi sau commit và so với lỗi rollback xác định. Cả hai luồng chỉ được có một lượt giữ hợp lệ.

### Senior

- So sánh các chiến lược tranh chấp và xử lý xung đột khi ghi.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Phát hai callback A đảo thứ tự quanh lúc B giữ ghế. So chủ sở hữu, sổ tiền và số yêu cầu bù.

### Red Flags

- Coi không cập nhật được dòng nào luôn có nghĩa ghế đã bán.
- Vẫn cho rằng callback đến cuối luôn được ưu tiên sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
