# 50 câu hỏi phỏng vấn Spring Boot thường gặp

Mỗi câu bắt đầu bằng ý chính để bạn tập trả lời miệng. Các ví dụ dùng Java 17+, Spring Boot 3.x và Spring MVC, lược bỏ import và những phần không liên quan. Các đoạn code độc lập với nhau.

| Câu | Chủ đề |
| --- | --- |
| 01–10 | [Khởi động và tự động cấu hình](#boot) |
| 11–20 | [Spring Bean và Dependency Injection](#beans) |
| 21–28 | [Cấu hình theo môi trường](#config) |
| 29–36 | [Spring MVC và REST API](#web) |
| 37–44 | [JPA và transaction](#data) |
| 45–50 | [Kiểm thử và vận hành](#ops) |

<a id="boot"></a>

## Khởi động và tự động cấu hình

### 1. Spring Boot là gì? Khác gì với Spring Framework?

Spring Framework cung cấp các thành phần nền tảng như quản lý đối tượng, xử lý HTTP và transaction. Spring Boot xây dựng trên nền tảng đó, cung cấp cấu hình mặc định và cách đóng gói để ứng dụng chạy được với ít thiết lập ban đầu.

Ví dụ, để làm REST API, bạn có thể thêm `spring-boot-starter-web`, viết controller rồi chạy hàm `main()`. Boot sẽ thiết lập Spring MVC và máy chủ web nhúng nếu đủ điều kiện.

### 2. Starter là gì? Có phải starter tự tạo bean không?

Starter là một dependency tập hợp các thư viện thường dùng chung cho một tính năng. Ví dụ, `spring-boot-starter-data-jpa` kéo theo Spring Data JPA và Hibernate.

Hãy tách hai bước khi trả lời. Starter đưa thư viện vào dự án. Auto-configuration kiểm tra các thư viện và cấu hình hiện có để quyết định tạo bean nào.

### 3. Tại sao nhiều dependency trong pom.xml không cần ghi version?

Khi dùng `spring-boot-starter-parent` hoặc import BOM `spring-boot-dependencies`, Maven có sẵn danh sách phiên bản mà Spring Boot quản lý. Các thư viện trong danh sách đó có thể bỏ thẻ `<version>`.

BOM chỉ quản lý phiên bản. Muốn dùng một thư viện, dự án vẫn cần khai báo dependency hoặc nhận nó qua dependency khác.

### 4. @SpringBootApplication bao gồm những annotation nào?

Ba annotation chính có các vai trò sau.

- `@SpringBootConfiguration` đánh dấu lớp cấu hình chính của ứng dụng.
- `@EnableAutoConfiguration` bật cơ chế tự động cấu hình.
- `@ComponentScan` tìm các component từ package chứa lớp chính xuống các package con theo mặc định.

```java
@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
```

### 5. Điều gì xảy ra khi gọi SpringApplication.run()?

Boot chuẩn bị môi trường cấu hình, tạo `ApplicationContext`, đọc các định nghĩa bean và khởi tạo những singleton cần tạo ngay. Với ứng dụng web nhúng, máy chủ cũng được khởi động trong quá trình này.

Sau khi context khởi tạo xong, Boot gọi các runner. Khi chúng hoàn tất thành công, Boot phát `ApplicationReadyEvent`. Vì vậy một runner chạy quá lâu có thể làm ứng dụng chậm sẵn sàng nhận lưu lượng.

### 6. Auto-configuration hoạt động như thế nào?

Boot đọc danh sách các lớp cấu hình có sẵn rồi kiểm tra điều kiện của từng lớp và từng bean. Điều kiện có thể dựa vào thư viện, thuộc tính cấu hình hoặc bean mà bạn đã khai báo.

Ví dụ, khi có JDBC và cơ sở dữ liệu nhúng H2 trên classpath, Boot có thể tạo `DataSource` mà bạn chưa cần nhập URL. Nếu đã có bean `DataSource` do bạn khai báo, cấu hình mặc định tương ứng sẽ nhường chỗ.

### 7. @ConditionalOnClass, @ConditionalOnMissingBean và @ConditionalOnProperty khác nhau thế nào?

| Annotation | Điều kiện cần kiểm tra |
| --- | --- |
| `@ConditionalOnClass` | Có lớp được chỉ định trên classpath không? |
| `@ConditionalOnMissingBean` | Context còn thiếu bean phù hợp không? |
| `@ConditionalOnProperty` | Thuộc tính cấu hình có thỏa điều kiện đặt ra không? |

Ví dụ sau nằm trong một lớp auto-configuration. Boot chỉ cung cấp đồng hồ UTC khi tính năng được bật và chưa có bean `Clock`.

```java
@Bean
@ConditionalOnMissingBean(Clock.class)
@ConditionalOnProperty(name = "shop.clock.enabled", havingValue = "true")
Clock shopClock() {
    return Clock.systemUTC();
}
```

### 8. Làm sao biết vì sao Boot không tạo một bean như mong đợi?

Chạy ứng dụng với `--debug` rồi tìm tên lớp auto-configuration trong **Conditions Evaluation Report**. Phần *Negative matches* cho biết điều kiện nào chưa thỏa.

Ví dụ, nếu báo đã có bean cùng kiểu, hãy tìm nơi khai báo bean đó. Nếu bean bị thiếu là một `@Service` tự viết, hãy kiểm tra phạm vi quét package và profile trước.

### 9. Embedded Tomcat là gì? Làm sao đổi cổng?

Tomcat nhúng là máy chủ web được đóng gói cùng ứng dụng. Khi chạy file JAR thực thi bằng `java -jar shop.jar`, ứng dụng tự khởi động Tomcat nếu đó là máy chủ được chọn.

Đặt `server.port=8081` trong `application.properties` để đổi cổng. Khi kiểm thử, `server.port=0` để hệ điều hành chọn một cổng trống.

### 10. Làm thế nào để tạo starter dùng chung cho nhiều dự án?

Tạo lớp `@AutoConfiguration` cung cấp các bean mặc định, thêm điều kiện để ứng dụng có thể tùy chỉnh, rồi đăng ký tên lớp đầy đủ trong file sau của thư viện.

```text
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

Module starter khai báo dependency tới phần auto-configuration và các thư viện cần dùng. Ví dụ, một starter gửi email nên được kiểm thử cả khi ứng dụng tự khai báo `MailClient` và khi ứng dụng dùng client mặc định.

<a id="beans"></a>

## Spring Bean và Dependency Injection

### 11. IoC và Dependency Injection liên quan gì đến nhau?

IoC (Inversion of Control) là nguyên tắc giao quyền tạo và kết nối các đối tượng cho container. Dependency Injection (DI) là cách thực hiện nguyên tắc đó bằng việc đưa các đối tượng cần thiết vào lớp sử dụng chúng.

Ví dụ, `OrderService` nhận `OrderRepository` qua constructor. Khi chạy thật, Spring truyền repository vào. Khi viết unit test, bạn có thể tự truyền một đối tượng giả lập.

### 12. Spring Bean là gì? ApplicationContext dùng để làm gì?

Bean là đối tượng do Spring quản lý. `ApplicationContext` là container quản lý các bean, kết nối chúng với nhau và cung cấp thêm các chức năng như đọc cấu hình, phát sự kiện.

Nếu bạn tự gọi `new OrderService(...)` bên ngoài container, đối tượng đó sẽ không tự được áp dụng các tính năng dựa trên proxy như `@Transactional`.

### 13. @Component, @Service, @Repository và @Controller khác nhau thế nào?

Cả bốn đều có thể được phát hiện khi Spring quét component. Tên annotation thể hiện vai trò của lớp.

| Annotation | Vai trò |
| --- | --- |
| `@Component` | Thành phần dùng chung, ví dụ bộ chuyển đổi dữ liệu |
| `@Service` | Xử lý nghiệp vụ, ví dụ tính phí giao hàng |
| `@Repository` | Truy cập dữ liệu, hỗ trợ chuyển đổi ngoại lệ của công nghệ lưu trữ sang hệ ngoại lệ Spring khi được cấu hình |
| `@Controller` | Nhận và xử lý yêu cầu web |

### 14. Khi nào dùng @Bean thay cho @Component?

Dùng `@Component` khi bạn có thể đánh dấu trực tiếp lớp cần quản lý. Dùng `@Bean` trên phương thức khi cần kiểm soát cách tạo đối tượng, đặc biệt với lớp từ thư viện bên ngoài.

```java
@Configuration
class TimeConfig {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
```

Bây giờ service có thể nhận `Clock` qua constructor. Khi test, bạn có thể truyền `Clock.fixed(...)` để kết quả không phụ thuộc giờ chạy.

### 15. Vì sao thường ưu tiên constructor injection?

Constructor cho thấy ngay lớp cần gì để hoạt động, cho phép dùng trường `final` và giúp tạo đối tượng trong unit test mà không cần bật Spring. Nếu lớp chỉ có một constructor, bạn có thể bỏ `@Autowired`.

```java
@Service
class OrderService {
    private final OrderRepository orders;

    OrderService(OrderRepository orders) {
        this.orders = orders;
    }
}
```

### 16. Có hai bean cùng implement một interface thì Spring chọn bean nào?

Nếu cần tiêm một đối tượng mà còn nhiều ứng viên ngang nhau, Spring có thể báo `NoUniqueBeanDefinitionException`. Dùng `@Primary` để chọn mặc định hoặc `@Qualifier` để chỉ rõ ứng viên tại nơi sử dụng.

```java
@Service("email")
@Primary
class EmailSender implements Sender { }

@Service("sms")
class SmsSender implements Sender { }

@Service
class OtpService {
    OtpService(@Qualifier("sms") Sender sender) {
        // Dùng SMS cho OTP dù email là lựa chọn mặc định.
    }
}
```

### 17. Spring có những bean scope nào thường gặp?

- `singleton` là mặc định, mỗi định nghĩa bean có một instance trong một container.
- `prototype` tạo instance mới mỗi lần container được yêu cầu cung cấp bean đó.
- `request` tạo một instance cho mỗi HTTP request.
- `session` tạo một instance cho mỗi HTTP session.

Điểm dễ nhầm là prototype được tiêm trực tiếp vào constructor của singleton chỉ được lấy lúc tạo singleton đó. Muốn lấy mới mỗi lần xử lý, có thể gọi `ObjectProvider<T>.getObject()`.

### 18. Bean singleton có tự động thread-safe không?

Không. Nhiều request có thể đồng thời gọi cùng một service. Nếu lưu ID khách hàng hiện tại trong biến instance, request sau có thể ghi đè ID mà request trước đang dùng.

Hãy truyền ID qua tham số hoặc lưu trong biến cục bộ. Với dữ liệu thực sự cần chia sẻ, hãy chọn cách đồng bộ phù hợp với thao tác cần bảo vệ.

### 19. @PostConstruct và @PreDestroy chạy khi nào?

Spring gọi `@PostConstruct` sau khi tiêm dependency để bean hoàn tất khởi tạo. Với singleton, Spring gọi `@PreDestroy` khi context đóng bình thường, ví dụ để giải phóng tài nguyên do bean sở hữu.

Spring không tự gọi callback hủy cho bean prototype sau khi đã giao nó cho bên sử dụng. Trong Boot 3, hai annotation này thuộc package `jakarta.annotation`.

### 20. Circular dependency là gì và xử lý ra sao?

Đó là vòng phụ thuộc. Ví dụ, constructor của `OrderService` cần `PaymentService`, trong khi constructor của `PaymentService` lại cần `OrderService`. Spring không tạo được đối tượng đầu tiên để hoàn thành vòng này.

Nếu hai service gọi nhau để phối hợp thanh toán, có thể tách `CheckoutService` gọi cả hai. Khi đó mỗi service chỉ cần biết phần việc của mình.

<a id="config"></a>

## Cấu hình theo môi trường

### 21. application.properties và application.yml khác nhau thế nào?

Cả hai đều khai báo cấu hình cho ứng dụng. Properties viết khóa dạng phẳng, còn YAML dùng thụt lề để thể hiện cấu trúc. Hai đoạn dưới có cùng ý nghĩa.

```properties
server.port=8081
spring.application.name=shop
```

```yaml
server:
  port: 8081
spring:
  application:
    name: shop
```

Nên thống nhất một định dạng trong cùng vị trí để tránh khai báo trùng khóa.

### 22. Boot tìm file cấu hình ở đâu khi khởi động?

Mặc định Boot tìm ở gốc classpath, thư mục `config/` trên classpath, thư mục chạy ứng dụng, thư mục `config/` bên ngoài và các thư mục con trực tiếp của nó.

Ví dụ, bạn có thể đóng gói giá trị mặc định từ `src/main/resources/application.yml` vào JAR và đặt `./config/application.yml` ở nơi chạy để ghi đè một số giá trị khi triển khai.

### 23. Nếu một thuộc tính được khai báo ở nhiều nơi thì giá trị nào thắng?

Với các nguồn thường gặp khi chạy ứng dụng bình thường, thứ tự ưu tiên từ cao xuống thấp là **tham số dòng lệnh → Java system properties → biến môi trường → file cấu hình ứng dụng**.

Ví dụ, file đặt `server.port=8080`, biến môi trường đặt `SERVER_PORT=8081`, còn lệnh chạy như dưới đây. Kết quả là cổng **9090**.

```shell
java -jar shop.jar --server.port=9090
```

Xem [thứ tự đầy đủ của các nguồn cấu hình](https://docs.spring.io/spring-boot/reference/features/external-config.html) khi có thêm nguồn như cấu hình kiểm thử.

### 24. Spring Profile là gì? Kích hoạt bằng cách nào?

Profile là tên đại diện cho một nhóm cấu hình, ví dụ `dev`, `test`, `prod`. Khi bật `dev`, Boot đọc cả cấu hình chung và cấu hình riêng như `application-dev.yml`. Trong cùng vị trí, giá trị riêng ghi đè giá trị chung cho các khóa trùng nhau.

```shell
java -jar shop.jar --spring.profiles.active=dev
```

### 25. @Profile khác gì với application-dev.yml?

`@Profile` quyết định một bean hoặc lớp cấu hình có được đăng ký hay không. File `application-dev.yml` cung cấp giá trị cấu hình khi profile `dev` hoạt động.

Ví dụ, dùng `@Profile("dev")` cho lớp gửi email giả lập. Đặt địa chỉ máy chủ email thử nghiệm trong YAML nếu bạn cần thay đổi địa chỉ theo môi trường.

### 26. Khi nào dùng @Value và khi nào dùng @ConfigurationProperties?

`@Value` tiện cho một giá trị riêng lẻ, ví dụ `@Value("${shop.name:Demo}")`. Nếu thiếu `shop.name`, Spring dùng `Demo`.

`@ConfigurationProperties` phù hợp khi nhiều giá trị cùng mô tả một tính năng. Bạn có thể gom chúng vào một kiểu Java, chuyển đổi kiểu dữ liệu và kiểm tra ràng buộc ngay khi khởi động.

### 27. Làm sao phát hiện cấu hình sai ngay lúc khởi động?

Dùng `@Validated` với `@ConfigurationProperties` và thêm thư viện Bean Validation, chẳng hạn `spring-boot-starter-validation`. Đăng ký lớp cấu hình bằng `@EnableConfigurationProperties` hoặc quét bằng `@ConfigurationPropertiesScan`.

```java
@Validated
@ConfigurationProperties(prefix = "shop.retry")
public record RetryProperties(@NotNull @Min(1) Integer maxAttempts) {}

@Configuration
@EnableConfigurationProperties(RetryProperties.class)
class RetryConfig {}
```

Nếu thiếu `shop.retry.max-attempts` hoặc đặt bằng `0`, ứng dụng báo lỗi lúc khởi động. Việc ánh xạ `max-attempts` sang `maxAttempts` là ví dụ về *relaxed binding*.

### 28. Làm sao dùng cùng một file JAR cho nhiều môi trường?

Đưa các giá trị thay đổi theo môi trường ra ngoài JAR. Ví dụ, hệ thống triển khai cung cấp `DB_URL`, `DB_USER` và `DB_PASSWORD` khi chạy ứng dụng.

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

Với mật khẩu, có thể dùng dịch vụ quản lý bí mật của môi trường triển khai. Tránh ghi giá trị thật vào Git hoặc in ra log.

<a id="web"></a>

## Spring MVC và REST API

### 29. Một HTTP request đi qua những bước nào trong Spring MVC?

Máy chủ nhận request và chuyển qua chuỗi filter. `DispatcherServlet` tìm phương thức controller phù hợp thông qua `HandlerMapping`. `HandlerAdapter` chuẩn bị tham số và gọi phương thức đó.

Ví dụ với `GET /orders/42`, controller nhận ID 42, gọi service lấy đơn hàng rồi trả DTO. Nếu client yêu cầu JSON và có bộ chuyển đổi phù hợp, Spring ghi DTO thành JSON trong response.

### 30. @Controller và @RestController khác nhau thế nào?

`@RestController` kết hợp `@Controller` và `@ResponseBody` ở cấp lớp. Giá trị trả về của các phương thức xử lý request được ghi vào HTTP response body.

Ví dụ, trả về chuỗi `"orders"` trong `@Controller` thông thường có thể yêu cầu Spring tìm view tên `orders`. Trong `@RestController`, client nhận nội dung chuỗi đó.

### 31. @PathVariable, @RequestParam và @RequestBody dùng khi nào?

| Annotation | Nguồn dữ liệu | Ví dụ |
| --- | --- | --- |
| `@PathVariable` | Biến trên đường dẫn | `42` trong `/orders/42` |
| `@RequestParam` | Tham số truy vấn hoặc form | `PAID` trong `/orders?status=PAID` |
| `@RequestBody` | Nội dung request | JSON mô tả đơn hàng mới |

```java
@GetMapping("/orders/{id}")
OrderDto find(@PathVariable("id") long id,
              @RequestParam(name = "details", defaultValue = "false") boolean details) {
    return orderService.find(id, details);
}
```

Với `GET /orders/42?details=true`, phương thức nhận `id = 42` và `details = true`.

### 32. @Valid kiểm tra dữ liệu gửi lên như thế nào?

Đặt ràng buộc trên DTO và thêm `@Valid` ở tham số cần kiểm tra. Khi đã có Bean Validation, Spring MVC kiểm tra DTO sau khi đọc request body, trước khi chạy thân phương thức.

```java
record CreateOrderRequest(@NotBlank String sku, @Positive int quantity) {}

@PostMapping("/orders")
@ResponseStatus(HttpStatus.CREATED)
OrderDto create(@Valid @RequestBody CreateOrderRequest request) {
    return orderService.create(request);
}
```

Nếu gửi `{"sku":"A01","quantity":0}`, mặc định client nhận **400 Bad Request**. Việc kiểm tra còn đủ hàng trong kho thuộc về nghiệp vụ của service.

### 33. Khi nào cần dùng ResponseEntity?

Dùng `ResponseEntity` khi cần quyết định HTTP status, header hoặc body ngay trong phương thức. Ví dụ, sau khi tạo đơn, API có thể trả **201 Created** và header `Location` trỏ tới đơn vừa tạo.

```java
URI location = URI.create("/orders/" + order.id());
return ResponseEntity.created(location).body(order);
```

Nếu mọi lần thành công đều trả cùng một mã và không cần header đặc biệt, có thể trả DTO với `@ResponseStatus` như câu 32.

### 34. Làm sao xử lý ngoại lệ tập trung cho nhiều controller?

Dùng `@RestControllerAdvice` để gom cách xử lý lỗi và `@ExceptionHandler` để ánh xạ từng loại ngoại lệ sang phản hồi HTTP.

```java
@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail handleMissingOrder(OrderNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng");
    }
}
```

Khi service ném `OrderNotFoundException` trong lúc xử lý request, client nhận **404** với thông báo thống nhất. Controller không cần lặp lại cùng khối `try/catch`.

### 35. Filter và HandlerInterceptor khác nhau ở đâu?

Filter hoạt động ở tầng Servlet, có thể xử lý request trước khi nó đến `DispatcherServlet`. Interceptor hoạt động trong Spring MVC sau khi Spring đã tìm được handler, nên có thể biết phương thức controller sắp được gọi.

Ví dụ, dùng filter để gắn mã theo dõi cho request. Dùng interceptor để đo thời gian xử lý theo tên controller và phương thức.

### 36. Khi gọi API bị lỗi 400, 404, 405 hoặc 415 thì kiểm tra gì?

| Mã | Ý nghĩa | Việc kiểm tra đầu tiên |
| --- | --- | --- |
| 400 | Dữ liệu yêu cầu không hợp lệ | JSON có sai cú pháp, sai kiểu hoặc vi phạm validation không? |
| 404 | Không tìm thấy tài nguyên | Đường dẫn có đúng không? ID có tồn tại không? |
| 405 | Phương thức HTTP không được hỗ trợ tại đường dẫn này | Có gửi GET vào endpoint chỉ nhận POST không? |
| 415 | Định dạng nội dung gửi lên không được hỗ trợ | `Content-Type` có phù hợp với dữ liệu và endpoint không? |

Ví dụ, gửi JSON đúng cú pháp với `Content-Type: text/plain` tới endpoint chỉ nhận `application/json` vẫn có thể gặp 415.

<a id="data"></a>

## JPA và transaction

### 37. JPA, Hibernate và Spring Data JPA khác nhau thế nào?

- **JPA** là đặc tả quy định cách ánh xạ đối tượng Java với dữ liệu quan hệ và cách thao tác với chúng.
- **Hibernate** là một thư viện triển khai đặc tả JPA.
- **Spring Data JPA** cung cấp các interface repository giúp giảm code truy vấn lặp lại.

Ví dụ, bạn gọi `orders.findById(42L)` qua repository. Spring Data JPA sử dụng JPA để thực hiện thao tác, còn Hibernate có thể tạo SQL nếu cần đọc từ database.

### 38. Vì sao chỉ khai báo interface JpaRepository mà vẫn gọi được phương thức?

Spring Data tạo đối tượng proxy cho interface repository được phát hiện. Các thao tác có sẵn như `save` được chuyển tới phần triển khai chung. Với phương thức tự đặt tên theo quy ước, Spring Data có thể suy ra truy vấn.

```java
interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);
}
```

Phương thức trên lọc đơn theo thuộc tính `status`, rồi sắp xếp theo `createdAt` từ mới đến cũ. Tên thuộc tính phải khớp với entity.

### 39. @Transactional dùng để làm gì và nên đặt ở đâu?

`@Transactional` giúp nhiều thao tác dữ liệu cùng tham gia một giao dịch. Thường đặt ở phương thức service đại diện cho một nghiệp vụ hoàn chỉnh.

```java
@Transactional
public void transfer(long fromId, long toId, BigDecimal amount) {
    accountService.debit(fromId, amount);
    accountService.credit(toId, amount);
}
```

Giả sử cả hai thao tác dùng cùng giao dịch database. Nếu bước cộng tiền ném `RuntimeException` ra ngoài phương thức, bước trừ tiền cũng được hoàn tác. Transaction database không tự thu hồi email đã gửi hoặc lời gọi HTTP đã thành công.

### 40. Có phải cứ ném Exception là Spring rollback không?

Theo mặc định, Spring rollback khi `RuntimeException` hoặc `Error` thoát khỏi phương thức giao dịch. Với checked exception như `IOException`, có thể yêu cầu rollback bằng `@Transactional(rollbackFor = IOException.class)`.

Nếu bạn bắt lỗi rồi trả về bình thường, cơ chế quản lý giao dịch có thể vẫn commit nếu giao dịch chưa bị đánh dấu phải rollback. Vì vậy cần xác định rõ lỗi nào khiến toàn bộ nghiệp vụ thất bại.

### 41. Vì sao gọi một phương thức @Transactional trong cùng lớp có thể không mở transaction?

Ở chế độ proxy mặc định, Spring xử lý annotation khi lời gọi đi qua proxy. Một lời gọi nội bộ như `this.saveOrder()` đi thẳng tới đối tượng hiện tại.

```java
@Service
class ImportService {
    public void importFile() {
        this.saveOrder();
    }

    @Transactional
    public void saveOrder() {
        // Ghi dữ liệu
    }
}
```

Nếu `importFile()` chưa có giao dịch, lời gọi trên không tự mở giao dịch cho `saveOrder()`. Muốn cả file cùng thành công hoặc thất bại, đặt transaction ở `importFile()` và gọi qua bean Spring. Muốn xử lý từng đơn riêng, có thể tách thao tác lưu sang bean khác.

### 42. REQUIRED và REQUIRES_NEW khác nhau thế nào?

`REQUIRED` là mặc định. Phương thức tham gia giao dịch đang có hoặc tạo giao dịch nếu chưa có. `REQUIRES_NEW` tạm ngưng giao dịch ngoài nếu có và mở giao dịch độc lập.

Ví dụ, bean ghi nhật ký dùng `REQUIRES_NEW` có thể commit bản ghi dù giao dịch đặt hàng sau đó rollback. Cách này có thể cần thêm kết nối database trong khi giao dịch ngoài vẫn giữ kết nối của nó.

### 43. LAZY và EAGER khác nhau thế nào? Vì sao có LazyInitializationException?

`LAZY` cho phép trì hoãn việc tải quan hệ đến khi cần. `EAGER` yêu cầu dữ liệu liên quan được tải sẵn, nhưng Hibernate có thể dùng nhiều truy vấn để làm việc đó.

Ví dụ, khi phiên Hibernate đã đóng, bạn gọi `order.getItems().size()` trên một collection chưa được tải. Hibernate không còn phiên để đọc dữ liệu nên có thể ném `LazyInitializationException`. Hãy lấy đủ dữ liệu và chuyển sang DTO trong lúc phiên còn mở.

### 44. Lỗi N+1 query là gì? Cách xử lý ra sao?

Giả sử một truy vấn lấy 20 đơn hàng. Khi duyệt từng đơn để đọc danh sách sản phẩm, Hibernate chạy thêm một truy vấn cho mỗi đơn. Tổng cộng có **1 + 20 = 21 truy vấn**.

Bật log SQL để xác nhận truy vấn lặp. Nếu màn hình cần cả đơn và chi tiết, có thể dùng `@EntityGraph` hoặc `JOIN FETCH` để lấy dữ liệu phù hợp.

```java
@EntityGraph(attributePaths = "items")
List<Order> findByStatus(OrderStatus status);
```

Khi phân trang trên quan hệ một-nhiều, cần kiểm tra SQL thực tế. Một cách là phân trang ID đơn hàng trước, sau đó lấy chi tiết cho các ID trong trang.

<a id="ops"></a>

## Kiểm thử và vận hành

### 45. Khi nào dùng unit test và khi nào dùng @SpringBootTest?

Unit test phù hợp khi cần kiểm tra logic của một lớp. Bạn có thể tự tạo service, truyền repository giả lập rồi kiểm tra kết quả tính phí hoặc giảm giá.

`@SpringBootTest` phù hợp khi cần kiểm tra nhiều thành phần phối hợp với cấu hình Spring thực tế. Mặc định với ứng dụng web, nó dùng môi trường web giả lập. Muốn gửi HTTP qua cổng thật, dùng `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)`.

### 46. @WebMvcTest và MockMvc dùng để làm gì?

`@WebMvcTest` nạp phần Spring MVC cần cho bài kiểm thử controller. `MockMvc` mô phỏng HTTP request qua cơ chế xử lý của MVC mà không cần mở cổng mạng. Các service mà controller phụ thuộc thường được cung cấp bằng mock.

Ví dụ, trong bài test đã có `MockMvc` và quyền gọi endpoint, kiểm tra trường hợp số lượng bằng 0 ở câu 32.

```java
mockMvc.perform(post("/orders")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"sku":"A01","quantity":0}
            """))
    .andExpect(status().isBadRequest());
```

### 47. @DataJpaTest kiểm tra những gì?

`@DataJpaTest` tập trung vào entity, ánh xạ JPA và repository. Mỗi bài test mặc định chạy trong transaction và rollback khi kết thúc. Boot có thể dùng database nhúng nếu có sẵn và cấu hình phù hợp.

Nếu truy vấn dùng cú pháp riêng của PostgreSQL, nên kiểm thử với PostgreSQL, chẳng hạn qua Testcontainers. Khi kiểm tra ràng buộc database, gọi `flush()` để lỗi SQL xuất hiện ngay trong bài test.

### 48. Spring Boot Actuator dùng để làm gì?

Actuator cung cấp các endpoint giúp quan sát ứng dụng đang chạy. Thêm `spring-boot-starter-actuator`, sau đó dùng `GET /actuator/health` để xem trạng thái sức khỏe theo đường dẫn mặc định.

Endpoint `/actuator/metrics` giúp xem các chỉ số như bộ nhớ JVM khi được bật và cho phép truy cập qua HTTP. Chỉ mở những endpoint cần dùng và kiểm soát quyền truy cập.

### 49. Liveness và readiness khác nhau thế nào?

**Liveness** cho biết ứng dụng còn có khả năng tiếp tục hoạt động hay đã rơi vào tình trạng cần khởi động lại. **Readiness** cho biết ứng dụng có sẵn sàng nhận request lúc này hay chưa.

Ví dụ, khi một instance còn đang nạp dữ liệu ban đầu, nó có thể vẫn sống nhưng chưa sẵn sàng nhận lưu lượng. Với Actuator đã bật probes, có thể kiểm tra qua `/actuator/health/liveness` và `/actuator/health/readiness`.

### 50. Làm sao bật log để điều tra một API chậm mà không làm log toàn hệ thống quá nhiều?

Giữ mức log chung ở `INFO`, chỉ tăng mức log cho package liên quan và câu SQL trong thời gian điều tra.

```properties
logging.level.root=INFO
logging.level.com.example.shop.order=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

Gọi lại API với dữ liệu tương tự, đối chiếu thời gian xử lý và số câu SQL theo từng request. Nếu số truy vấn tăng theo số đơn hàng trả về, hãy kiểm tra N+1 ở câu 44. Sau khi điều tra, đưa mức log về cấu hình ban đầu.

---

## Tài liệu đọc thêm

- [Cách tạo auto-configuration và starter](https://docs.spring.io/spring-boot/reference/features/developing-auto-configuration.html)
- [Quy tắc áp dụng @Transactional và giới hạn của proxy](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)
- [Kiểm thử ứng dụng Spring Boot](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)
- [Các endpoint của Actuator](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html)
