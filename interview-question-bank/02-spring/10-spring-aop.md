# Spring AOP

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c21"></a>

## Interview Chain 21 · Gắn đo đạc và audit vào checkout

**Mục tiêu** — Lần theo đường đi thật của lời gọi và thứ tự các interceptor.

**Kiến thức cần đánh giá** — Join point và pointcut · Proxy theo interface · Target trực tiếp · Annotation lúc chạy · Thứ tự advisor · Thời điểm future hoàn tất.

**Độ khó** — Junior → Middle → Senior

---

<a id="c21q1"></a>

### Q1. Join point và pointcut

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối join point và pointcut với advice và proceed.

**Interviewer hỏi**

Muốn đo thời gian mọi service mà không chèn log vào từng hàm, em thiết kế aspect thế nào?

**Expected Answer**

Em dùng AOP để gom phần đo thời gian. Mỗi lần thực thi phương thức phù hợp là một join point. Pointcut chọn những lần gọi cần đo, còn advice là đoạn mã thực hiện phép đo.

**Giải thích chi tiết**

Aspect đóng gói các phần đó lại. proceed chuyển quyền cho bước tiếp theo và chỉ được gọi một lần trong phép đo này. finally giúp ghi cả lần lỗi.

**Ví dụ thực hành**

```java
@Aspect
@Component
class TimingAspect {
    @Around("execution(public * com.shop.service..*.*(..))")
    public Object measure(ProceedingJoinPoint call) throws Throwable {
        long start = System.nanoTime();
        try { return call.proceed(); }
        finally { record(call.getSignature().getName(), System.nanoTime() - start); }
    }
}
```

**Kiểm chứng** — Gọi một hàm thành công và một hàm ném lỗi qua bean Spring. Kiểm tra có hai lần đo và caller vẫn nhận đúng ngoại lệ.

**Key Points**

- Join point và pointcut
- Advice và proceed

**Common Mistakes**

- Đo riêng nhánh thành công hoặc gọi proceed hai lần.

**Góc nhìn khi triển khai** — Hàm record phải đủ nhẹ và không để lỗi đo đạc che mất lỗi nghiệp vụ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được advice và proceed, chuyển sang [Q2](#c21q2) để xét proxy theo interface.

---

<a id="c21q2"></a>

### Q2. Proxy theo interface

**Level** — Middle

**Liên kết với Q1** — Để advice chạy, tham chiếu mà caller nhận phải hỗ trợ lời gọi đó.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối proxy theo interface với giới hạn kế thừa của CGLIB.

**Interviewer hỏi**

JDK dynamic proxy và CGLIB khác nhau ra sao khi inject theo kiểu cụ thể?

**Expected Answer**

JDK proxy triển khai interface nên em thường inject theo interface. CGLIB tạo lớp con của target để override phương thức.

**Giải thích chi tiết**

Phương thức private không thể override, còn phương thức final ngăn lớp con thay đổi hành vi. Nếu là JDK proxy bọc CardPayment thì phép instanceof CardPayment thường trả false dù lời gọi pay vẫn chạy mã của CardPayment. Spring AOP dựa trên proxy chặn lời gọi phương thức tới bean phù hợp. CGLIB không thể kế thừa lớp final. Trong ứng dụng Spring Boot, loại proxy thực tế còn phụ thuộc cấu hình, nên em xem bean tại runtime.

**Ví dụ thực hành**

```java
Payment payment = context.getBean(Payment.class);
System.out.println(AopUtils.isJdkDynamicProxy(payment));
System.out.println(AopUtils.isCglibProxy(payment));
System.out.println(payment instanceof CardPayment);
```

**Kiểm chứng** — Thử hai cấu hình proxyTargetClass và kiểm tra kiểu bean thật tại điểm inject.

**Key Points**

- Proxy theo interface
- Giới hạn kế thừa của CGLIB

**Common Mistakes**

- Ép mọi proxy về lớp cụ thể hoặc mong override phương thức private.

**Góc nhìn khi triển khai** — Không nên đoán loại proxy chỉ dựa vào việc lớp có interface.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giới hạn kế thừa của CGLIB, chuyển sang [Q3](#c21q3) để xét target trực tiếp.

---

<a id="c21q3"></a>

### Q3. Target trực tiếp

**Level** — Middle

**Liên kết với Q2** — Có proxy và phương thức public vẫn chưa chứng minh mọi lời gọi đều bị chặn.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối target trực tiếp với biên proxy.

**Interviewer hỏi**

Tại sao aspect ghi log được checkout nhưng bỏ qua validate bên trong?

**Expected Answer**

Khi caller giữ proxy, lời gọi checkout đi qua chuỗi interceptor rồi vào đối tượng thật. Tại đó this.validate() là lời gọi nội bộ.

**Giải thích chi tiết**

Dù validate public, proxy ngoài vẫn không nhận thêm lần gọi. Nếu validate cần một chính sách riêng như giao dịch hay phân quyền, em tách nó sang bean được inject.

**Ví dụ thực hành**

```java
@Service
class Checkout {
    public void checkout() { this.validate(); }
    public void validate() { /* kiểm tra giỏ hàng */ }
}
```

**Kiểm chứng** — Gắn bộ đếm cho validate. So số lần chạy khi gọi trực tiếp qua context và khi gọi checkout.

**Key Points**

- Target trực tiếp
- Biên proxy

**Common Mistakes**

- Cho rằng đổi từ JDK proxy sang CGLIB sẽ chặn được this.

**Góc nhìn khi triển khai** — Nếu nó chỉ là chi tiết nội bộ, đo cả checkout có thể đã đáp ứng nhu cầu và đơn giản hơn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được biên proxy, chuyển sang [Q4](#c21q4) để xét annotation lúc chạy.

---

<a id="c21q4"></a>

### Q4. Annotation lúc chạy

**Level** — Middle

**Liên kết với Q3** — Tách được thao tác qua proxy rồi, cần chỉ chọn những thao tác đáng audit.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối annotation lúc chạy với AfterReturning.

**Interviewer hỏi**

Tạo annotation ghi audit riêng cho hành động hoàn tiền thế nào?

**Expected Answer**

Em khai báo annotation có thời gian sống RUNTIME và dùng pointcut @annotation để lấy metadata thay vì suy đoán nghiệp vụ từ tên hàm. Với audit sau khi method trả về bình thường, có thể dùng AfterReturning.

**Giải thích chi tiết**

Một method có thể gắn @Audited("REFUND"). Method trả về bình thường chưa chắc database đã commit nếu transaction còn bao bên ngoài.

**Ví dụ thực hành**

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Audited { String value(); }

// Trong một @Aspect đã được đăng ký
@AfterReturning(value = "@annotation(tag)", argNames = "tag")
public void audit(Audited tag) { events.record(tag.value()); }
```

**Kiểm chứng** — Gây lỗi lúc commit sau khi method đã trả về và kiểm tra có phát nhầm sự kiện thành công hay không.

**Key Points**

- Annotation lúc chạy
- AfterReturning

**Common Mistakes**

- Đồng nhất trả về bình thường với đã commit.

**Góc nhìn khi triển khai** — Sự kiện buộc đi cùng thay đổi dữ liệu cần ranh giới giao dịch rõ ràng.

**Follow-up Trigger** — Khi ứng viên đã giải thích được AfterReturning, chuyển sang [Q5](#c21q5) để xét thứ tự advisor.

---

<a id="c21q5"></a>

### Q5. Thứ tự advisor

**Level** — Middle

**Liên kết với Q4** — Thời điểm audit quan sát thấy kết quả tùy vị trí trong chuỗi interceptor.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thứ tự advisor với transaction mới cho từng lần thử.

**Interviewer hỏi**

Cùng một method có retry và transaction thì thứ tự aspect ảnh hưởng gì?

**Expected Answer**

Em muốn mỗi lần thử lại bắt đầu với transaction còn dùng được. Nếu retry ở ngoài và transaction ở trong, mỗi lần gọi tiếp có thể mở giao dịch mới khi caller chưa có giao dịch.

**Giải thích chi tiết**

Nếu retry nằm trong transaction đã rollback-only thì thử lại cũng không cứu được commit. Khi cùng áp dụng trên một proxy, order nhỏ hơn thường vào trước và ra sau. Với transaction dạng proxy, interceptor lấy transaction trước khi gọi tiếp, sau đó quyết định commit hay rollback theo kết quả. Nếu caller đã có transaction và dùng REQUIRED, việc thay đổi thứ tự advice không tự cấp transaction độc lập.

**Ví dụ thực hành**

```java
@Configuration
@EnableTransactionManagement(order = 20)
class TxConfig {}

@Aspect
@Component
@Order(10)
class RetryAspect { /* around advice chọn đúng lỗi tạm thời */ }
```

**Kiểm chứng** — Cho lần ghi đầu xung đột rồi lần hai thành công. Log mốc mở và đóng transaction cho từng lượt để kiểm tra.

**Key Points**

- Thứ tự advisor
- Transaction mới cho từng lần thử

**Common Mistakes**

- Chỉ nhìn thứ tự annotation trên method để suy ra thứ tự thực thi.

**Góc nhìn khi triển khai** — Cấu hình này minh họa thứ tự, phần retry còn phải giới hạn số lần, chọn loại lỗi và xét tính an toàn khi lặp thao tác.

**Follow-up Trigger** — Khi ứng viên đã giải thích được transaction mới cho từng lần thử, chuyển sang [Q6](#c21q6) để xét thời điểm future hoàn tất.

---

<a id="c21q6"></a>

### Q6. Thời điểm future hoàn tất

**Level** — Senior

**Liên kết với Q5** — Bao đúng transaction vẫn có thể đo thiếu phần việc bất đồng bộ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thời điểm future hoàn tất với chi phí thu thập số đo.

**Interviewer hỏi**

Vì sao aspect báo API mất 2 ms trong khi người dùng chờ 800 ms?

**Expected Answer**

Nếu method trả CompletableFuture, đo quanh proceed có thể chỉ đo thời gian tạo tác vụ. Muốn biết thời gian hoàn tất em gắn callback vào kết quả, đồng thời tách thời gian nội bộ khỏi thời gian đi qua mạng.

**Giải thích chi tiết**

Trong advice thực tế phải xử lý cả lỗi đồng bộ trước khi future được trả về.

**Ví dụ thực hành**

```java
long start = System.nanoTime();
CompletableFuture<Order> result = service.loadAsync(id);
result.whenComplete((value, error) ->
    metrics.record(System.nanoTime() - start, error == null));
return result;
```

**Kiểm chứng** — Dùng future chưa hoàn tất, kiểm tra chưa có số đo cuối, sau đó completeExceptionally và xác nhận một mẫu lỗi được ghi.

**Key Points**

- Thời điểm future hoàn tất
- Chi phí thu thập số đo

**Common Mistakes**

- Đo thời gian trả future rồi gọi đó là độ trễ người dùng.

**Góc nhìn khi triển khai** — Chi phí AOP thường cần đo cùng logic của advice, đặc biệt nếu advice serialize dữ liệu hay ghi log đồng bộ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chi phí thu thập số đo, đưa dữ kiện ở [Q7](#c21q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c21q7"></a>

### Q7. Ca thực tế · Gắn đo đạc và audit vào checkout

**Level** — Senior

**Liên kết với Q6** — Đưa chi phí thu thập số đo vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Đội cần đo tổng thời gian hoàn tiền và số lần thử.

**Vấn đề và bằng chứng** — Dashboard báo 4 ms nhưng trace là 780 ms và một yêu cầu có hai log thành công.

**Ràng buộc** — Service trả future và có retry. Không được gửi lại lệnh hoàn tiền thật.

**Interviewer hỏi**

Em phân biệt lỗi đo đạc với xử lý trùng thế nào?

**Expected Answer**

Em nối trace ID với mã nghiệp vụ, lần gọi proxy, từng attempt và thời điểm future hoàn tất. Hai log có thể do hai advice hoặc do hai lần thực thi. Chỉ biên nhận độc lập ở cổng giả mới xác nhận số tác động.

**Giải thích chi tiết · Phương án và đánh đổi**

Đặt timer tổng ngoài retry và timer từng lượt ở trong, kết thúc theo callback. Gắn audit thành công với trạng thái đã xác nhận. Thêm chiều attempt hữu ích nhưng nhãn theo từng request sẽ làm tăng số chuỗi metric.

**Key Points**

- Phân biệt lần gọi logic, attempt và lần ghi nhận thành công.
- Đo đến khi future hoàn tất.

**Common Mistakes**

- Giả định sai — hai dòng log chắc chắn là hai lần hoàn tiền.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Dùng cổng giả lỗi lần đầu, thành công sau 780 ms ở lần hai. Kiểm tra một kết quả, hai attempt và một timer tổng.

## Conditional Follow-ups · C21

Đặt điểm rẽ tại [Q2](#c21q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Vì sao target là CardPayment mà ép JDK proxy về CardPayment vẫn thất bại?”

  **Đáp án phản biện** — Đối tượng caller giữ triển khai interface, không kế thừa lớp target. Kiểm tra kiểu thật của tham chiếu và inject theo hợp đồng. Sau đó quay lại [Q2](#c21q2).

- **Trả lời thiếu** — “Chuyển sang CGLIB có chặn được private hay final method không?”

  **Ý cần bổ sung** — Không thể override các phương thức đó qua lớp con. Cần thay đổi biên gọi hoặc dùng cơ chế khác nếu thực sự cần.

- **Trả lời đúng** — “Tại sao aspect ghi log được checkout nhưng bỏ qua validate bên trong?” Đối chiếu lời giải và ví dụ tại [Q3](#c21q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c21q7). Hỏi “Em phân biệt lỗi đo đạc với xử lý trùng thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C21

### Junior

- Giải thích được join point và pointcut và advice và proceed.
- Dự đoán hành vi của ví dụ tại [Q2](#c21q2) theo proxy theo interface.

### Middle

- Lập luận được về target trực tiếp và AfterReturning khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Gây lỗi lúc commit sau khi method đã trả về và kiểm tra có phát nhầm sự kiện thành công hay không.

### Senior

- Lần theo đường đi thật của lời gọi và thứ tự các interceptor.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Dùng cổng giả lỗi lần đầu, thành công sau 780 ms ở lần hai. Kiểm tra một kết quả, hai attempt và một timer tổng.

### Red Flags

- Cho rằng đổi từ JDK proxy sang CGLIB sẽ chặn được this.
- Vẫn cho rằng hai dòng log chắc chắn là hai lần hoàn tiền sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
