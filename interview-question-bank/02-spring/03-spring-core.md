# Spring Framework Core

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c07"></a>

## Interview Chain 07 · Lắp ghép các cổng thanh toán

**Mục tiêu** — Tìm nguyên nhân thiếu, thừa hoặc vòng lặp dependency.

**Kiến thức cần đánh giá** — IoC và DI · Stereotype · @Bean và @Component · Component scan · Autowiring · Phụ thuộc vòng.

**Độ khó** — Junior → Middle → Senior

---

<a id="c07q1"></a>

### Q1. IoC và DI

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối quyền tạo dependency với constructor injection.

**Interviewer hỏi**

Ai tạo các phụ thuộc của OrderService? Giả sử service tự new mail client.

**Expected Answer**

IoC giao quyền tạo và ghép đối tượng cho container. DI là cách cung cấp phụ thuộc từ ngoài vào. Client đó nằm ngoài cấu hình bean nên test dễ gửi thư thật.

**Giải thích chi tiết**

Em sẽ truyền MailSender qua constructor và để Spring chọn bean. MailSender ở ví dụ này là interface của ứng dụng với hai tham số chuỗi. Với một constructor duy nhất, Spring có thể tự chọn mà không cần @Autowired. Khác với field injection, constructor làm rõ những gì bắt buộc phải có và cho phép dùng field final. Test không cần dựng context để cấp các phụ thuộc đó.

**Ví dụ thực hành**

```java
@Service
class OrderService {
    private final MailSender mail;
    OrderService(MailSender mail) { this.mail = mail; }
    void confirm(String to) { mail.send(to, "Đã nhận đơn"); }
}
```

**Kiểm chứng** — Khởi tạo service bằng sender giả và kiểm tra thư nhận được.

**Key Points**

- Quyền tạo dependency
- Constructor injection

**Common Mistakes**

- Lấy ApplicationContext từ biến static. Service vẫn phụ thuộc vào container và giấu yêu cầu khởi tạo.

**Góc nhìn khi triển khai** — Trong unit test có thể truyền trực tiếp lambda để ghi lại người nhận.

**Follow-up Trigger** — Khi ứng viên đã giải thích được constructor injection, chuyển sang [Q2](#c07q2) để xét stereotype và component scan.

---

<a id="c07q2"></a>

### Q2. Stereotype

**Level** — Middle

**Liên kết với Q1** — Khi container chịu trách nhiệm tạo đối tượng, nó cần nhận diện các vai trò trong ứng dụng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối stereotype và component scan với hành vi riêng của repository.

**Interviewer hỏi**

Vì sao dùng @Service khi đã có @Component? Giả sử đổi @Service thành @Component ở lớp chỉ cần component scan.

**Expected Answer**

@Service làm rõ vai trò nghiệp vụ. @Repository đánh dấu lớp dữ liệu và hỗ trợ dịch ngoại lệ khi có hạ tầng tương ứng. Bean vẫn được phát hiện nếu bộ lọc không phụ thuộc stereotype.

**Giải thích chi tiết**

Em sẽ đặt @Controller ở lớp web, @Service ở nghiệp vụ và khai báo giao dịch tại use case cần thiết.

**Ví dụ thực hành**

```java
@Repository
class CustomerStore { /* truy cập dữ liệu */ }

@Service
class RegisterCustomer {
    @Transactional
    public void register(CustomerForm form) { /* ghi khách và hồ sơ */ }
}
```

**Kiểm chứng** — Kiểm tra bean được tìm thấy và gây lỗi giữa hai lần ghi để quan sát rollback.

**Key Points**

- Stereotype và component scan
- Hành vi riêng của repository

**Common Mistakes**

- Dùng @Service để tự mở transaction. Annotation này không tự khai báo ranh giới giao dịch.

**Góc nhìn khi triển khai** — Nếu cần dịch ngoại lệ của công nghệ lưu trữ sang DataAccessException thì còn cần bộ hậu xử lý dịch ngoại lệ và translator phù hợp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được hành vi riêng của repository, chuyển sang [Q3](#c07q3) để xét đăng ký qua factory.

---

<a id="c07q3"></a>

### Q3. @Bean và @Component

**Level** — Middle

**Liên kết với Q2** — Client thư viện ngoài lại không cho phép thêm stereotype vào lớp.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối đăng ký qua factory với phát hiện lớp tự động.

**Interviewer hỏi**

Đăng ký client của thư viện bên ngoài bằng gì? Giả sử vừa scan một lớp vừa tạo thêm bean cùng kiểu tên khác.

**Expected Answer**

@Bean cho phép tự gọi factory hoặc constructor trong cấu hình. @Component tiện cho lớp mình kiểm soát và được scan. Inject theo kiểu đơn thuần có thể gặp nhiều ứng viên.

**Giải thích chi tiết**

Em sẽ giữ một nguồn đăng ký cho mỗi mục đích và đặt tên rõ khi có nhiều client.

**Ví dụ thực hành**

```java
@Configuration
class ClientConfig {
    @Bean
    HttpClient partnerClient() {
        return HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2)).build();
    }
}
```

**Kiểm chứng** — Liệt kê getBeansOfType và kiểm tra endpoint thực của từng client.

**Key Points**

- Đăng ký qua factory
- Phát hiện lớp tự động

**Common Mistakes**

- Bật cho phép ghi đè tên bean. Hai bean khác tên vẫn cùng tồn tại.

**Góc nhìn khi triển khai** — HttpClient thuộc JDK. @Bean cho phép cấu hình nó mà không sửa thư viện. connectTimeout chỉ giới hạn giai đoạn kết nối.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phát hiện lớp tự động, chuyển sang [Q4](#c07q4) để xét package gốc.

---

<a id="c07q4"></a>

### Q4. Component scan

**Level** — Middle

**Liên kết với Q3** — Có khai báo bean chưa đủ nếu cấu hình chứa nó nằm ngoài phạm vi scan.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối package gốc với đăng ký module.

**Interviewer hỏi**

Tại sao có annotation mà Spring vẫn không tìm thấy bean? Giả sử service nằm ở package ngang hàng với package gốc được quét.

**Expected Answer**

Quá trình scan chỉ xét package nằm trong phạm vi cấu hình và các lớp thỏa bộ lọc. Định nghĩa của service có thể không được đăng ký.

**Giải thích chi tiết**

Em sẽ đặt lớp cấu hình ở package cha phù hợp hoặc import cấu hình module cụ thể. Hai marker là kiểu rỗng nằm tại gốc từng package.

**Ví dụ thực hành**

```java
@Configuration
@ComponentScan(basePackageClasses = {OrderMarker.class, StockMarker.class})
class AppConfig {}
```

**Kiểm chứng** — Nạp riêng module và kiểm tra tên bean cùng các dependency được tạo.

**Key Points**

- Package gốc
- Đăng ký module

**Common Mistakes**

- Quét toàn bộ classpath từ package mặc định. Dễ nạp cả cấu hình không liên quan và làm khởi động chậm.

**Góc nhìn khi triển khai** — Tham chiếu kiểu giúp IDE cập nhật cấu hình khi di chuyển package.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đăng ký module, chuyển sang [Q5](#c07q5) để xét phân giải theo kiểu.

---

<a id="c07q5"></a>

### Q5. Autowiring

**Level** — Middle

**Liên kết với Q4** — Mở rộng phạm vi scan có thể biến lỗi thiếu bean thành lỗi nhiều ứng viên.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phân giải theo kiểu với qualifier và primary.

**Interviewer hỏi**

Spring chọn một dependency giữa nhiều ứng viên thế nào? Giả sử hai PaymentGateway ngang nhau và điểm inject không phân biệt tên.

**Expected Answer**

Spring xét kiểu rồi dùng các dấu hiệu như @Qualifier và @Primary để phân giải. Khởi tạo có thể thất bại với NoUniqueBeanDefinitionException.

**Giải thích chi tiết**

Em sẽ dùng qualifier theo kênh thanh toán và constructor duy nhất để thể hiện dependency bắt buộc. Tên card phải tương ứng bean hoặc qualifier được khai báo. Với @Autowired, bộ xử lý của Spring xác định dependency tại điểm inject, tìm các bean phù hợp và áp dụng điều kiện chọn. Khi không còn một lựa chọn rõ ràng cho tham số đơn bắt buộc, quá trình khởi tạo thất bại.

**Ví dụ thực hành**

```java
@Service
class Checkout {
    private final PaymentGateway gateway;
    Checkout(@Qualifier("card") PaymentGateway gateway) {
        this.gateway = gateway;
    }
}
```

**Kiểm chứng** — Nạp cả hai bean rồi xác nhận chỉ gateway mong đợi nhận lệnh.

**Key Points**

- Phân giải theo kiểu
- Qualifier và primary

**Common Mistakes**

- Đặt cả hai làm @Primary. Vẫn có hai lựa chọn ưu tiên ngang nhau.

**Góc nhìn khi triển khai** — Nếu chuyển sang danh sách toàn bộ gateway, cần thêm bước chọn kênh theo từng đơn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được qualifier và primary, chuyển sang [Q6](#c07q6) để xét chu trình constructor.

---

<a id="c07q6"></a>

### Q6. Phụ thuộc vòng

**Level** — Senior

**Liên kết với Q5** — Dù đã chọn đúng từng bean, đồ thị vẫn có thể không có thứ tự khởi tạo hợp lệ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chu trình constructor với điều phối một chiều.

**Interviewer hỏi**

Vì sao hai constructor phụ thuộc lẫn nhau gây lỗi? Giả sử OrderService cần StockService và StockService lại cần OrderService ngay lúc tạo.

**Expected Answer**

Muốn tạo A phải có B hoàn chỉnh trong khi B cũng cần A trước khi tồn tại. Container không tìm được điểm bắt đầu để thỏa cả hai constructor.

**Giải thích chi tiết**

Em sẽ tách phần điều phối đặt hàng ra bean thứ ba phụ thuộc cả hai service. Đồ thị bây giờ đi một chiều từ PlaceOrder tới hai thành phần.

**Ví dụ thực hành**

```java
@Service
class PlaceOrder {
    private final Orders orders;
    private final Stock stock;
    PlaceOrder(Orders orders, Stock stock) {
        this.orders = orders; this.stock = stock;
    }
    @Transactional
    public void run(Item item) { stock.reserve(item); orders.create(item); }
}
```

**Kiểm chứng** — Nạp context và chạy cả luồng đặt hàng lẫn hoàn tồn độc lập.

**Key Points**

- Chu trình constructor
- Điều phối một chiều

**Common Mistakes**

- Thêm @Lazy rồi gọi dependency ngay trong constructor. Proxy lại phải lấy bean thật trong lúc vòng khởi tạo chưa kết thúc.

**Góc nhìn khi triển khai** — Transaction cục bộ chỉ đủ nếu hai thao tác cùng tham gia tài nguyên giao dịch phù hợp.

**Follow-up Trigger** — Khi ứng viên đã giải thích được điều phối một chiều, đưa dữ kiện ở [Q7](#c07q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c07q7"></a>

### Q7. Ca thực tế · Lắp ghép các cổng thanh toán

**Level** — Senior

**Liên kết với Q6** — Đưa điều phối một chiều vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Checkout dùng hai cổng trả tiền, mỗi cửa hàng chỉ dùng một cổng.

**Vấn đề và bằng chứng** — Bản thử nghiệm khởi động được nhưng 14 đơn đều đi qua cổng mặc định.

**Ràng buộc** — Tên bean theo môi trường khác nhau, không được thử thanh toán thật.

**Interviewer hỏi**

Em kiểm tra wiring và quyết định chọn kênh ở đâu?

**Expected Answer**

Em truy lần lượt danh sách bean, qualifier của constructor và mã chọn kênh theo shop. Một bean được đánh dấu primary có thể làm ứng dụng chạy nhưng lựa chọn sai nghiệp vụ. Cũng có thể cấu hình shop bị thiếu.

**Giải thích chi tiết · Phương án và đánh đổi**

Nếu chọn theo cấu hình triển khai thì inject một bean có qualifier rõ. Nếu thay đổi theo từng đơn thì inject registry và báo lỗi khi thiếu kênh. Registry linh hoạt hơn nhưng cần kiểm tra tên trùng khi khởi động.

**Key Points**

- Phân biệt chọn bean lúc khởi động và chọn kênh lúc nhận đơn.
- Không dùng cổng mặc định khi thiếu cấu hình bắt buộc.

**Common Mistakes**

- Giả định sai — khởi động được chứng minh cổng thanh toán đúng.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Dùng hai gateway giả, hai shop và một shop thiếu cấu hình. Đếm số lệnh từng gateway nhận.

## Conditional Follow-ups · C07

Đặt điểm rẽ tại [Q2](#c07q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Đổi @Service thành @Component có tự làm mất giao dịch hay không?”

  **Đáp án phản biện** — Nếu vẫn scan được bean và transaction advisor vẫn áp dụng, thay stereotype đơn thuần không xóa @Transactional. Phải kiểm tra cả pointcut tùy chỉnh. Sau đó quay lại [Q2](#c07q2).

- **Trả lời thiếu** — “Nếu đổi @Repository thành @Component thì tính năng nào có thể bị ảnh hưởng?”

  **Ý cần bổ sung** — Cơ chế dịch ngoại lệ theo stereotype có thể không còn áp dụng khi hạ tầng dịch ngoại lệ đã được bật.

- **Trả lời đúng** — “Đăng ký client của thư viện bên ngoài bằng gì?” Đối chiếu lời giải và ví dụ tại [Q3](#c07q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c07q7). Hỏi “Em kiểm tra wiring và quyết định chọn kênh ở đâu?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C07

### Junior

- Giải thích được quyền tạo dependency và constructor injection.
- Dự đoán hành vi của ví dụ tại [Q2](#c07q2) theo stereotype và component scan.

### Middle

- Lập luận được về đăng ký qua factory và đăng ký module khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Nạp riêng module và kiểm tra tên bean cùng các dependency được tạo.

### Senior

- Tìm nguyên nhân thiếu, thừa hoặc vòng lặp dependency.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Dùng hai gateway giả, hai shop và một shop thiếu cấu hình. Đếm số lệnh từng gateway nhận.

### Red Flags

- Bật cho phép ghi đè tên bean. Hai bean khác tên vẫn cùng tồn tại.
- Vẫn cho rằng khởi động được chứng minh cổng thanh toán đúng sau khi xem dữ kiện trái chiều.

<a id="c08"></a>

## Interview Chain 08 · Khởi tạo và sử dụng bean xuất báo cáo

**Mục tiêu** — Theo dõi thời điểm tạo bean và ranh giới dùng chung giữa nhiều request.

**Kiến thức cần đánh giá** — ApplicationContext · Vòng đời bean · @Configuration · Bean scope · Prototype · Proxy của bean.

**Độ khó** — Junior → Middle → Senior

---

<a id="c08q1"></a>

### Q1. ApplicationContext

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối BeanFactory và context với thời điểm refresh.

**Interviewer hỏi**

ApplicationContext bổ sung gì cho BeanFactory? Giả sử context khởi tạo singleton thông thường không lazy có dependency bị thiếu.

**Expected Answer**

BeanFactory cung cấp cơ chế quản lý bean, còn context tích hợp thêm sự kiện, tài nguyên và xử lý cấu hình. Quá trình refresh có thể thất bại trước khi nhận request.

**Giải thích chi tiết**

Em sẽ khởi tạo sớm thành phần bắt buộc và trì hoãn thành phần tùy chọn đắt tiền. Constructor của context này thực hiện refresh.

**Ví dụ thực hành**

```java
try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
    var service = ctx.getBean(OrderService.class);
    service.confirm("test@example.org");
}
```

**Kiểm chứng** — Khởi động context thiếu bean bắt buộc và xem nguyên nhân sâu nhất.

**Key Points**

- BeanFactory và context
- Thời điểm refresh

**Common Mistakes**

- Bật lazy cho mọi bean. Lỗi cấu hình có thể chỉ lộ ra khi khách gọi lần đầu.

**Góc nhìn khi triển khai** — Nếu thiếu MailSender bắt buộc thì chương trình có thể chưa tới dòng getBean.

**Follow-up Trigger** — Khi ứng viên đã giải thích được thời điểm refresh, chuyển sang [Q2](#c08q2) để xét thời điểm inject.

---

<a id="c08q2"></a>

### Q2. Vòng đời bean

**Level** — Middle

**Liên kết với Q1** — Một lần refresh cần khởi tạo đúng thứ tự từng bean trước khi phục vụ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thời điểm inject với callback khởi tạo và hủy.

**Interviewer hỏi**

Khi nào bean sẵn sàng dùng các trường được inject? Giả sử constructor truy cập trường dùng field injection.

**Expected Answer**

Sau khi tạo đối tượng, Spring điền phụ thuộc rồi gọi các bước khởi tạo như @PostConstruct trước khi hoàn tất bean. Trường đó có thể vẫn là null.

**Giải thích chi tiết**

Em sẽ dùng constructor injection và gắn việc đóng tài nguyên với @PreDestroy cho singleton. Ví dụ giả định loader sở hữu vòng đời tài nguyên. Trong luồng thông thường, Spring tạo instance, điền dependency, chạy các callback nhận thông tin container nếu có, xử lý trước khởi tạo, các callback init và xử lý sau khởi tạo. Một số bean có thể được tạo muộn theo scope hoặc lazy.

**Ví dụ thực hành**

```java
@Component
class CatalogLoader {
    private final Catalog catalog;
    CatalogLoader(Catalog catalog) { this.catalog = catalog; }
    @PostConstruct void load() { catalog.load(); }
    @PreDestroy void close() { catalog.close(); }
}
```

**Kiểm chứng** — Tạo rồi đóng context và ghi lại thứ tự khởi tạo, sử dụng, giải phóng.

**Key Points**

- Thời điểm inject
- Callback khởi tạo và hủy

**Common Mistakes**

- Khởi chạy worker dài hạn ngay trong constructor. Worker có thể nhìn thấy đối tượng chưa khởi tạo xong.

**Góc nhìn khi triển khai** — Nếu Catalog đã tự đóng khi context dừng, không nên đóng lặp ở loader.

**Follow-up Trigger** — Khi ứng viên đã giải thích được callback khởi tạo và hủy, chuyển sang [Q3](#c08q3) để xét proxyBeanMethods.

---

<a id="c08q3"></a>

### Q3. @Configuration

**Level** — Middle

**Liên kết với Q2** — Khởi tạo tài nguyên đắt tiền hai lần có thể đến từ cách gọi factory.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối proxyBeanMethods với phân giải qua tham số.

**Interviewer hỏi**

Gọi chéo hai phương thức @Bean có luôn dùng bean đã đăng ký không? Sau khi đặt proxyBeanMethods = false, hai phương thức cùng gọi trực tiếp dataSource(). Chỉ cần dataSource() có @Bean thì cả hai vẫn dùng cùng pool chứ?

**Expected Answer**

Trong cấu hình đầy đủ có proxyBeanMethods, Spring có thể chặn lời gọi giữa các phương thức để lấy bean từ container. Có thể hình thành nhiều pool dù chỉ định đăng ký một.

**Giải thích chi tiết**

Em sẽ khai báo DataSource làm tham số của phương thức tạo repository. Cả hai tham số được container phân giải.

**Ví dụ thực hành**

```java
@Configuration(proxyBeanMethods = false)
class StoreConfig {
    @Bean Store store(DataSource ds) { return new Store(ds); }
    @Bean Audit audit(DataSource ds) { return new Audit(ds); }
}
```

**Kiểm chứng** — Đối chiếu instance được inject với bean trong context và đếm số pool.

**Key Points**

- ProxyBeanMethods
- Phân giải qua tham số

**Common Mistakes**

- Tin rằng @Bean biến mọi lời gọi Java thành tra cứu container. Ở chế độ lite lời gọi trực tiếp vẫn chạy thân hàm bình thường.

**Góc nhìn khi triển khai** — Khi chỉ có một DataSource singleton, hai đối tượng dùng cùng pool mà không cần gọi chéo factory.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phân giải qua tham số, chuyển sang [Q4](#c08q4) để xét singleton theo container.

---

<a id="c08q4"></a>

### Q4. Bean scope

**Level** — Middle

**Liên kết với Q3** — Dùng lại một bean lại đặt ra câu hỏi về trạng thái chia sẻ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối singleton theo container với dữ liệu theo request.

**Interviewer hỏi**

Singleton trong Spring có phạm vi bao lớn? Giả sử controller lưu userId hiện tại vào field.

**Expected Answer**

Mỗi định nghĩa singleton có một instance trong container quản lý nó, nhiều request có thể dùng chung. Request đến sau có thể ghi đè ID khi request trước còn xử lý.

**Giải thích chi tiết**

Em sẽ giữ userId trong biến cục bộ hoặc bean request scope. Cùng một singleton có thể nhận hai lời gọi chồng lên nhau. Nếu request A gán userId rồi bị tạm dừng, request B có thể ghi đè trước khi A dùng tới. Chuyển sang biến cục bộ giúp mỗi lần gọi giữ tham chiếu riêng.

**Ví dụ thực hành**

```java
@GetMapping("/me")
Profile me(Principal principal) {
    String userId = principal.getName();
    return profiles.find(userId);
}
```

**Kiểm chứng** — Cho hai request xen kẽ với hai ID khác nhau và đối chiếu từng response.

**Key Points**

- Singleton theo container
- Dữ liệu theo request

**Common Mistakes**

- Đổi field thành volatile. Khả năng nhìn thấy thay đổi không tạo vùng dữ liệu riêng cho mỗi yêu cầu.

**Góc nhìn khi triển khai** — Biến userId chỉ thuộc một lần gọi. profiles cũng phải tránh lưu trạng thái thay đổi theo từng người dùng trong field dùng chung.

**Follow-up Trigger** — Khi ứng viên đã giải thích được dữ liệu theo request, chuyển sang [Q5](#c08q5) để xét thời điểm cấp prototype.

---

<a id="c08q5"></a>

### Q5. Prototype

**Level** — Middle

**Liên kết với Q4** — Khi một phần dữ liệu cần tạo mới, scope của dependency và nơi giữ nó khác nhau.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thời điểm cấp prototype với quyền dọn tài nguyên.

**Interviewer hỏi**

Inject prototype vào singleton có tạo mới mỗi lần gọi không? Giả sử hai lần xuất báo cáo dùng cùng bộ đệm prototype đã inject.

**Expected Answer**

Container giải quyết dependency trực tiếp lúc tạo singleton nên tham chiếu đó thường được giữ suốt đời bean. Nội dung của lần trước có thể lẫn sang lần sau.

**Giải thích chi tiết**

Em sẽ xin instance mới qua ObjectProvider.getObject mỗi lần xuất và tự đóng tài nguyên prototype. Exporter nhận `Supplier<ReportBuffer>` và gọi get() bên trong mỗi lần export.

**Ví dụ thực hành**

```java
@Bean
@Scope("prototype")
ReportBuffer buffer() { return new ReportBuffer(); }

@Bean
Exporter exporter(ObjectProvider<ReportBuffer> buffers) {
    return new Exporter(buffers::getObject);
}
```

**Kiểm chứng** — So identity hai bộ đệm và nội dung hai báo cáo liên tiếp.

**Key Points**

- Thời điểm cấp prototype
- Quyền dọn tài nguyên

**Common Mistakes**

- Đặt @Scope prototype lên cả controller mà không xem nơi giữ nó. Bean khác vẫn có thể giữ lâu hơn vòng đời mong muốn.

**Góc nhìn khi triển khai** — Nếu gọi getObject ngay tại factory thì chỉ lấy một bản.

**Follow-up Trigger** — Khi ứng viên đã giải thích được quyền dọn tài nguyên, chuyển sang [Q6](#c08q6) để xét BeanPostProcessor.

---

<a id="c08q6"></a>

### Q6. Proxy của bean

**Level** — Senior

**Liên kết với Q5** — Tham chiếu được cấp có thể là proxy, đặc biệt khi muốn đo cả lần khởi tạo.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối BeanPostProcessor với biên chặn lời gọi.

**Interviewer hỏi**

Spring gắn hành vi AOP vào bean ở bước nào? Giả sử @PostConstruct gọi phương thức được gắn advice trên chính đối tượng.

**Expected Answer**

Trong luồng khởi tạo thông thường một BeanPostProcessor có thể trả proxy bọc bean sau bước khởi tạo. Lời gọi có thể tới thẳng target trước khi proxy sẵn sàng.

**Giải thích chi tiết**

Em sẽ đưa hành vi cần advice sang bean khác và gọi qua tham chiếu được inject. Kết quả true chỉ xác nhận có proxy.

**Ví dụ thực hành**

```java
var bean = context.getBean(Billing.class);
System.out.println(AopUtils.isAopProxy(bean));
System.out.println(AopUtils.getTargetClass(bean));
```

**Kiểm chứng** — Ghi nhận số lần advice chạy khi gọi từ context và khi tự gọi.

**Key Points**

- BeanPostProcessor
- Biên chặn lời gọi

**Common Mistakes**

- Gọi thủ công bằng this sau khi khởi động. this vẫn trỏ tới target bên trong lời gọi thông thường.

**Góc nhìn khi triển khai** — Để biết advice cụ thể có chạy, em còn kiểm tra tác động thực tế của lần gọi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được biên chặn lời gọi, đưa dữ kiện ở [Q7](#c08q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c08q7"></a>

### Q7. Ca thực tế · Khởi tạo và sử dụng bean xuất báo cáo

**Level** — Senior

**Liên kết với Q6** — Đưa biên chặn lời gọi vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Bộ xuất báo cáo dùng hai request cùng lúc trên singleton service.

**Vấn đề và bằng chứng** — Khoảng 1% tệp có dòng của khách khác. Log cho thấy hai request dùng cùng mã định danh bộ đệm.

**Ràng buộc** — Không được khóa toàn bộ tiến trình xuất và không được đưa dữ liệu thật vào log.

**Interviewer hỏi**

Em chứng minh lỗi nằm ở scope hay ở dữ liệu truy vấn bằng cách nào?

**Expected Answer**

Em dừng xuất bị ảnh hưởng và tái hiện với hai tenant giả. Em kiểm tra ID tại đầu truy vấn và identity của buffer sau khi inject. Nếu truy vấn đã sai thì thay scope không giải quyết được.

**Giải thích chi tiết · Phương án và đánh đổi**

Dùng buffer cục bộ cho mỗi lần xuất nếu không cần vòng đời Spring. Nếu buffer phải được cấu hình bởi container thì dùng provider. Đổi sang prototype mà singleton vẫn giữ cùng tham chiếu sẽ không có tác dụng.

**Key Points**

- Cô lập dữ liệu ở cả truy vấn và vùng đệm.
- Thử xen kẽ request và đường lỗi.

**Common Mistakes**

- Giả định sai — prototype luôn cấp mới ở mọi lần gọi.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Xen kẽ hai lần xuất bằng latch rồi so tập ID từng tệp, kể cả khi lần đầu ném lỗi.

## Conditional Follow-ups · C08

Đặt điểm rẽ tại [Q2](#c08q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Ngay đầu constructor, ai đã có cơ hội gán một field @Autowired chưa?”

  **Đáp án phản biện** — Spring phải có instance trước khi điền field. Dùng tham số constructor nếu cần dependency ngay lúc đối tượng ra đời. Sau đó quay lại [Q2](#c08q2).

- **Trả lời thiếu** — “Khi nào nên dùng PostConstruct thay cho constructor?”

  **Ý cần bổ sung** — Dùng cho bước khởi tạo cần dependency đã được gán. Không mặc định lời gọi nội bộ trong callback đi qua proxy hoàn chỉnh.

- **Trả lời đúng** — “Gọi chéo hai phương thức @Bean có luôn dùng bean đã đăng ký không?” Đối chiếu lời giải và ví dụ tại [Q3](#c08q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c08q7). Hỏi “Em chứng minh lỗi nằm ở scope hay ở dữ liệu truy vấn bằng cách nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C08

### Junior

- Giải thích được BeanFactory và context và thời điểm refresh.
- Dự đoán hành vi của ví dụ tại [Q2](#c08q2) theo thời điểm inject.

### Middle

- Lập luận được về proxyBeanMethods và dữ liệu theo request khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Cho hai request xen kẽ với hai ID khác nhau và đối chiếu từng response.

### Senior

- Theo dõi thời điểm tạo bean và ranh giới dùng chung giữa nhiều request.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Xen kẽ hai lần xuất bằng latch rồi so tập ID từng tệp, kể cả khi lần đầu ném lỗi.

### Red Flags

- Tin rằng @Bean biến mọi lời gọi Java thành tra cứu container. Ở chế độ lite lời gọi trực tiếp vẫn chạy thân hàm bình thường.
- Vẫn cho rằng prototype luôn cấp mới ở mọi lần gọi sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
