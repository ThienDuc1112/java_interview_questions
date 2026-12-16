# Testing trong Spring Boot

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c24"></a>

## Interview Chain 24 · Test xanh nhưng đơn hàng không hoàn tất

**Mục tiêu** — Chọn phạm vi test đủ để nhìn thấy từng loại lỗi.

**Kiến thức cần đánh giá** — Kiểm thử thuần nghiệp vụ · Mock và spy · Phạm vi web slice · Hệ quản trị thật · Giao dịch do test quản lý · Tín hiệu hoàn tất.

**Độ khó** — Junior → Middle → Senior

---

<a id="c24q1"></a>

### Q1. Kiểm thử thuần nghiệp vụ

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối kiểm thử thuần nghiệp vụ với giá trị sát ngưỡng.

**Interviewer hỏi**

Test tính phí có cần khởi động Spring Boot không?

**Expected Answer**

Nếu chỉ kiểm tra quy tắc miễn phí giao hàng, em dùng unit test JUnit 5 và tạo đối tượng trực tiếp. Em viết các giá trị sát ngưỡng vì lỗi so sánh lớn hơn với lớn hơn hoặc bằng rất dễ bị bỏ sót.

**Giải thích chi tiết**

Quy tắc ví dụ là miễn phí từ 500.000 đồng. Unit test cô lập quy tắc. Integration test xác minh nhiều thành phần ghép đúng, ví dụ từ controller tới service và database. Chi phí khởi động cao hơn nên em dành nó cho những điều một đối tượng đơn không thể chứng minh.

**Ví dụ thực hành**

```java
@ParameterizedTest
@CsvSource({"499999,30000", "500000,0", "500001,0"})
void shippingFee(long subtotal, long expected) {
    var policy = new ShippingPolicy();
    assertEquals(expected, policy.fee(subtotal));
}
```

**Kiểm chứng** — Đổi thử điều kiện >= thành >. Ca đúng 500.000 phải thất bại.

**Key Points**

- Kiểm thử thuần nghiệp vụ
- Giá trị sát ngưỡng

**Common Mistakes**

- Chỉ dùng hai giá trị cách xa ngưỡng miễn phí.

**Góc nhìn khi triển khai** — Nếu mức phí đến từ cấu hình hoặc địa chỉ trong database, em bổ sung integration test riêng để xác minh dữ liệu thật được truyền đúng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giá trị sát ngưỡng, chuyển sang [Q2](#c24q2) để xét mock và spy.

---

<a id="c24q2"></a>

### Q2. Mock và spy

**Level** — Middle

**Liên kết với Q1** — Quy tắc có thêm dependency, cần quyết định hành vi nào là thật.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối mock và spy với thời điểm gọi phương thức thật.

**Interviewer hỏi**

Mock và spy khác nhau ở đâu khi cấu hình Mockito?

**Expected Answer**

Mock thường trả giá trị mặc định cho hành vi chưa cấu hình. Spy bọc hành vi thật, nên gọi phương thức lúc khai báo stub có thể chạy code thật.

**Giải thích chi tiết**

Em hạn chế spy khi có thể tách dependency rõ ràng. Nếu dùng when(list.get(0)) trên danh sách rỗng thì get chạy trước khi Mockito kịp đặt kết quả và có thể ném lỗi.

**Ví dụ thực hành**

```java
List<String> list = spy(new ArrayList<>());
doReturn("A").when(list).get(0);
assertEquals("A", list.get(0));
assertTrue(list.isEmpty());
```

**Kiểm chứng** — Chạy lại với mock rồi thêm phần tử thật để quan sát sự khác biệt ở size và get.

**Key Points**

- Mock và spy
- Thời điểm gọi phương thức thật

**Common Mistakes**

- Stub spy bằng cách gọi phương thức đang có side effect.

**Góc nhìn khi triển khai** — Việc vừa get được A vừa isEmpty cũng cho thấy spy có thể tạo trạng thái phi thực tế.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thời điểm gọi phương thức thật, chuyển sang [Q3](#c24q3) để xét phạm vi web slice.

---

<a id="c24q3"></a>

### Q3. Phạm vi web slice

**Level** — Middle

**Liên kết với Q2** — Mock tách được service nhưng chưa xác nhận đường vào HTTP.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phạm vi web slice với MockMvc và filter.

**Interviewer hỏi**

@WebMvcTest khác @SpringBootTest thế nào khi test JSON lỗi?

**Expected Answer**

Em dùng web slice để kiểm tra mapping, chuyển đổi JSON, validation và advice với service được thay thế. Khi cần kiểm tra cấu hình đầy đủ, giao dịch và hạ tầng cùng hoạt động em dùng SpringBootTest.

**Giải thích chi tiết**

MockMvc đưa request qua MVC mà không cần mở cổng HTTP thật. Ví dụ dùng Spring Framework 6.2 với Boot 3.4 trở lên trong dòng 3.x và spring-security-test.

**Ví dụ thực hành**

```java
@WebMvcTest(OrdersController.class)
class OrdersWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean Orders service;

    @Test @WithMockUser
    void rejectsBrokenJson() throws Exception {
        mvc.perform(post("/orders").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("{"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
```

**Kiểm chứng** — Gửi thêm một body hợp lệ và xác nhận service nhận đúng DTO, nhờ đó tránh test xanh vì endpoint luôn trả lỗi.

**Key Points**

- Phạm vi web slice
- MockMvc và filter

**Common Mistakes**

- Kiểm tra mỗi status mà không xác minh request tới đúng tầng.

**Góc nhìn khi triển khai** — Nếu thiếu xác thực hoặc CSRF, test có thể dừng ở 401 hay 403 trước bước đọc body.

**Follow-up Trigger** — Khi ứng viên đã giải thích được MockMvc và filter, chuyển sang [Q4](#c24q4) để xét hệ quản trị thật.

---

<a id="c24q4"></a>

### Q4. Hệ quản trị thật

**Level** — Middle

**Liên kết với Q3** — Tới repository, thay bằng mock che mất hành vi cần kiểm tra.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối hệ quản trị thật với mapping và constraint.

**Interviewer hỏi**

Mock repository đã xanh thì vì sao truy vấn production vẫn lỗi?

**Expected Answer**

Mock chỉ trả dữ liệu mình đã dặn, nên không kiểm tra JPQL, cú pháp native, mapping hoặc ràng buộc thực. Với truy vấn phụ thuộc PostgreSQL, em chạy DataJpaTest cùng Testcontainers dùng đúng loại database.

**Giải thích chi tiết**

Cần module spring-boot-testcontainers, driver, tích hợp JUnit và môi trường container. H2 tiện với truy vấn đơn giản nhưng có thể khác PostgreSQL về kiểu JSON, sắp xếp null và khóa.

**Ví dụ thực hành**

```java
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderQueryTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:17-alpine");
    @Autowired OrderRepository orders;

    @Test void findsPaidOnly() {
        orders.saveAllAndFlush(List.of(paidOrder(), pendingOrder()));
        assertEquals(1, orders.findByStatus(Status.PAID).size());
    }
}
```

**Kiểm chứng** — Đổi bản ghi chờ thành đã trả và xác nhận test phát hiện danh sách có hai dòng.

**Key Points**

- Hệ quản trị thật
- Mapping và constraint

**Common Mistakes**

- Kết luận native SQL đúng vì Mockito trả kết quả mong đợi.

**Góc nhìn khi triển khai** — Em chạy cùng migration với ứng dụng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được mapping và constraint, chuyển sang [Q5](#c24q5) để xét giao dịch do test quản lý.

---

<a id="c24q5"></a>

### Q5. Giao dịch do test quản lý

**Level** — Middle

**Liên kết với Q4** — Có database đúng loại vẫn có thể không thấy lỗi xảy ra lúc kết thúc giao dịch.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối giao dịch do test quản lý với thời điểm commit thật.

**Interviewer hỏi**

Tại sao test rollback tự động có thể che lỗi lúc commit?

**Expected Answer**

Một test transactional có thể bao cả lời gọi service trong giao dịch của test. Service REQUIRED tham gia vào đó nên lúc trả về chưa có commit thật.

**Giải thích chi tiết**

Nếu test tự rollback thì callback sau commit không bao giờ chạy. Ví dụ giả định listener AFTER_COMMIT đồng bộ và bộ đếm được cô lập. Sau commit thật, test phải dọn dữ liệu theo ID riêng.

**Ví dụ thực hành**

```java
@Test
@Transactional
void emitsAfterCommit() {
    service.place(order);
    assertEquals(0, listener.count());
    TestTransaction.flagForCommit();
    TestTransaction.end();
    assertEquals(1, listener.count());
}
```

**Kiểm chứng** — Thêm một ca rollback và xác nhận callback không chạy. Đọc lại đơn bằng transaction độc lập.

**Key Points**

- Giao dịch do test quản lý
- Thời điểm commit thật

**Common Mistakes**

- Dựa vào rollback cuối test để dọn dữ liệu do một request khác luồng đã commit.

**Góc nhìn khi triển khai** — Với server chạy cổng thật, request có thể dùng giao dịch khác luồng test ngay từ đầu.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thời điểm commit thật, chuyển sang [Q6](#c24q6) để xét tín hiệu hoàn tất.

---

<a id="c24q6"></a>

### Q6. Tín hiệu hoàn tất

**Level** — Senior

**Liên kết với Q5** — Callback có thể chạy nền sau commit nên thời điểm assertion cũng là một phần của thiết kế.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tín hiệu hoàn tất với cô lập trạng thái giữa test.

**Interviewer hỏi**

Em bỏ Thread.sleep khỏi test bất đồng bộ thế nào?

**Expected Answer**

Em dùng tín hiệu hoàn tất quan sát được. Với CompletableFuture, test có thể chủ động điều khiển dependency để xác định thời điểm kết quả được phép xuất hiện.

**Giải thích chi tiết**

Thời hạn tối đa chỉ để phát hiện bị treo. Trong dự án, source có thể là future do client giả trả về. Để test độc lập, em dùng dữ liệu theo ID riêng, Clock cố định cho điều kiện thời gian và dọn executor do test sở hữu. Lỗi chỉ xuất hiện khi chạy cùng suite thường cần kiểm tra trạng thái static hoặc tài nguyên dùng chung.

**Ví dụ thực hành**

```java
var source = new CompletableFuture<Integer>();
var total = source.thenApply(n -> n * 2);
assertFalse(total.isDone());
source.complete(21);
assertEquals(42, total.get(1, TimeUnit.SECONDS).intValue());
```

**Kiểm chứng** — Đổi source sang completeExceptionally rồi kiểm tra nguyên nhân lỗi. Chạy các ca độc lập với thứ tự đảo ngược.

**Key Points**

- Tín hiệu hoàn tất
- Cô lập trạng thái giữa test

**Common Mistakes**

- Tăng sleep cho đến khi test tình cờ xanh.

**Góc nhìn khi triển khai** — Với sự kiện ngoài tiến trình em chờ điều kiện nghiệp vụ có deadline, ghi trạng thái cuối khi hết hạn và tránh dữ liệu dùng chung giữa test.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cô lập trạng thái giữa test, đưa dữ kiện ở [Q7](#c24q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c24q7"></a>

### Q7. Ca thực tế · Test xanh nhưng đơn hàng không hoàn tất

**Level** — Senior

**Liên kết với Q6** — Đưa cô lập trạng thái giữa test vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Bài test tạo đơn chạy xanh cục bộ, CI chạy song song thất bại 3 trên 100 lần.

**Vấn đề và bằng chứng** — Lúc thiếu callback, lúc đếm được hai. Test dùng một bộ đếm static, tự rollback và sleep 200 ms.

**Ràng buộc** — Không tăng timeout tùy tiện. Callback chỉ được gửi sau commit thật.

**Interviewer hỏi**

Em tách ba nguyên nhân tiềm ẩn bằng các thí nghiệm nào?

**Expected Answer**

Em gắn order ID riêng để phát hiện callback từ test trước, sau đó so commit tường minh với rollback. Cuối cùng em thay chờ cố định bằng future theo ID. Mỗi lần chỉ đổi một yếu tố và lưu dấu thứ tự sự kiện.

**Giải thích chi tiết · Phương án và đánh đổi**

Unit test có thể điều khiển executor để xác minh nghiệp vụ, còn một integration test dùng commit thật và chờ tín hiệu có hạn. Test commit cần dọn dữ liệu riêng. Chạy tuần tự toàn suite chỉ che lỗi chia sẻ trạng thái.

**Key Points**

- Kiểm soát thứ tự hoàn tất bằng tín hiệu.
- Tách dữ liệu dùng chung giữa các ca.

**Common Mistakes**

- Giả định sai — test xanh sau khi tăng sleep là đủ xác nhận nguyên nhân.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Đảo thứ tự test, chạy song song và gây callback trễ có chủ đích. Ca rollback phải không tạo sự kiện và ca commit phải tạo đúng một sự kiện theo từng ID.

## Conditional Follow-ups · C24

Đặt điểm rẽ tại [Q2](#c24q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Vì sao khai báo when trên spy danh sách rỗng lại lỗi ngay khi chưa chạy test chính?”

  **Đáp án phản biện** — Java tính đối số trước khi gọi when nên get thật có thể chạy trên list rỗng. Dùng doReturn khi cần tránh gọi thật lúc stub. Sau đó quay lại [Q2](#c24q2).

- **Trả lời thiếu** — “Một spy có get trả A mà isEmpty vẫn true cho biết rủi ro gì?”

  **Ý cần bổ sung** — Fixture có thể biểu diễn trạng thái không thể có trong đối tượng thật. Tốt hơn dùng dữ liệu thật nhỏ hoặc mock đúng biên tương tác.

- **Trả lời đúng** — “@WebMvcTest khác @SpringBootTest thế nào khi test JSON lỗi?” Đối chiếu lời giải và ví dụ tại [Q3](#c24q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c24q7). Hỏi “Em tách ba nguyên nhân tiềm ẩn bằng các thí nghiệm nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C24

### Junior

- Giải thích được kiểm thử thuần nghiệp vụ và giá trị sát ngưỡng.
- Dự đoán hành vi của ví dụ tại [Q2](#c24q2) theo mock và spy.

### Middle

- Lập luận được về phạm vi web slice và mapping và constraint khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Đổi bản ghi chờ thành đã trả và xác nhận test phát hiện danh sách có hai dòng.

### Senior

- Chọn phạm vi test đủ để nhìn thấy từng loại lỗi.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Đảo thứ tự test, chạy song song và gây callback trễ có chủ đích. Ca rollback phải không tạo sự kiện và ca commit phải tạo đúng một sự kiện theo từng ID.

### Red Flags

- Kiểm tra mỗi status mà không xác minh request tới đúng tầng.
- Vẫn cho rằng test xanh sau khi tăng sleep là đủ xác nhận nguyên nhân sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
