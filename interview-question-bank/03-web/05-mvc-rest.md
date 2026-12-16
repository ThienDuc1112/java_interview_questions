# Spring MVC & REST API

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c11"></a>

## Interview Chain 11 · Từ trình duyệt đến phản hồi JSON

**Mục tiêu** — Tìm đúng tầng làm request thất bại trong luồng MVC.

**Kiến thức cần đánh giá** — DispatcherServlet · Filter và Interceptor · CORS · @RequestBody · Validation · Xử lý lỗi REST · @Controller và @RestController · Content negotiation.

**Độ khó** — Junior → Middle → Senior

---

<a id="c11q1"></a>

### Q1. DispatcherServlet

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối điểm vào servlet với phân giải và gọi handler.

**Interviewer hỏi**

Request đi qua đâu trước khi vào service? Giả sử URL không khớp bất kỳ handler nào.

**Expected Answer**

Tomcat chuyển yêu cầu qua chuỗi filter tới DispatcherServlet. HandlerMapping tìm handler và HandlerAdapter hỗ trợ gọi controller sau khi chuẩn bị tham số. Yêu cầu thường kết thúc với 404 trước khi chạm tới service.

**Giải thích chi tiết**

Em sẽ kiểm tra context path, HTTP method và mapping đã đăng ký trước khi đi sâu xuống service và repository. GET /orders/8 trả order-8. Trong luồng thành công, controller gọi service và repository khi cần dữ liệu. Sau khi handler trả về, MVC xử lý giá trị trả về, chọn converter hoặc view rồi ghi HTTP response đi ngược qua filter. Không phải request nào cũng cần truy cập database.

**Ví dụ thực hành**

```java
@RestController
@RequestMapping("/orders")
class OrdersController {
    @GetMapping("/{id}")
    String get(@PathVariable("id") long id) { return "order-" + id; }
}
```

**Kiểm chứng** — Gửi một URL đúng và một URL sai rồi kiểm tra handler và số lần gọi service.

**Key Points**

- Điểm vào servlet
- Phân giải và gọi handler

**Common Mistakes**

- Đặt breakpoint ở repository trước. Tầng dữ liệu chưa hề được gọi nên không giải thích được lỗi định tuyến.

**Góc nhìn khi triển khai** — Nếu dùng POST vào cùng đường dẫn mà chỉ có mapping này, lỗi thường là 405 vì URL đúng nhưng method không khớp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phân giải và gọi handler, chuyển sang [Q2](#c11q2) để xét filter chain.

---

<a id="c11q2"></a>

### Q2. Filter và Interceptor

**Level** — Junior

**Liên kết với Q1** — Đã có handler đúng nhưng một số request kết thúc trước controller.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối filter chain với interceptor theo handler.

**Interviewer hỏi**

Đặt logic nào ở servlet filter và logic nào ở MVC interceptor? Giả sử filter trả response sớm mà không gọi tiếp chain.

**Expected Answer**

Filter bọc chuỗi xử lý ở mức servlet còn interceptor có thể biết handler MVC đã chọn. Interceptor và controller phía sau đều không chạy.

**Giải thích chi tiết**

Em sẽ dùng security filter chain để bảo vệ request và interceptor để lấy thông tin handler phục vụ đo đạc. Đây là phương thức của OncePerRequestFilter.

**Ví dụ thực hành**

```java
@Override
protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
        FilterChain chain) throws IOException, ServletException {
    res.setHeader("X-Request-Id", UUID.randomUUID().toString());
    chain.doFilter(req, res);
}
```

**Kiểm chứng** — Ghi thứ tự xử lý cho request hợp lệ và request bị chặn từ đầu.

**Key Points**

- Filter chain
- Interceptor theo handler

**Common Mistakes**

- Chỉ dùng interceptor để bảo vệ mọi tài nguyên. Một số yêu cầu có thể không đi qua mapping MVC đó.

**Góc nhìn khi triển khai** — Bỏ dòng cuối sẽ dừng chuỗi ngay cả với request hợp lệ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được interceptor theo handler, chuyển sang [Q3](#c11q3) để xét preflight.

---

<a id="c11q3"></a>

### Q3. CORS

**Level** — Middle

**Liên kết với Q2** — Bộ lọc chạy trước MVC cũng lý giải vì sao chỉ trình duyệt gặp lỗi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối preflight với chính sách khác nguồn.

**Interviewer hỏi**

Vì sao Postman gọi được mà trình duyệt báo lỗi? Giả sử preflight yêu cầu header tùy chỉnh nhưng server không cho phép.

**Expected Answer**

Trình duyệt áp dụng chính sách nguồn và có thể gửi OPTIONS preflight trước request khác nguồn. Trình duyệt có thể dừng trước khi gửi request thật.

**Giải thích chi tiết**

Em sẽ khai báo nguồn, method và header cần thiết rồi cho CORS xử lý preflight trước xác thực phù hợp. Đây là cấu hình WebMvcConfigurer. Khi dùng Spring Security, cần tích hợp CORS vào chuỗi bảo mật.

**Ví dụ thực hành**

```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**").allowedOrigins("https://app.example.org")
        .allowedMethods("GET", "POST").allowedHeaders("Content-Type", "X-CSRF-TOKEN")
        .allowCredentials(true);
}
```

**Kiểm chứng** — Dùng trình duyệt từ một nguồn cho phép và một nguồn ngoài danh sách, quan sát cả OPTIONS lẫn request thật.

**Key Points**

- Preflight
- Chính sách khác nguồn

**Common Mistakes**

- Đặt Allow-Origin là dấu sao cho request mang cookie ở chế độ credentials. Trình duyệt yêu cầu origin cụ thể trong trường hợp này.

**Góc nhìn khi triển khai** — Cho phép origin không thay thế xác thực hay CSRF token.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chính sách khác nguồn, chuyển sang [Q4](#c11q4) để xét Content-Type và converter.

---

<a id="c11q4"></a>

### Q4. @RequestBody

**Level** — Middle

**Liên kết với Q3** — Sau khi qua được preflight, JSON vẫn phải được đọc thành DTO.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối Content-Type và converter với lỗi đọc body.

**Interviewer hỏi**

Spring biến JSON thành đối tượng ở đâu? Giả sử body JSON thiếu dấu đóng ngoặc với Content-Type đúng.

**Expected Answer**

Bộ phân giải tham số chọn HttpMessageConverter phù hợp với Content-Type và kiểu Java đích. Quá trình đọc thất bại thường dẫn đến 400 trước khi vào thân controller.

**Giải thích chi tiết**

Em sẽ xử lý lỗi đọc body tại advice và phân biệt với 415 do loại nội dung không hỗ trợ. JSON hợp lệ nhưng sai constraint sẽ đi qua bước parse rồi mới bị từ chối ở bước validate.

**Ví dụ thực hành**

```java
@PostMapping(value = "/orders", consumes = "application/json")
ResponseEntity<Void> create(@Valid @RequestBody CreateOrder body) {
    long id = orders.create(body);
    return ResponseEntity.created(URI.create("/orders/" + id)).build();
}
```

**Kiểm chứng** — Gửi JSON hỏng, XML không hỗ trợ và JSON hợp lệ tới cùng URL.

**Key Points**

- Content-Type và converter
- Lỗi đọc body

**Common Mistakes**

- Bắt lỗi parse trong service. Service không nhận được đối tượng vì việc chuyển đổi đã thất bại.

**Góc nhìn khi triển khai** — Hai loại lỗi có thể cùng trả 400 nhưng cần mã lỗi chi tiết khác nhau.

**Follow-up Trigger** — Khi ứng viên đã giải thích được lỗi đọc body, chuyển sang [Q5](#c11q5) để xét constraint ở DTO.

---

<a id="c11q5"></a>

### Q5. Validation

**Level** — Middle

**Liên kết với Q4** — Chuyển đổi thành công chưa bảo đảm dữ liệu của từng phần tử hợp lệ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối constraint ở DTO với cascade validation.

**Interviewer hỏi**

@Valid có tự kiểm tra mọi object lồng nhau không? Giả sử items không rỗng nhưng có một dòng quantity bằng 0 và chưa bật cascade.

**Expected Answer**

Validation dùng constraint trên DTO và cần khai báo cascade phù hợp để đi vào các đối tượng con. Ràng buộc dương ở DTO con có thể bị bỏ qua.

**Giải thích chi tiết**

Em sẽ gắn @Valid cho phần tử cần duyệt và @Positive cùng @NotNull cho số lượng bắt buộc. @NotEmpty kiểm tra danh sách, @NotNull loại phần tử null và @Valid đi vào Line.

**Ví dụ thực hành**

```java
record Line(@NotNull @Positive Integer quantity) {}
record CreateOrder(@NotEmpty List<@NotNull @Valid Line> items) {}
```

**Kiểm chứng** — Gửi nhiều dòng với lỗi ở dòng thứ hai và kiểm tra đường dẫn items[1].quantity.

**Key Points**

- Constraint ở DTO
- Cascade validation

**Common Mistakes**

- Chỉ kiểm tra kích thước danh sách. Số lượng dòng hợp lệ không đảm bảo từng dòng hợp lệ.

**Góc nhìn khi triển khai** — Controller vẫn cần yêu cầu validate DTO đầu vào.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cascade validation, chuyển sang [Q6](#c11q6) để xét phạm vi advice.

---

<a id="c11q6"></a>

### Q6. Xử lý lỗi REST

**Level** — Middle

**Liên kết với Q5** — Hai loại lỗi đầu vào đều cần hợp đồng trả lỗi thống nhất.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phạm vi advice với mã lỗi công khai.

**Interviewer hỏi**

@ControllerAdvice giúp thống nhất phản hồi lỗi thế nào? Giả sử khách hỏi đơn không tồn tại và service ném OrderNotFound.

**Expected Answer**

Các @ExceptionHandler dùng chung có thể ánh xạ ngoại lệ từ controller thành status và cấu trúc lỗi nhất quán. Nếu thiếu ánh xạ, lỗi nghiệp vụ có thể bị trả như lỗi server.

**Giải thích chi tiết**

Em sẽ dùng @RestControllerAdvice trả 404 kèm mã lỗi ổn định và mã tra cứu, giữ stack trace ở server. traceId() là hàm lấy mã truy vết hiện tại của ứng dụng.

**Ví dụ thực hành**

```java
@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(OrderNotFound.class)
    ResponseEntity<Map<String, String>> missing() {
        return ResponseEntity.status(404).body(Map.of(
            "code", "ORDER_NOT_FOUND", "traceId", traceId()));
    }
}
```

**Kiểm chứng** — Khẳng định status, mã lỗi và việc response không lộ chi tiết nội bộ.

**Key Points**

- Phạm vi advice
- Mã lỗi công khai

**Common Mistakes**

- Trả 200 cho mọi lỗi kèm message. Client và hệ thống theo dõi khó phân loại kết quả bằng HTTP.

**Góc nhìn khi triển khai** — Handler này xử lý lỗi MVC, còn lỗi xảy ra trước DispatcherServlet cần cơ chế của tầng filter tương ứng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được mã lỗi công khai, chuyển sang [Q7](#c11q7) để xét tên view.

---

<a id="c11q7"></a>

### Q7. @Controller và @RestController

**Level** — Middle

**Liên kết với Q6** — Phản hồi lỗi đã có body, còn phản hồi bình thường đôi khi lại tìm view.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tên view với serialization DTO.

**Interviewer hỏi**

Giá trị trả về kiểu String được hiểu thế nào? Giả sử @Controller thông thường trả chuỗi home mà không có @ResponseBody.

**Expected Answer**

@RestController kết hợp @Controller với @ResponseBody nên kết quả thường được ghi vào body qua bộ chuyển đổi. Spring MVC có thể xem home là tên view cần render.

**Giải thích chi tiết**

Em sẽ trả DTO từ REST controller và để converter serialize theo media type đã chọn. Trong @Controller, @ResponseBody ở phương thức này cho phép converter JSON ghi hai trường id và status.

**Ví dụ thực hành**

```java
record OrderView(long id, String status) {}

@GetMapping("/orders/{id}")
@ResponseBody
OrderView get(@PathVariable("id") long id) {
    return new OrderView(id, "PAID");
}
```

**Kiểm chứng** — Dùng MockMvc kiểm tra Content-Type và trường JSON thay vì chỉ kiểm tra status.

**Key Points**

- Tên view
- Serialization DTO

**Common Mistakes**

- Tự ghép JSON thành chuỗi. Dễ sai escape, kiểu nội dung và cấu trúc khi dữ liệu thay đổi.

**Góc nhìn khi triển khai** — Với @RestController có thể bỏ annotation đó.

**Follow-up Trigger** — Khi ứng viên đã giải thích được serialization DTO, chuyển sang [Q8](#c11q8) để xét Accept và produces.

---

<a id="c11q8"></a>

### Q8. Content negotiation

**Level** — Senior

**Liên kết với Q7** — Dù đã chọn body, server vẫn phải tìm được định dạng phía gọi đọc được.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối Accept và produces với 406 và 415.

**Interviewer hỏi**

Accept và Content-Type khác vai trò thế nào? Giả sử client chỉ chấp nhận XML nhưng endpoint chỉ produces JSON.

**Expected Answer**

Accept mô tả các dạng phản hồi client đọc được còn Content-Type mô tả nội dung thực của thông điệp. Spring MVC có thể trả 406 vì không có biểu diễn phù hợp.

**Giải thích chi tiết**

Em sẽ công bố dạng phản hồi hỗ trợ và thống nhất Accept với client. Với Accept là application/json, client có thể nhận {"available":4}.

**Ví dụ thực hành**

```java
@GetMapping(value = "/stock", produces = "application/json")
Map<String, Integer> stock() { return Map.of("available", 4); }
```

**Kiểm chứng** — Thử Accept JSON, XML và wildcard rồi đối chiếu status cùng response header.

**Key Points**

- Accept và produces
- 406 và 415

**Common Mistakes**

- Đổi Content-Type request thành JSON. Điều đó không thay đổi yêu cầu về định dạng phản hồi.

**Góc nhìn khi triển khai** — Nếu chỉ chấp nhận application/xml thì mapping này không cung cấp được.

**Follow-up Trigger** — Khi ứng viên đã giải thích được 406 và 415, đưa dữ kiện ở [Q9](#c11q9) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c11q9"></a>

### Q9. Ca thực tế · Từ trình duyệt đến phản hồi JSON

**Level** — Senior

**Liên kết với Q8** — Đưa 406 và 415 vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Trang quản trị gửi đơn từ trình duyệt. API nhận JSON và có bộ lọc bảo mật.

**Vấn đề và bằng chứng** — OPTIONS trả 204, POST trả 400, breakpoint controller không chạy. Cùng URL trong công cụ thử API lại thành công.

**Ràng buộc** — Không tắt bảo mật. Chỉ có trace ID và hai request đã che dữ liệu cá nhân.

**Interviewer hỏi**

Em khoanh vùng từ filter tới validator bằng dấu hiệu nào?

**Expected Answer**

Em xác nhận trình duyệt đã thực sự gửi POST, so Content-Type, kiểu từng trường và mapping được chọn. Sau đó xem loại exception trong advice. Lỗi đọc body chỉ ra bước chuyển đổi, còn field error cho thấy đã có đối tượng để validate.

**Giải thích chi tiết · Phương án và đánh đổi**

Viết ca MockMvc giữ nguyên filter và thay mỗi lần một yếu tố. Mở log chi tiết toàn bộ body nhanh nhưng dễ lộ dữ liệu. Mã lỗi kèm đường dẫn trường giúp phân biệt hai loại lỗi an toàn hơn.

**Key Points**

- Preflight thành công không xác nhận body hợp lệ.
- Đối chiếu loại ngoại lệ với số lần gọi service.

**Common Mistakes**

- Giả định sai — mọi lỗi chỉ xuất hiện trên trình duyệt đều do CORS.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Tái hiện với JSON sai cú pháp, số lượng âm và payload đúng. Kiểm tra mã lỗi và số lần gọi service.

## Conditional Follow-ups · C11

Đặt điểm rẽ tại [Q2](#c11q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Filter đã ghi response và không gọi chain.doFilter thì interceptor nào còn cơ hội chạy?”

  **Đáp án phản biện** — Trong lần dispatch đó, DispatcherServlet phía sau chưa nhận request. Interceptor gắn với handler của nó chưa được gọi. Sau đó quay lại [Q2](#c11q2).

- **Trả lời thiếu** — “Mình cần biết annotation trên method được chọn, filter đầu chuỗi có sẵn HandlerMethod không?”

  **Ý cần bổ sung** — Chưa có kết quả HandlerMapping. Với handler MVC, có thể kiểm tra kiểu HandlerMethod trong interceptor sau bước chọn.

- **Trả lời đúng** — “Vì sao Postman gọi được mà trình duyệt báo lỗi?” Đối chiếu lời giải và ví dụ tại [Q3](#c11q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q9](#c11q9). Hỏi “Em khoanh vùng từ filter tới validator bằng dấu hiệu nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C11

### Junior

- Giải thích được điểm vào servlet và phân giải và gọi handler.
- Dự đoán hành vi của ví dụ tại [Q2](#c11q2) theo filter chain.

### Middle

- Lập luận được về preflight và lỗi đọc body khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Gửi JSON hỏng, XML không hỗ trợ và JSON hợp lệ tới cùng URL.

### Senior

- Tìm đúng tầng làm request thất bại trong luồng MVC.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Tái hiện với JSON sai cú pháp, số lượng âm và payload đúng. Kiểm tra mã lỗi và số lần gọi service.

### Red Flags

- Đặt Allow-Origin là dấu sao cho request mang cookie ở chế độ credentials. Trình duyệt yêu cầu origin cụ thể trong trường hợp này.
- Vẫn cho rằng mọi lỗi chỉ xuất hiện trên trình duyệt đều do CORS sau khi xem dữ kiện trái chiều.

<a id="c12"></a>

## Interview Chain 12 · Hợp đồng API quản lý đơn hàng

**Mục tiêu** — Giữ đúng ngữ nghĩa HTTP khi dữ liệu thay đổi và client gửi lại yêu cầu.

**Kiến thức cần đánh giá** — Tài nguyên HTTP · Tham số URL · Phân trang API · PUT và PATCH · Idempotency · HTTP status · Versioning.

**Độ khó** — Junior → Middle → Senior

---

<a id="c12q1"></a>

### Q1. Tài nguyên HTTP

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tài nguyên HTTP với stateless và biểu diễn.

**Interviewer hỏi**

Muốn cho ứng dụng di động thao tác với đơn hàng qua REST, em thiết kế tài nguyên nào?

**Expected Answer**

Em coi đơn là tài nguyên có URI ổn định, dùng HTTP method để diễn đạt thao tác, header mô tả nội dung và status mô tả kết quả. Một request cần mang đủ thông tin để server hiểu nó mà không dựa vào thứ tự màn hình trước đó.

**Giải thích chi tiết**

REST còn có giao diện thống nhất, phân lớp, khả năng cache khi phù hợp và liên kết cho các chuyển trạng thái. Stateless không cấm lưu trạng thái đơn ở database.

**Ví dụ thực hành**

```http
GET /shops/8/orders/42 HTTP/1.1
Host: shop.example.org
Accept: application/json
```

**Kiểm chứng** — Gọi trực tiếp URI trên instance khác với cùng danh tính và kiểm tra ý nghĩa kết quả không phụ thuộc màn hình đã mở.

**Key Points**

- Tài nguyên HTTP
- Stateless và biểu diễn

**Common Mistakes**

- Coi một URL luôn trả JSON đã đủ đáp ứng mọi ràng buộc REST.

**Góc nhìn khi triển khai** — Có thể trả liên kết hủy cho đơn còn hủy được nhưng server phải kiểm tra lại quyền và trạng thái khi thực hiện.

**Follow-up Trigger** — Khi ứng viên đã giải thích được stateless và biểu diễn, chuyển sang [Q2](#c12q2) để xét biến đường dẫn.

---

<a id="c12q2"></a>

### Q2. Tham số URL

**Level** — Junior

**Liên kết với Q1** — Địa chỉ đã xác định tài nguyên, cần tách phần lọc của danh sách cùng shop.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối biến đường dẫn với tham số truy vấn.

**Interviewer hỏi**

Khi nào dùng @PathVariable thay @RequestParam? GET /shops/8/orders?status=PAID không truyền page. Spring lấy từng tham số ở đâu? Đưa shopId vào body có ổn không?

**Expected Answer**

Đường dẫn thường xác định tài nguyên còn query parameter mô tả lọc, sắp xếp hoặc phân trang. shopId lấy từ path, status từ query và page cần mặc định nếu muốn cho phép thiếu.

**Giải thích chi tiết**

Em sẽ dùng path cho shopId, query cho status và đặt defaultValue cho page kèm giới hạn. Khi không có page, service nhận 0.

**Ví dụ thực hành**

```java
@GetMapping("/shops/{shopId}/orders")
List<OrderView> orders(@PathVariable("shopId") long shopId,
        @RequestParam("status") String status,
        @RequestParam(name = "page", defaultValue = "0") int page) {
    if (page < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    return service.list(shopId, status, page);
}
```

**Kiểm chứng** — Thử thiếu page, page âm và shopId sai kiểu rồi đối chiếu lỗi trả về.

**Key Points**

- Biến đường dẫn
- Tham số truy vấn

**Common Mistakes**

- Lấy shopId từ body của GET. Khả năng xử lý body GET giữa client và trung gian không đồng nhất.

**Góc nhìn khi triển khai** — Với nhiều giá trị trạng thái, nên định nghĩa tập giá trị hợp lệ thay vì đẩy mọi chuỗi xuống truy vấn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tham số truy vấn, chuyển sang [Q3](#c12q3) để xét thứ tự toàn phần.

---

<a id="c12q3"></a>

### Q3. Phân trang API

**Level** — Middle

**Liên kết với Q2** — Đã có tham số trang nhưng danh sách vẫn xê dịch khi đơn đến liên tục.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thứ tự toàn phần với cursor ghép.

**Interviewer hỏi**

Làm sao lật trang khi đơn mới liên tục được thêm? Giả sử nhiều đơn có cùng createdAt và cursor chỉ giữ thời gian.

**Expected Answer**

Cursor dựa trên giá trị sắp xếp cuối trang giúp truy vấn tiếp từ mốc đã thấy. Lọc nhỏ hơn mốc thời gian có thể bỏ qua đơn trùng thời điểm.

**Giải thích chi tiết**

Em sẽ sắp giảm theo createdAt và id rồi mã hóa cả hai trong cursor gắn với bộ lọc. Ví dụ PostgreSQL giả định hai cột sắp xếp đều không null.

**Ví dụ thực hành**

```sql
SELECT id, created_at FROM orders
WHERE shop_id = :shop AND (created_at, id) < (:time, :id)
ORDER BY created_at DESC, id DESC LIMIT 21;
```

**Kiểm chứng** — Chèn đơn giữa hai lần đọc và đối chiếu tập ID cũ qua nhiều trang.

**Key Points**

- Thứ tự toàn phần
- Cursor ghép

**Common Mistakes**

- Tăng page size cho đến khi ít gặp trùng. Độ chính xác vẫn phụ thuộc vào phân bố dữ liệu.

**Góc nhìn khi triển khai** — Với trang 20 dòng, dòng 21 báo còn trang sau, cursor lấy từ dòng 20 để không bỏ mất dòng 21.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cursor ghép, chuyển sang [Q4](#c12q4) để xét thay thế và sửa một phần.

---

<a id="c12q4"></a>

### Q4. PUT và PATCH

**Level** — Middle

**Liên kết với Q3** — Từ danh sách, client chỉ giữ một phần dữ liệu để cập nhật.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thay thế và sửa một phần với vắng trường và null.

**Interviewer hỏi**

Cập nhật một trường hồ sơ nên dùng phương thức nào? Giả sử client chỉ gửi tên mới vào API PUT thay toàn bộ hồ sơ.

**Expected Answer**

PUT thường thay thế biểu diễn tại URI còn PATCH áp dụng mô tả thay đổi theo định dạng đã thỏa thuận. Các trường bị thiếu có thể mất theo hợp đồng thay thế.

**Giải thích chi tiết**

Em sẽ dùng PATCH với quy ước rõ cho trường vắng mặt, null và giá trị mới. Với JsonNode, has trả true cả khi có null tường minh.

**Ví dụ thực hành**

```java
if (patch.has("email")) {
    JsonNode value = patch.get("email");
    if (value.isNull()) profile.clearEmail();
    else if (value.isTextual()) profile.changeEmail(value.textValue());
    else throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
}
```

**Kiểm chứng** — Gửi ba payload khác nhau tới cùng trạng thái ban đầu rồi đọc lại email.

**Key Points**

- Thay thế và sửa một phần
- Vắng trường và null

**Common Mistakes**

- Coi null và trường không gửi lên là một. Client không thể diễn đạt rõ ý muốn xóa giá trị.

**Góc nhìn khi triển khai** — Payload {} giữ nguyên email, còn {"email":null} yêu cầu xóa theo hợp đồng này.

**Follow-up Trigger** — Khi ứng viên đã giải thích được vắng trường và null, chuyển sang [Q5](#c12q5) để xét khóa theo ý định.

---

<a id="c12q5"></a>

### Q5. Idempotency

**Level** — Middle

**Liên kết với Q4** — Mạng di động có thể gửi lại cả thao tác tạo mới sau khi mất phản hồi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối khóa theo ý định với ràng buộc duy nhất.

**Interviewer hỏi**

Làm sao cho phép gửi lại POST tạo đơn? Giả sử server tạo đơn thành công nhưng phản hồi mất trên mạng.

**Expected Answer**

Client giữ một khóa cho một ý định tạo đơn và server lưu kết quả để nhận diện lần gửi lại. Client có thể gửi lại dù đơn đầu đã tồn tại.

**Giải thích chi tiết**

Em sẽ ràng buộc duy nhất theo người dùng và khóa, lưu dấu nội dung cùng kết quả trong giao dịch tạo đơn. Trong PostgreSQL, em có thể cấp ID trước rồi dùng INSERT ... ON CONFLICT DO NOTHING RETURNING order_id để giành quyền tạo. Tính idempotent nói về tác động dự kiến khi lặp cùng yêu cầu, HTTP status có thể khác. PUT thường có tính này theo ngữ nghĩa chuẩn. PATCH cộng thêm 1 lại khác PATCH đặt giá trị bằng 1.

**Ví dụ thực hành**

```sql
CREATE TABLE order_requests (
    user_id bigint NOT NULL, request_key text NOT NULL,
    payload_hash text NOT NULL, order_id bigint NOT NULL,
    PRIMARY KEY (user_id, request_key)
);
```

**Kiểm chứng** — Gửi song song cùng khóa rồi đổi payload với khóa cũ, kiểm tra chỉ một đơn và có phản hồi xung đột.

**Key Points**

- Khóa theo ý định
- Ràng buộc duy nhất

**Common Mistakes**

- Kiểm tra tồn tại bằng SELECT rồi INSERT tự do. Hai request đồng thời có thể cùng vượt qua bước kiểm tra.

**Góc nhìn khi triển khai** — Nếu không chèn được, đọc lại kết quả đã commit và so payload_hash trước khi trả.

**Follow-up Trigger** — Khi ứng viên đã giải thích được ràng buộc duy nhất, chuyển sang [Q6](#c12q6) để xét 201 và 202.

---

<a id="c12q6"></a>

### Q6. HTTP status

**Level** — Middle

**Liên kết với Q5** — Phản hồi gửi lại cần diễn tả chính xác đã tạo xong hay còn đang xử lý.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối 201 và 202 với nội dung của 204.

**Interviewer hỏi**

Khi nào trả 201, 202 hoặc 204? Giả sử request xuất báo cáo mới chỉ vào hàng đợi.

**Expected Answer**

201 báo đã tạo tài nguyên, 202 báo đã nhận xử lý và 204 báo thành công không kèm nội dung. File chưa có để tải và tác vụ vẫn có thể thất bại.

**Giải thích chi tiết**

Em sẽ trả 202 cùng địa chỉ theo dõi tác vụ và trạng thái ban đầu. Location chỉ tới tài nguyên theo dõi.

**Ví dụ thực hành**

```java
@PostMapping("/exports")
ResponseEntity<Map<String, String>> start() {
    UUID id = jobs.enqueue();
    return ResponseEntity.accepted().location(URI.create("/exports/" + id))
        .body(Map.of("status", "QUEUED"));
}
```

**Kiểm chứng** — Gọi URL theo dõi ở lúc chờ, hoàn tất và thất bại để kiểm tra hợp đồng.

**Key Points**

- 201 và 202
- Nội dung của 204

**Common Mistakes**

- Trả 204 kèm JSON tiến độ. 204 không mang nội dung phản hồi để client đọc.

**Góc nhìn khi triển khai** — Trả 202 sau khi hàng đợi xác nhận nhận việc, và công bố cách client tìm lỗi nếu job thất bại.

**Follow-up Trigger** — Khi ứng viên đã giải thích được nội dung của 204, chuyển sang [Q7](#c12q7) để xét tương thích dữ liệu.

---

<a id="c12q7"></a>

### Q7. Versioning

**Level** — Senior

**Liên kết với Q6** — Ứng dụng cũ đã phụ thuộc vào cấu trúc phản hồi đó.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tương thích dữ liệu với vòng đời phiên bản.

**Interviewer hỏi**

Khi nào thay đổi API làm vỡ client cũ? Giả sử giá tiền từ số nguyên chuyển thành object gồm số và đơn vị.

**Expected Answer**

Đổi kiểu trường, ý nghĩa dữ liệu hoặc xóa trường đang dùng có thể phá hợp đồng đọc của client. Ứng dụng cũ giải mã kiểu số có thể lỗi ngay.

**Giải thích chi tiết**

Em sẽ bổ sung trường tương thích hoặc mở phiên bản mới và theo dõi lưu lượng bản cũ trước khi ngừng. PriceV1(500) cho trường price là số. PriceV2 với Money(500, "VND") cho price là object.

**Ví dụ thực hành**

```java
record PriceV1(long price) {}
record Money(long amount, String currency) {}
record PriceV2(Money price) {}
```

**Kiểm chứng** — Chạy bộ giải mã của client cũ và mới trên dữ liệu mẫu của từng phiên bản.

**Key Points**

- Tương thích dữ liệu
- Vòng đời phiên bản

**Common Mistakes**

- Thay cùng lúc mọi ứng dụng di động. Người dùng có thể ở phiên bản cũ nhiều tháng.

**Góc nhìn khi triển khai** — Em giữ endpoint cũ trong thời gian client chuyển đổi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được vòng đời phiên bản, đưa dữ kiện ở [Q8](#c12q8) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c12q8"></a>

### Q8. Ca thực tế · Hợp đồng API quản lý đơn hàng

**Level** — Senior

**Liên kết với Q7** — Đưa vòng đời phiên bản vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Ứng dụng di động gửi đơn khi mạng chập chờn.

**Vấn đề và bằng chứng** — Có hai POST cách nhau 90 ms, một response bị mất, bảng đơn có hai ID.

**Ràng buộc** — Hai thiết bị có thể cùng checkout. Không được cấm người dùng mua lại đúng giỏ hàng.

**Interviewer hỏi**

Em phân biệt ý định mới và lần gửi lại thế nào?

**Expected Answer**

Em truy checkout ID, danh tính và dấu nội dung, không dùng khoảng cách thời gian làm tiêu chí duy nhất. Nếu hai client tự cấp hai khóa thì cùng một yêu cầu nghiệp vụ vẫn có thể vượt kiểm tra.

**Giải thích chi tiết · Phương án và đánh đổi**

Dùng ID checkout do server cấp và unique theo chủ sở hữu. Khi lặp cùng nội dung trả kết quả đã lưu, khi nội dung khác trả xung đột. Phải xác định thời gian giữ kết quả và cách xử lý trạng thái đang chạy.

**Key Points**

- Khóa mô tả một lần checkout và phạm vi người sở hữu.
- So dấu nội dung trước khi tái sử dụng kết quả.

**Common Mistakes**

- Giả định sai — hai giỏ giống nội dung luôn là yêu cầu trùng.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Gửi hai request cùng lúc, thử mất phản hồi sau commit và thử một checkout mới giống nội dung. Chỉ checkout mới tạo thêm đơn.

## Conditional Follow-ups · C12

Đặt điểm rẽ tại [Q2](#c12q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu đường dẫn là /shops/8/orders nhưng query có shopId=9 thì @PathVariable lấy giá trị nào?”

  **Đáp án phản biện** — Nó lấy 8 từ mẫu path. Giá trị query là nguồn khác và không được tự động thay biên phân quyền. Sau đó quay lại [Q2](#c12q2).

- **Trả lời thiếu** — “Khi page bị thiếu và khi page=abc, defaultValue có xử lý giống nhau không?”

  **Ý cần bổ sung** — Thiếu có thể dùng mặc định, còn chuỗi không rỗng sai kiểu thường gây lỗi chuyển đổi và phản hồi 400.

- **Trả lời đúng** — “Làm sao lật trang khi đơn mới liên tục được thêm?” Đối chiếu lời giải và ví dụ tại [Q3](#c12q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q8](#c12q8). Hỏi “Em phân biệt ý định mới và lần gửi lại thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C12

### Junior

- Giải thích được tài nguyên HTTP và stateless và biểu diễn.
- Dự đoán hành vi của ví dụ tại [Q2](#c12q2) theo biến đường dẫn.

### Middle

- Lập luận được về thứ tự toàn phần và vắng trường và null khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Gửi ba payload khác nhau tới cùng trạng thái ban đầu rồi đọc lại email.

### Senior

- Giữ đúng ngữ nghĩa HTTP khi dữ liệu thay đổi và client gửi lại yêu cầu.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Gửi hai request cùng lúc, thử mất phản hồi sau commit và thử một checkout mới giống nội dung. Chỉ checkout mới tạo thêm đơn.

### Red Flags

- Tăng page size cho đến khi ít gặp trùng. Độ chính xác vẫn phụ thuộc vào phân bố dữ liệu.
- Vẫn cho rằng hai giỏ giống nội dung luôn là yêu cầu trùng sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
