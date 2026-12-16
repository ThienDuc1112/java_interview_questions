# Spring Security

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c13"></a>

## Interview Chain 13 · Đã đăng nhập nhưng không xem được đơn

**Mục tiêu** — Phân biệt danh tính, quyền và phạm vi dữ liệu trên đường đi của request.

**Kiến thức cần đánh giá** — Xác thực và phân quyền · SecurityFilterChain · Đăng nhập mật khẩu · BCrypt · SecurityContext · Role và authority · Method security.

**Độ khó** — Junior → Middle → Senior

---

<a id="c13q1"></a>

### Q1. Xác thực và phân quyền

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối danh tính với quyền trên tài nguyên.

**Interviewer hỏi**

Đăng nhập thành công có đồng nghĩa được xem mọi đơn không? Giả sử người dùng hợp lệ yêu cầu đọc đơn riêng của người khác.

**Expected Answer**

Authentication xác định danh tính, authorization kiểm tra danh tính đó có quyền thực hiện thao tác trên tài nguyên hay không. API cần từ chối, thường bằng 403 hoặc 404 theo chính sách ẩn tài nguyên.

**Giải thích chi tiết**

Em sẽ kiểm tra quyền trên server và truy vấn đơn trong phạm vi chủ sở hữu hoặc tenant được phép. actor phải lấy từ danh tính đã xác thực.

**Ví dụ thực hành**

```java
Order load(long id, User actor) {
    return orders.findByIdAndOwnerId(id, actor.id())
        .orElseThrow(OrderNotFound::new);
}
```

**Kiểm chứng** — Thử chưa đăng nhập, đúng chủ và khác chủ trên cùng một đơn.

**Key Points**

- Danh tính
- Quyền trên tài nguyên

**Common Mistakes**

- Chỉ ẩn nút xem trên giao diện. Client khác vẫn có thể gửi yêu cầu tới cùng API.

**Góc nhìn khi triển khai** — Với cách truy vấn này, đơn không tồn tại và đơn thuộc người khác đều cho cùng phản hồi bên ngoài.

**Follow-up Trigger** — Khi ứng viên đã giải thích được quyền trên tài nguyên, chuyển sang [Q2](#c13q2) để xét thứ tự matcher.

---

<a id="c13q2"></a>

### Q2. SecurityFilterChain

**Level** — Junior

**Liên kết với Q1** — Quyền được áp ở đâu còn tùy chain nào nhận request.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thứ tự matcher với chain dự phòng.

**Interviewer hỏi**

Khi có nhiều chuỗi bảo mật thì chuỗi nào chạy? Giả sử chuỗi bắt mọi đường dẫn nằm trước chuỗi riêng cho admin.

**Expected Answer**

FilterChainProxy chọn chuỗi đầu tiên khớp với request theo thứ tự cấu hình. Chuỗi admin phía sau không được áp dụng.

**Giải thích chi tiết**

Em sẽ xếp matcher cụ thể trước và thêm chain mặc định bảo vệ phần còn lại. Ví dụ cố ý chặn toàn bộ phần còn lại để minh họa chain dự phòng.

**Ví dụ thực hành**

```java
@Bean @Order(1)
SecurityFilterChain admin(HttpSecurity http) throws Exception {
    return http.securityMatcher("/admin/**")
        .authorizeHttpRequests(a -> a.anyRequest().hasRole("ADMIN"))
        .httpBasic(Customizer.withDefaults()).build();
}
@Bean @Order(2)
SecurityFilterChain fallback(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(a -> a.anyRequest().denyAll()).build();
}
```

**Kiểm chứng** — Thử đường dẫn admin, public và một đường dẫn mới chưa có quy tắc cụ thể.

**Key Points**

- Thứ tự matcher
- Chain dự phòng

**Common Mistakes**

- Kỳ vọng quy tắc của cả hai chuỗi tự cộng lại. Việc chọn chain đã dừng ở lần khớp đầu tiên.

**Góc nhìn khi triển khai** — Quy tắc từ chối này không áp dụng lại cho request đã khớp chain admin.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chain dự phòng, chuyển sang [Q3](#c13q3) để xét AuthenticationManager và provider.

---

<a id="c13q3"></a>

### Q3. Đăng nhập mật khẩu

**Level** — Middle

**Liên kết với Q2** — Đường vào đã rõ, tiếp theo cần biết ai xác minh thông tin đăng nhập.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối AuthenticationManager và provider với tải UserDetails.

**Interviewer hỏi**

UserDetailsService tham gia đăng nhập ở bước nào? Nếu đã tìm thấy tài khoản trong database nhưng mật khẩu nhập vào sai, provider sẽ làm gì? Có thể đánh dấu đã xác thực ngay khi tìm thấy username không?

**Expected Answer**

Filter chuyển yêu cầu tới AuthenticationManager. DaoAuthenticationProvider tải UserDetails qua UserDetailsService rồi dùng PasswordEncoder đối chiếu mật khẩu. Provider không xác thực thành công dù đã có hồ sơ.

**Giải thích chi tiết**

Em sẽ để provider kiểm tra thông tin và trạng thái tài khoản trước khi lưu context thành công. manager có thể ném AuthenticationException. Sau khi kiểm tra thành công, cơ chế đăng nhập thiết lập SecurityContext và có thể lưu phiên qua repository. Cấp JWT cần một quy trình phát hành riêng, không phải hệ quả tự động của việc xác thực password. UserDetails thường cung cấp username, mật khẩu đã băm, authorities và trạng thái như bị khóa hay hết hạn. Ví dụ này chỉ xét luồng username và password, không áp đặt UserDetailsService cho mọi kiểu xác thực.

**Ví dụ thực hành**

```java
var request = UsernamePasswordAuthenticationToken.unauthenticated(name, password);
Authentication result = manager.authenticate(request);
```

**Kiểm chứng** — Thử đúng mật khẩu, sai mật khẩu và tài khoản bị khóa rồi kiểm tra session.

**Key Points**

- AuthenticationManager và provider
- Tải UserDetails

**Common Mistakes**

- Tự tạo Authentication đã xác thực ngay khi tìm thấy user. Bước chứng minh danh tính sẽ bị bỏ qua.

**Góc nhìn khi triển khai** — Chỉ nhận result chưa tự lưu phiên đăng nhập, nên luồng web thông thường để filter và repository xử lý tiếp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tải UserDetails, chuyển sang [Q4](#c13q4) để xét salt và chi phí.

---

<a id="c13q4"></a>

### Q4. BCrypt

**Level** — Middle

**Liên kết với Q3** — Provider có mật khẩu đã băm, cần so với mật khẩu vừa nhập.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối salt và chi phí với matches.

**Interviewer hỏi**

Vì sao cùng mật khẩu lại tạo hai chuỗi băm khác nhau? Giả sử gọi encode lần nữa rồi so hai chuỗi bằng equals.

**Expected Answer**

BCrypt dùng salt ngẫu nhiên và tham số chi phí được mang trong chuỗi đã mã hóa để kiểm tra về sau. Mật khẩu đúng vẫn thường bị từ chối vì salt khác.

**Giải thích chi tiết**

Em sẽ dùng PasswordEncoder.matches với mật khẩu nhập và chuỗi đã lưu, chọn chi phí sau đo đạc. Hai assertion đều phải qua dù chuỗi băm thường khác nhau.

**Ví dụ thực hành**

```java
PasswordEncoder encoder = new BCryptPasswordEncoder();
String first = encoder.encode(raw);
String second = encoder.encode(raw);
assertTrue(encoder.matches(raw, first));
assertTrue(encoder.matches(raw, second));
```

**Kiểm chứng** — Băm hai lần, xác nhận cả hai khớp đầu vào đúng và từ chối đầu vào sai.

**Key Points**

- Salt và chi phí
- Matches

**Common Mistakes**

- Dùng một salt cố định cho mọi người. Các tài khoản dùng cùng mật khẩu có thể lộ quan hệ trùng nhau.

**Góc nhìn khi triển khai** — Không ghi raw hoặc chuỗi băm vào log test.

**Follow-up Trigger** — Khi ứng viên đã giải thích được matches, chuyển sang [Q5](#c13q5) để xét SecurityContextHolder.

---

<a id="c13q5"></a>

### Q5. SecurityContext

**Level** — Middle

**Liên kết với Q4** — Kết quả xác thực cần được tìm lại khi code chuyển sang worker.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối SecurityContextHolder với lưu và truyền context.

**Interviewer hỏi**

Spring lấy người dùng hiện tại từ đâu? Giả sử tạo tác vụ trên executor riêng không truyền context.

**Expected Answer**

Trong ứng dụng servlet, SecurityContextHolder thường giữ context theo luồng và SecurityContextRepository có thể lưu qua các request. Worker có thể không thấy Authentication của request gốc.

**Giải thích chi tiết**

Em sẽ truyền dữ liệu cần thiết rõ ràng hoặc dùng executor hỗ trợ chuyển và dọn SecurityContext. Ví dụ giả định caller đã đăng nhập.

**Ví dụ thực hành**

```java
Executor secured = new DelegatingSecurityContextExecutor(workerPool);
secured.execute(() -> {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    audit.record(auth.getName());
});
```

**Kiểm chứng** — Chạy hai danh tính trên cùng worker rồi thử một tác vụ không có danh tính.

**Key Points**

- SecurityContextHolder
- Lưu và truyền context

**Common Mistakes**

- Dùng biến static lưu người dùng cuối. Các yêu cầu đồng thời có thể đọc sai danh tính.

**Góc nhìn khi triển khai** — Với job chạy sau nhiều giờ, em lưu ID tác nhân và đánh giá lại quyền nếu cần, vì quyền cũ có thể đã thay đổi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được lưu và truyền context, chuyển sang [Q6](#c13q6) để xét tiền tố role.

---

<a id="c13q6"></a>

### Q6. Role và authority

**Level** — Middle

**Liên kết với Q5** — Đã có Authentication, nhưng biểu thức phân quyền có thể tìm sai tên quyền.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tiền tố role với authority chính xác.

**Interviewer hỏi**

hasRole khác hasAuthority ở điểm nào? Giả sử người dùng chỉ có ADMIN nhưng điều kiện là hasRole với ADMIN.

**Expected Answer**

Theo quy ước mặc định hasRole thêm tiền tố ROLE_ còn hasAuthority kiểm tra đúng chuỗi quyền được cấp. Quyền ROLE_ADMIN mà điều kiện tìm kiếm đang thiếu.

**Giải thích chi tiết**

Em sẽ chuẩn hóa ánh xạ quyền ở biên xác thực và dùng authority riêng cho thao tác chi tiết. Người có ROLE_ADMIN chưa tự động có report:read.

**Ví dụ thực hành**

```java
http.authorizeHttpRequests(a -> a
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers(HttpMethod.GET, "/reports/**").hasAuthority("report:read")
    .anyRequest().denyAll());
```

**Kiểm chứng** — Kiểm tra ba trường hợp ADMIN, ROLE_ADMIN và chỉ có quyền đọc.

**Key Points**

- Tiền tố role
- Authority chính xác

**Common Mistakes**

- Thêm mọi biến thể tiền tố ở từng controller. Quy tắc dễ lệch khi đổi nhà cung cấp danh tính.

**Góc nhìn khi triển khai** — Nếu muốn quản trị viên xem báo cáo, ứng dụng cần ánh xạ hoặc quy tắc phù hợp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được authority chính xác, chuyển sang [Q7](#c13q7) để xét method security.

---

<a id="c13q7"></a>

### Q7. Method security

**Level** — Senior

**Liên kết với Q6** — Bảo vệ URL chưa bao phủ đường gọi service từ bên trong.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối method security với quyền trên từng đối tượng.

**Interviewer hỏi**

Vì sao đã bảo vệ URL vẫn cần kiểm soát ở service? Giả sử một phương thức có @PreAuthorize được gọi nội bộ qua this trong chế độ proxy.

**Expected Answer**

Một use case có thể được gọi từ nhiều controller hoặc tác vụ nền nên điều kiện truy cập cần gắn với hành động nghiệp vụ. Lời gọi có thể không đi qua kiểm tra của interceptor.

**Giải thích chi tiết**

Em sẽ bật @EnableMethodSecurity và đưa thao tác nhạy cảm vào bean được gọi qua proxy. Quyền refund:write cho phép gọi hành động.

**Ví dụ thực hành**

```java
@Configuration
@EnableMethodSecurity
class MethodConfig {}

@Service
class RefundService {
    @PreAuthorize("hasAuthority('refund:write')")
    public void refund(long id) { /* kiểm tra đơn rồi hoàn tiền */ }
}
```

**Kiểm chứng** — Gọi qua bean thật với quyền đủ và thiếu rồi kiểm tra dữ liệu sau lần bị từ chối.

**Key Points**

- Method security
- Quyền trên từng đối tượng

**Common Mistakes**

- Chỉ gắn annotation rồi bỏ qua cấu hình kích hoạt. Thiếu hạ tầng method security thì biểu thức không được thực thi.

**Góc nhìn khi triển khai** — Service vẫn cần kiểm tra phạm vi đơn hàng và số tiền được phép hoàn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được quyền trên từng đối tượng, đưa dữ kiện ở [Q8](#c13q8) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c13q8"></a>

### Q8. Ca thực tế · Đã đăng nhập nhưng không xem được đơn

**Level** — Senior

**Liên kết với Q7** — Đưa quyền trên từng đối tượng vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Một quản lý được phép xem đơn trong đúng một chi nhánh.

**Vấn đề và bằng chứng** — Truy cập chi nhánh A trả 200, B cũng trả 200 với đơn thuộc B, trong khi audit ghi đúng người dùng.

**Ràng buộc** — API còn được gọi từ một job. Phải giữ quyền quản trị hợp lệ và không lộ dữ liệu chéo.

**Interviewer hỏi**

Em kiểm tra chain, authority và truy vấn theo thứ tự nào?

**Expected Answer**

Em chặn đường đọc chéo và dùng dữ liệu thử. Em đối chiếu matcher, Authentication và nhánh kiểm tra phạm vi. Danh tính đúng vẫn có thể đi qua quy tắc quá rộng hoặc truy vấn thiếu branch ID.

**Giải thích chi tiết · Phương án và đánh đổi**

Đưa ràng buộc vào service và truy vấn giới hạn chi nhánh theo quyền lấy từ nguồn tin cậy. Chỉ kiểm tra URL đơn giản hơn nhưng job có thể không đi qua đó. Job phải có danh tính dịch vụ với phạm vi riêng.

**Key Points**

- Role không đủ xác định phạm vi chi nhánh.
- HTTP và tác vụ nền đều cần kiểm soát tài nguyên.

**Common Mistakes**

- Giả định sai — có đúng role là đủ quyền trên mọi đơn.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Chạy ma trận vai trò, chi nhánh và đường HTTP hoặc job, kiểm tra cả mã phản hồi lẫn dữ liệu thực đọc.

## Conditional Follow-ups · C13

Đặt điểm rẽ tại [Q2](#c13q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Chain đầu đã khớp và cho phép. Chain admin phía sau có kiểm tra lần nữa không?”

  **Đáp án phản biện** — FilterChainProxy chọn chain khớp đầu tiên. Phải đặt matcher cụ thể trước và có quy tắc bảo vệ phần còn lại. Sau đó quay lại [Q2](#c13q2).

- **Trả lời thiếu** — “Nếu không có chain nào khớp thì sao?”

  **Ý cần bổ sung** — Request không nhận bảo vệ từ các chain đó. Cần kiểm tra cấu hình dự phòng thay vì suy rằng mặc định bị từ chối.

- **Trả lời đúng** — “UserDetailsService tham gia đăng nhập ở bước nào?” Đối chiếu lời giải và ví dụ tại [Q3](#c13q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q8](#c13q8). Hỏi “Em kiểm tra chain, authority và truy vấn theo thứ tự nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C13

### Junior

- Giải thích được danh tính và quyền trên tài nguyên.
- Dự đoán hành vi của ví dụ tại [Q2](#c13q2) theo thứ tự matcher.

### Middle

- Lập luận được về AuthenticationManager và provider và matches khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Băm hai lần, xác nhận cả hai khớp đầu vào đúng và từ chối đầu vào sai.

### Senior

- Phân biệt danh tính, quyền và phạm vi dữ liệu trên đường đi của request.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Chạy ma trận vai trò, chi nhánh và đường HTTP hoặc job, kiểm tra cả mã phản hồi lẫn dữ liệu thực đọc.

### Red Flags

- Tự tạo Authentication đã xác thực ngay khi tìm thấy user. Bước chứng minh danh tính sẽ bị bỏ qua.
- Vẫn cho rằng có đúng role là đủ quyền trên mọi đơn sau khi xem dữ kiện trái chiều.

<a id="c14"></a>

## Interview Chain 14 · Phiên đăng nhập qua nhiều thiết bị

**Mục tiêu** — Kiểm soát vòng đời thông tin đăng nhập và độ trễ thu hồi quyền.

**Kiến thức cần đánh giá** — Session và stateless · CSRF · OAuth2 và OIDC · JWT · Refresh token · Thu hồi token.

**Độ khó** — Junior → Middle → Senior

---

<a id="c14q1"></a>

### Q1. Session và stateless

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phiên server với bằng chứng từng request.

**Interviewer hỏi**

Điều gì thay đổi khi chuyển từ session sang bearer token? Giả sử request kế tiếp không gửi token và API không lưu đăng nhập qua session.

**Expected Answer**

Với session, ID thường trỏ tới trạng thái phía server. API stateless cần xác thực từng request từ bằng chứng đi kèm. Endpoint cần xác thực sẽ từ chối dù lần trước thành công.

**Giải thích chi tiết**

Em sẽ chọn kho session dùng chung cho luồng session hoặc yêu cầu bearer hợp lệ từng lần cho API stateless. Cấu hình này cần nguồn xác minh JWT.

**Ví dụ thực hành**

```java
http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(a -> a.anyRequest().authenticated())
    .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()));
```

**Kiểm chứng** — Gửi hai request qua hai instance và so hành vi có và thiếu bằng chứng xác thực.

**Key Points**

- Phiên server
- Bằng chứng từng request

**Common Mistakes**

- Lưu session cục bộ rồi chia tải ngẫu nhiên giữa các máy. Máy tiếp theo có thể không biết phiên trước.

**Góc nhìn khi triển khai** — STATELESS áp dụng cho việc lấy và lưu SecurityContext của Spring Security, không cấm mọi thành phần khác tạo HTTP session.

**Follow-up Trigger** — Khi ứng viên đã giải thích được bằng chứng từng request, chuyển sang [Q2](#c14q2) để xét cookie tự động.

---

<a id="c14q2"></a>

### Q2. CSRF

**Level** — Middle

**Liên kết với Q1** — Cách trình duyệt tự gửi bằng chứng quyết định rủi ro khi request đến từ nguồn khác.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối cookie tự động với CSRF và CORS.

**Interviewer hỏi**

Khi nào API cần chống CSRF? Giả sử JWT được đặt trong cookie tự gửi thay vì header do ứng dụng chủ động gắn.

**Expected Answer**

Rủi ro xuất hiện khi trình duyệt tự đính kèm thông tin xác thực như cookie vào yêu cầu thay đổi trạng thái từ ngữ cảnh khác. Việc dùng JWT không tự loại bỏ rủi ro CSRF.

**Giải thích chi tiết**

Em sẽ giữ bảo vệ CSRF cho luồng cookie, gửi token đúng cách và dùng SameSite phù hợp. Ví dụ dùng spring-security-test với filter thực, CSRF bật và endpoint hợp lệ trả 204. CORS điều khiển khả năng đọc phản hồi khác nguồn trong trình duyệt. Một biểu mẫu khác nguồn vẫn có thể gây yêu cầu thay đổi trạng thái nếu cookie được gửi và máy chủ chấp nhận. Kiểm tra CSRF token giúp xác minh ý định trong ngữ cảnh phiên.

**Ví dụ thực hành**

```java
mvc.perform(post("/profile").with(user("an")))
    .andExpect(status().isForbidden());
mvc.perform(post("/profile").with(user("an")).with(csrf()))
    .andExpect(status().isNoContent());
```

**Kiểm chứng** — Thử thao tác thay đổi có cookie với token CSRF đúng, thiếu và sai.

**Key Points**

- Cookie tự động
- CSRF và CORS

**Common Mistakes**

- Tắt CSRF chỉ vì API trả JSON. Định dạng phản hồi không quyết định cách trình duyệt gửi thông tin xác thực.

**Góc nhìn khi triển khai** — Giữ nguyên user để chỉ thay đổi yếu tố CSRF.

**Follow-up Trigger** — Khi ứng viên đã giải thích được CSRF và CORS, chuyển sang [Q3](#c14q3) để xét OIDC và OAuth2.

---

<a id="c14q3"></a>

### Q3. OAuth2 và OIDC

**Level** — Middle

**Liên kết với Q2** — Khi giao việc đăng nhập cho bên ngoài, cần tách danh tính khỏi quyền gọi API.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối OIDC và OAuth2 với đối tượng nhận token.

**Interviewer hỏi**

Ứng dụng cần đăng nhập qua nhà cung cấp danh tính thì chọn gì? Giả sử client gửi ID token của chính nó thay cho access token tới API.

**Expected Answer**

OAuth2 phục vụ ủy quyền truy cập. OpenID Connect bổ sung lớp định danh với ID token cho client. API có thể từ chối do sai đối tượng nhận và mục đích token.

**Giải thích chi tiết**

Em sẽ dùng OIDC cho đăng nhập, ánh xạ bằng cặp issuer và subject rồi cấp quyền API riêng. user ở đây là OidcUser đã qua xác minh.

**Ví dụ thực hành**

```java
record Identity(String issuer, String subject) {}
Identity key = new Identity(user.getIssuer().toString(), user.getSubject());
```

**Kiểm chứng** — Thử hai issuer có cùng subject và xác nhận tài khoản vẫn tách biệt.

**Key Points**

- OIDC và OAuth2
- Đối tượng nhận token

**Common Mistakes**

- Dùng email chưa xác minh làm khóa duy nhất cho mọi nhà cung cấp. Địa chỉ có thể thay đổi và danh tính từ hai issuer có thể bị gộp sai.

**Góc nhìn khi triển khai** — Khi người dùng đổi email, cặp khóa này vẫn cho phép tìm đúng tài khoản tại cùng issuer.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đối tượng nhận token, chuyển sang [Q4](#c14q4) để xét chữ ký JWT.

---

<a id="c14q4"></a>

### Q4. JWT

**Level** — Middle

**Liên kết với Q3** — Biết đúng loại token rồi, API còn cần xác minh nguồn và mục đích sử dụng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chữ ký JWT với issuer và audience.

**Interviewer hỏi**

API cần kiểm tra gì trước khi tin claim trong JWT? Giả sử token ký đúng nhưng dành cho API khác.

**Expected Answer**

Resource server phải xác minh chữ ký bằng khóa tin cậy, thuật toán cho phép và các điều kiện như issuer, audience, thời hạn. Kiểm tra audience phù hợp phải từ chối token này.

**Giải thích chi tiết**

Em sẽ cấu hình JwtDecoder và validator phù hợp trước khi chuyển claim thành quyền. issuer và jwksUri lấy từ cấu hình tin cậy. Ghép validator để giữ các kiểm tra mặc định khi bổ sung audience. Trong luồng bearer của Spring Security, filter lấy token, AuthenticationManager chuyển cho provider phù hợp, JwtDecoder xác minh và converter dựng Authentication với các quyền. Sau đó hệ thống mới dùng SecurityContext để quyết định có cho phép thao tác hay không.

**Ví dụ thực hành**

```java
NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwksUri).build();
OAuth2TokenValidator<Jwt> audience = new JwtClaimValidator<List<String>>(
    "aud", aud -> aud != null && aud.contains("orders-api"));
decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
    JwtValidators.createDefaultWithIssuer(issuer), audience));
return decoder;
```

**Kiểm chứng** — Thử token hợp lệ, sai audience, sai issuer và hết hạn trong môi trường test.

**Key Points**

- Chữ ký JWT
- Issuer và audience

**Common Mistakes**

- Chỉ giải mã payload rồi đọc role. Dữ liệu đọc được chưa chứng minh nguồn phát hành hay tính toàn vẹn.

**Góc nhìn khi triển khai** — Nếu chính sách bắt buộc có exp, cần kiểm tra cả sự hiện diện của claim đó.

**Follow-up Trigger** — Khi ứng viên đã giải thích được issuer và audience, chuyển sang [Q5](#c14q5) để xét tách access và refresh.

---

<a id="c14q5"></a>

### Q5. Refresh token

**Level** — Middle

**Liên kết với Q4** — Token hợp lệ vẫn hết hạn giữa hai thao tác của cùng người dùng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tách access và refresh với xoay vòng token.

**Interviewer hỏi**

Vì sao có hai loại token trong một phiên OAuth? Hai tab cùng dùng một refresh token chỉ được phép đổi một lần. Em xử lý thế nào và vì sao không gửi luôn refresh token tới từng API?

**Expected Answer**

Access token cấp quyền tới tài nguyên, còn refresh token được gửi cho máy chủ ủy quyền để xin access token mới. Một yêu cầu có thể bị từ chối vì token đã xoay vòng.

**Giải thích chi tiết**

Em sẽ điều phối một lần refresh đang chạy và cập nhật bộ token mới một cách nhất quán. Đây chỉ là cách gộp các lần gọi trong cùng một tab.

**Ví dụ thực hành**

```javascript
let refreshing;
async function refreshOnce() {
  if (!refreshing) {
    refreshing = renewAndStore().finally(() => { refreshing = undefined; });
  }
  return refreshing;
}
```

**Kiểm chứng** — Cho hai request hết hạn đồng thời và đếm số lần gọi endpoint đổi token.

**Key Points**

- Tách access và refresh
- Xoay vòng token

**Common Mistakes**

- Gửi refresh token kèm mọi API nghiệp vụ. Thông tin có khả năng gia hạn bị lộ cho nhiều thành phần không cần nó.

**Góc nhìn khi triển khai** — Để xử lý nhiều tab, cần phối hợp liên tab và đọc lại trạng thái sau khi lấy khóa, hoặc chuyển việc gia hạn về backend quản lý phiên.

**Follow-up Trigger** — Khi ứng viên đã giải thích được xoay vòng token, chuyển sang [Q6](#c14q6) để xét thu hồi và thời hạn.

---

<a id="c14q6"></a>

### Q6. Thu hồi token

**Level** — Senior

**Liên kết với Q5** — Quyền xin token mới và quyền sử dụng token cũ kết thúc ở hai thời điểm khác nhau.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thu hồi và thời hạn với độ trễ đồng bộ.

**Interviewer hỏi**

Đăng xuất có vô hiệu hóa ngay JWT đã phát không? Giả sử chỉ xóa token khỏi thiết bị đang đăng xuất.

**Expected Answer**

JWT được xác minh cục bộ có thể còn hợp lệ tới khi hết hạn nếu server không tra trạng thái thu hồi. Một bản token còn hiệu lực ở thiết bị khác vẫn có thể được chấp nhận.

**Giải thích chi tiết**

Em sẽ dùng access token ngắn hạn và kiểm tra trạng thái tập trung hoặc danh sách thu hồi khi cần hiệu lực tức thì. Đây là kiểm tra bổ sung sau xác minh JWT với quy ước bắt buộc jti và issuer.

**Ví dụ thực hành**

```java
boolean revoked(Jwt jwt) {
    String id = jwt.getId();
    return id == null || revokedIds.contains(jwt.getIssuer(), id);
}
```

**Kiểm chứng** — Đăng xuất rồi gọi lại bằng token cũ trên từng instance trước và sau mốc hết hạn.

**Key Points**

- Thu hồi và thời hạn
- Độ trễ đồng bộ

**Common Mistakes**

- Chỉ thu hồi refresh token rồi coi access token mất hiệu lực ngay. Access token hiện tại có vòng đời riêng.

**Góc nhìn khi triển khai** — Kho dùng chung giữ mỗi mục tới khi token hết hiệu lực kể cả sai lệch đồng hồ cho phép.

**Follow-up Trigger** — Khi ứng viên đã giải thích được độ trễ đồng bộ, đưa dữ kiện ở [Q7](#c14q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c14q7"></a>

### Q7. Ca thực tế · Phiên đăng nhập qua nhiều thiết bị

**Level** — Senior

**Liên kết với Q6** — Đưa độ trễ đồng bộ vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Hệ thống có 6 API xác minh JWT cục bộ.

**Vấn đề và bằng chứng** — Sau khi khóa tài khoản, token cũ còn dùng được 11 phút ở hai API.

**Ràng buộc** — Yêu cầu thu hồi trong 30 giây và không được phụ thuộc vô điều kiện vào một máy trung tâm.

**Interviewer hỏi**

Em chọn phương án nào và kiểm chứng giới hạn 30 giây ra sao?

**Expected Answer**

Em kiểm tra exp, độ lệch đồng hồ, cache quyết định và đường truyền sự kiện thu hồi. Xóa refresh token không tự loại JWT đã phát. Xác minh cục bộ với token dài hạn và không có thông tin mới không thể bảo đảm giới hạn đó.

**Giải thích chi tiết · Phương án và đánh đổi**

Có thể dùng trạng thái thu hồi có phiên bản, giới hạn độ cũ và từ chối thao tác nhạy cảm khi không xác nhận được. Introspection có cache ngắn đơn giản hóa chính sách nhưng tăng chi phí và phụ thuộc mạng.

**Key Points**

- Giới hạn độ cũ của thông tin thu hồi ngay cả khi mất kết nối.
- Đo khoảng chấp nhận sau thu hồi trên từng instance.

**Common Mistakes**

- Giả định sai — JWT đã ký luôn mất hiệu lực ngay khi đăng xuất.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Đo lần chấp nhận cuối trên cả sáu API với token cũ, gồm khi một instance mất luồng cập nhật và lúc khởi động lại.

## Conditional Follow-ups · C14

Đặt điểm rẽ tại [Q2](#c14q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “JWT nằm trong cookie tự gửi. Việc payload là JSON có ngăn trình duyệt gửi cookie không?”

  **Đáp án phản biện** — Định dạng payload không quyết định gửi cookie. Phải xét thuộc tính cookie, ngữ cảnh site và cách endpoint nhận request. Sau đó quay lại [Q2](#c14q2).

- **Trả lời thiếu** — “CORS chặn đọc phản hồi thì có chứng minh server chưa đổi trạng thái không?”

  **Ý cần bổ sung** — Không. Một số request có thể đã được gửi. Phải xác minh cơ chế chống CSRF ở thao tác thay đổi và quan sát server.

- **Trả lời đúng** — “Ứng dụng cần đăng nhập qua nhà cung cấp danh tính thì chọn gì?” Đối chiếu lời giải và ví dụ tại [Q3](#c14q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c14q7). Hỏi “Em chọn phương án nào và kiểm chứng giới hạn 30 giây ra sao?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C14

### Junior

- Giải thích được phiên server và bằng chứng từng request.
- Dự đoán hành vi của ví dụ tại [Q2](#c14q2) theo cookie tự động.

### Middle

- Lập luận được về OIDC và OAuth2 và issuer và audience khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Thử token hợp lệ, sai audience, sai issuer và hết hạn trong môi trường test.

### Senior

- Kiểm soát vòng đời thông tin đăng nhập và độ trễ thu hồi quyền.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Đo lần chấp nhận cuối trên cả sáu API với token cũ, gồm khi một instance mất luồng cập nhật và lúc khởi động lại.

### Red Flags

- Dùng email chưa xác minh làm khóa duy nhất cho mọi nhà cung cấp. Địa chỉ có thể thay đổi và danh tính từ hai issuer có thể bị gộp sai.
- Vẫn cho rằng JWT đã ký luôn mất hiệu lực ngay khi đăng xuất sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
