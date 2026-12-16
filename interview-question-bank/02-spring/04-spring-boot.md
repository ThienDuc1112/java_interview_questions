# Spring Boot

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c09"></a>

## Interview Chain 09 · Một starter dùng chung cho nhiều đội

**Mục tiêu** — Lần theo quyết định cấu hình và lý do client mặc định biến mất.

**Kiến thức cần đánh giá** — Spring Boot · @SpringBootApplication · Auto-configuration · Điều kiện bean · Starter nội bộ · Logging khi khởi động.

**Độ khó** — Junior → Middle → Senior

---

<a id="c09q1"></a>

### Q1. Spring Boot

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối starter và BOM với vai trò framework.

**Interviewer hỏi**

Boot bổ sung gì trên nền Spring Framework? Giả sử chỉ thêm dependency Spring Core cho ứng dụng web.

**Expected Answer**

Spring cung cấp container và các module ứng dụng. Boot kết hợp cấu hình theo điều kiện, starter và cách khởi chạy thuận tiện. Container DI không tự cung cấp đầy đủ MVC và server HTTP.

**Giải thích chi tiết**

Em sẽ dùng bộ quản lý phiên bản của Boot và starter phù hợp loại ứng dụng. Ví dụ Maven dùng Spring Boot 3 với parent hoặc BOM đã quản lý phiên bản. Starter là tập dependency cho một nhu cầu, còn BOM quản lý các phiên bản tương thích. Chỉ import BOM không tự thêm thư viện web vào classpath.

**Ví dụ thực hành**

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

**Kiểm chứng** — Xem cây dependency và chạy một request qua server thật.

**Key Points**

- Starter và BOM
- Vai trò framework

**Common Mistakes**

- Tự chọn phiên bản riêng cho mọi thư viện Spring. Các module lệch phiên bản có thể gây lỗi liên kết lúc chạy.

**Góc nhìn khi triển khai** — Starter kéo vào các thành phần web thông dụng, còn ứng dụng vẫn cần khai báo endpoint.

**Follow-up Trigger** — Khi ứng viên đã giải thích được vai trò framework, chuyển sang [Q2](#c09q2) để xét cấu hình gốc.

---

<a id="c09q2"></a>

### Q2. @SpringBootApplication

**Level** — Middle

**Liên kết với Q1** — Có đủ dependency rồi vẫn cần một điểm vào để dựng ứng dụng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối cấu hình gốc với phạm vi component scan.

**Interviewer hỏi**

Annotation ở lớp main kết hợp những gì? Giả sử đặt main sâu trong nhánh admin.

**Expected Answer**

Nó kết hợp @SpringBootConfiguration, @EnableAutoConfiguration và @ComponentScan để xác định cấu hình gốc, bật cấu hình tự động và tìm component. Controller ở nhánh public ngang hàng có thể không được quét.

**Giải thích chi tiết**

Em sẽ chọn một lớp main ở gốc ứng dụng rồi import module ngoài cây package khi cần.

**Ví dụ thực hành**

```java
@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
```

**Kiểm chứng** — Xem danh sách mapping sau khi khởi động bằng đúng main.

**Key Points**

- Cấu hình gốc
- Phạm vi component scan

**Common Mistakes**

- Thêm annotation này cho mọi controller. Nhiều cấu hình gốc khiến việc chọn lớp khởi động cho test dễ mơ hồ.

**Góc nhìn khi triển khai** — Nếu lớp này đặt ở com.shop thì com.shop.admin và com.shop.orders đều nằm dưới gốc scan mặc định.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phạm vi component scan, chuyển sang [Q3](#c09q3) để xét báo cáo điều kiện.

---

<a id="c09q3"></a>

### Q3. Auto-configuration

**Level** — Middle

**Liên kết với Q2** — Bật auto-configuration không đồng nghĩa mọi cấu hình ứng viên đều có hiệu lực.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối báo cáo điều kiện với classpath và môi trường.

**Interviewer hỏi**

Boot quyết định áp dụng cấu hình nào ra sao? Giả sử thư viện có trên classpath nhưng tính năng bị tắt bằng property mà cấu hình yêu cầu bật.

**Expected Answer**

Boot xét các cấu hình ứng viên qua điều kiện về lớp, bean và thuộc tính môi trường. Điều kiện về lớp đạt nhưng cấu hình vẫn bị loại.

**Giải thích chi tiết**

Em sẽ đọc báo cáo điều kiện với chế độ debug rồi sửa đúng property hoặc bean thiếu. Trong báo cáo điều kiện, em tìm lớp cấu hình mail và đọc lý do từng điều kiện đạt hay trượt.

**Ví dụ thực hành**

```shell
java -jar shop.jar --debug --mail.enabled=true
```

**Kiểm chứng** — So hai lần chạy bật và tắt tính năng trong báo cáo điều kiện.

**Key Points**

- Báo cáo điều kiện
- Classpath và môi trường

**Common Mistakes**

- Thêm lại cùng thư viện với phiên bản khác. Điều kiện về thuộc tính vẫn không đổi.

**Góc nhìn khi triển khai** — Tên mail.enabled là thuộc tính minh họa do ứng dụng định nghĩa.

**Follow-up Trigger** — Khi ứng viên đã giải thích được classpath và môi trường, chuyển sang [Q4](#c09q4) để xét sự hiện diện của lớp.

---

<a id="c09q4"></a>

### Q4. Điều kiện bean

**Level** — Middle

**Liên kết với Q3** — Khi có thư viện lẫn cấu hình người dùng, starter phải biết lúc nào nhường chỗ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối sự hiện diện của lớp với sự tồn tại của bean.

**Interviewer hỏi**

@ConditionalOnMissingBean khác @ConditionalOnClass thế nào? Giả sử người dùng cung cấp MailClient riêng trước khi Boot xét bean mặc định cùng kiểu có điều kiện thiếu bean.

**Expected Answer**

Một bên xét bean phù hợp đã đăng ký, bên kia xét lớp có thể nạp trên classpath. Boot có thể bỏ qua client mặc định để nhường cấu hình riêng.

**Giải thích chi tiết**

Em sẽ kết hợp điều kiện thư viện tại lớp cấu hình và điều kiện thiếu bean tại factory.

**Ví dụ thực hành**

```java
@AutoConfiguration
@ConditionalOnClass(MailClient.class)
class MailAutoConfiguration {
    @Bean @ConditionalOnMissingBean(MailClient.class)
    MailClient mailClient() { return new MailClient(); }
}
```

**Kiểm chứng** — Dùng ApplicationContextRunner với thư viện vắng mặt, có mặt và có bean tùy chỉnh.

**Key Points**

- Sự hiện diện của lớp
- Sự tồn tại của bean

**Common Mistakes**

- Chỉ dùng @ConditionalOnClass để tránh bean trùng. Thư viện vẫn có mặt dù ứng dụng đã tạo client riêng.

**Góc nhìn khi triển khai** — Đặt điều kiện classpath ở lớp bao giúp tránh xử lý phương thức trả kiểu tùy chọn khi thư viện vắng mặt.

**Follow-up Trigger** — Khi ứng viên đã giải thích được sự tồn tại của bean, chuyển sang [Q5](#c09q5) để xét tài nguyên imports.

---

<a id="c09q5"></a>

### Q5. Starter nội bộ

**Level** — Middle

**Liên kết với Q4** — Đã hiểu điều kiện, cần đóng gói để ứng dụng ngoài package vẫn tìm thấy.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối tài nguyên imports với mặc định thay thế được.

**Interviewer hỏi**

Thiết kế starter dùng chung cho nhiều dự án ra sao? Giả sử ứng dụng Boot 3 thêm jar nhưng lớp @AutoConfiguration chưa được đăng ký trong danh sách imports.

**Expected Answer**

Starter gom dependency cần thiết còn module auto-configuration cung cấp các mặc định có thể thay thế. Cấu hình có thể không được phát hiện ngoài phạm vi scan.

**Giải thích chi tiết**

Em sẽ đăng ký trong META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports và cung cấp properties có tiền tố riêng. Dòng thứ hai là tên lớp đầy đủ cần đăng ký trong tài nguyên của jar.

**Ví dụ thực hành**

```text
# META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
com.shop.mail.MailAutoConfiguration
```

**Kiểm chứng** — Chạy một app mẫu chỉ thêm starter và thử thay bean mặc định.

**Key Points**

- Tài nguyên imports
- Mặc định thay thế được

**Common Mistakes**

- Yêu cầu từng dự án quét toàn bộ package thư viện. Người dùng có thể kéo theo cả bean nội bộ không mong muốn.

**Góc nhìn khi triển khai** — Starter nên được thử từ ứng dụng có package gốc khác với thư viện.

**Follow-up Trigger** — Khi ứng viên đã giải thích được mặc định thay thế được, chuyển sang [Q6](#c09q6) để xét thời điểm khởi tạo logger.

---

<a id="c09q6"></a>

### Q6. Logging khi khởi động

**Level** — Senior

**Liên kết với Q5** — Nếu điều kiện không khớp từ đầu, bean dự kiến ghi log chẩn đoán có thể không tồn tại.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thời điểm khởi tạo logger với phạm vi log.

**Interviewer hỏi**

Vì sao cấu hình log trong bean có thể quá muộn? Giả sử lỗi binding xảy ra trước lúc bean đổi log level được tạo.

**Expected Answer**

Hệ thống logging của Boot khởi tạo sớm trước khi các bean ứng dụng sẵn sàng. Đoạn mã đổi mức log không bao giờ chạy.

**Giải thích chi tiết**

Em sẽ đặt logging.level cho đúng package bằng nguồn cấu hình có sẵn từ đầu. Chỉ log từ checkout và các logger kế thừa mức đó được tăng chi tiết.

**Ví dụ thực hành**

```properties
logging.level.root=INFO
logging.level.com.shop.checkout=DEBUG
```

**Kiểm chứng** — Gây lỗi cấu hình trong môi trường thử và kiểm tra dòng báo nguyên nhân xuất hiện sớm.

**Key Points**

- Thời điểm khởi tạo logger
- Phạm vi log

**Common Mistakes**

- Bật DEBUG toàn hệ thống lâu dài. Lượng log lớn có thể che tín hiệu chính và tăng chi phí lưu trữ.

**Góc nhìn khi triển khai** — Sau khi điều tra, em hạ mức log và kiểm tra dữ liệu nhạy cảm.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phạm vi log, đưa dữ kiện ở [Q7](#c09q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c09q7"></a>

### Q7. Ca thực tế · Một starter dùng chung cho nhiều đội

**Level** — Senior

**Liên kết với Q6** — Đưa phạm vi log vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Thư viện mail được nâng cho 12 ứng dụng.

**Vấn đề và bằng chứng** — Một ứng dụng có cả client mặc định lẫn client tùy chỉnh, hai ứng dụng khác thiếu hoàn toàn bean.

**Ràng buộc** — Chưa thể sửa mã của từng ứng dụng, có báo cáo điều kiện và cây dependency.

**Interviewer hỏi**

Em kiểm tra thứ tự nào để sửa tại thư viện mà không phá ứng dụng còn lại?

**Expected Answer**

Em so tài nguyên imports trong jar, phiên bản client thực tế rồi xem điều kiện class, property và missing bean. Nếu client tùy chỉnh được khai báo với kiểu trả quá chung, điều kiện theo kiểu cụ thể có thể không nhận ra.

**Giải thích chi tiết · Phương án và đánh đổi**

Khai báo kiểu factory rõ, đặt điều kiện trên đúng interface và cấu hình thứ tự auto-configuration khi phụ thuộc thư viện khác. Tự tạo vô điều kiện dễ tích hợp ban đầu nhưng khó ghi đè về sau.

**Key Points**

- Phân biệt không phát hiện cấu hình với có cấu hình nhưng trượt điều kiện.
- Tôn trọng bean tùy chỉnh của ứng dụng.

**Common Mistakes**

- Giả định sai — có dependency là chắc chắn có bean.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Chạy context với và không có class, với client riêng và với tính năng tắt. Đếm bean từng tổ hợp.

## Conditional Follow-ups · C09

Đặt điểm rẽ tại [Q2](#c09q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu thêm một controller ở package ngang hàng với lớp main, annotation trên main có tìm thấy nó không?”

  **Đáp án phản biện** — Component scan mặc định đi từ package gốc xuống dưới. Package ngang hàng cần gốc chung, import hoặc chỉ định scan thích hợp. Sau đó quay lại [Q2](#c09q2).

- **Trả lời thiếu** — “Có thư viện trên classpath thì lớp nào trong ba annotation chịu trách nhiệm xét auto-configuration?”

  **Ý cần bổ sung** — EnableAutoConfiguration kích hoạt chọn cấu hình ứng viên. ComponentScan và SpringBootConfiguration có nhiệm vụ khác.

- **Trả lời đúng** — “Boot quyết định áp dụng cấu hình nào ra sao?” Đối chiếu lời giải và ví dụ tại [Q3](#c09q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c09q7). Hỏi “Em kiểm tra thứ tự nào để sửa tại thư viện mà không phá ứng dụng còn lại?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C09

### Junior

- Giải thích được starter và BOM và vai trò framework.
- Dự đoán hành vi của ví dụ tại [Q2](#c09q2) theo cấu hình gốc.

### Middle

- Lập luận được về báo cáo điều kiện và sự tồn tại của bean khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Dùng ApplicationContextRunner với thư viện vắng mặt, có mặt và có bean tùy chỉnh.

### Senior

- Lần theo quyết định cấu hình và lý do client mặc định biến mất.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Chạy context với và không có class, với client riêng và với tính năng tắt. Đếm bean từng tổ hợp.

### Red Flags

- Thêm lại cùng thư viện với phiên bản khác. Điều kiện về thuộc tính vẫn không đổi.
- Vẫn cho rằng có dependency là chắc chắn có bean sau khi xem dữ kiện trái chiều.

<a id="c10"></a>

## Interview Chain 10 · Từ file cấu hình đến lúc nhận traffic

**Mục tiêu** — Đối chiếu giá trị có hiệu lực với tình trạng sẵn sàng của dịch vụ.

**Kiến thức cần đánh giá** — Profiles và YAML · Thứ tự cấu hình · Cấu hình có kiểu · Server nhúng · Sự kiện khởi động · Actuator.

**Độ khó** — Junior → Middle → Senior

---

<a id="c10q1"></a>

### Q1. Profiles và YAML

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối profile của bean với tệp cấu hình theo môi trường.

**Interviewer hỏi**

@Profile và application-prod.yml phối hợp thế nào? Chạy với prod, thông tin SMTP đã có nhưng bean gửi thư chỉ bật ở dev. Có cần chép mật khẩu SMTP vào mọi file profile không?

**Expected Answer**

Profile chọn nhóm bean và dữ liệu cấu hình áp dụng. YAML biểu diễn cây thuộc tính, còn properties thường dùng khóa có dấu chấm. Có thể thiếu bean dù thông tin SMTP đã được nạp.

**Giải thích chi tiết**

Em sẽ cung cấp triển khai tương ứng từng profile và truyền bí mật từ môi trường triển khai. Kích hoạt prod từ bên ngoài, chẳng hạn bằng biến SPRING_PROFILES_ACTIVE. Trong Boot 3, Config Data tải application.yml hoặc application.properties từ các vị trí mặc định trên classpath và bên ngoài ứng dụng. Tệp theo profile bổ sung hoặc ghi đè giá trị chung cùng vị trí. YAML dạng cây spring.mail.host và khóa phẳng tương ứng đều bind qua Environment.

**Ví dụ thực hành**

```yaml
# application-prod.yml
spring:
  mail:
    host: smtp.example.org
    password: ${SMTP_PASSWORD}
```

**Kiểm chứng** — Khởi động riêng dev và prod với dữ liệu giả rồi kiểm tra loại sender và host.

**Key Points**

- Profile của bean
- Tệp cấu hình theo môi trường

**Common Mistakes**

- Sao chép mật khẩu production vào mọi file profile. Dữ liệu bí mật bị nhân bản và bean vẫn không thỏa điều kiện.

**Góc nhìn khi triển khai** — Biến SMTP_PASSWORD được cung cấp bởi môi trường chạy.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tệp cấu hình theo môi trường, chuyển sang [Q2](#c10q2) để xét thứ tự ưu tiên.

---

<a id="c10q2"></a>

### Q2. Thứ tự cấu hình

**Level** — Middle

**Liên kết với Q1** — Cùng profile vẫn có thể ra cổng khác nhau vì một thuộc tính có nhiều nguồn.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối thứ tự ưu tiên với giá trị hiệu lực.

**Interviewer hỏi**

Khi nhiều nguồn cùng đặt server.port thì nguồn nào thắng? Giả sử file đặt 8080, SERVER_PORT đặt 9090 và truyền --server.port=7070.

**Expected Answer**

Trong cách chạy Boot thông thường, đối số dòng lệnh có ưu tiên cao hơn biến môi trường và tệp cấu hình ứng dụng. Server sẽ dùng 7070 khi xử lý đối số dòng lệnh được bật.

**Giải thích chi tiết**

Em sẽ xác định nguồn ghi đè trong lệnh chạy và chỉ giữ giá trị mặc định ở file. Giá trị 8080 đặt sẵn trong file không thắng hai giá trị trên.

**Ví dụ thực hành**

```powershell
$env:SERVER_PORT = "9090"
java -jar shop.jar --server.port=7070
```

**Kiểm chứng** — Lần lượt bỏ đối số rồi biến môi trường và quan sát cổng thực tế.

**Key Points**

- Thứ tự ưu tiên
- Giá trị hiệu lực

**Common Mistakes**

- Sửa mỗi application.yml rồi triển khai lại. Giá trị từ nguồn ưu tiên cao hơn vẫn thắng.

**Góc nhìn khi triển khai** — Hãy kiểm tra cổng Tomcat thực tế trong log khởi động.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giá trị hiệu lực, chuyển sang [Q3](#c10q3) để xét bind theo kiểu.

---

<a id="c10q3"></a>

### Q3. Cấu hình có kiểu

**Level** — Middle

**Liên kết với Q2** — Chọn được nguồn đúng chưa bảo đảm dữ liệu hợp lệ.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối bind theo kiểu với validation lúc khởi động.

**Interviewer hỏi**

Khi nào chọn @ConfigurationProperties thay @Value? Giả sử timeout nhập sai định dạng cho trường Duration.

**Expected Answer**

Một nhóm cấu hình có cấu trúc có thể bind thành một đối tượng và kiểm tra ràng buộc ngay khi khởi động. Binding có thể thất bại trước khi client được tạo.

**Giải thích chi tiết**

Em sẽ đăng ký lớp properties, dùng kiểu Duration và kiểm tra giá trị dương bằng validation.

**Ví dụ thực hành**

```java
@Validated
@ConfigurationProperties("partner")
record PartnerProperties(@NotNull Duration timeout) {
    @AssertTrue
    public boolean isTimeoutValid() {
        return timeout != null && timeout.compareTo(Duration.ZERO) > 0;
    }
}
```

**Kiểm chứng** — Thử giá trị 500ms, giá trị âm và chuỗi sai để đối chiếu lỗi khởi động.

**Key Points**

- Bind theo kiểu
- Validation lúc khởi động

**Common Mistakes**

- Nhận tất cả dưới dạng String rồi parse mỗi lần gọi. Lỗi đơn vị có thể chỉ xuất hiện trên đường chạy ít gặp.

**Góc nhìn khi triển khai** — Đăng ký record bằng @EnableConfigurationProperties(PartnerProperties.class) và có Bean Validation trên classpath. partner.timeout=0s sẽ không qua ràng buộc.

**Follow-up Trigger** — Khi ứng viên đã giải thích được validation lúc khởi động, chuyển sang [Q4](#c10q4) để xét server nhúng.

---

<a id="c10q4"></a>

### Q4. Server nhúng

**Level** — Middle

**Liên kết với Q3** — Giá trị cổng vừa bind cần được dùng để tạo server thật.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối server nhúng với cấp cổng khi kiểm thử.

**Interviewer hỏi**

Ai khởi động Tomcat khi chạy jar web? Giả sử hai bản ứng dụng cùng yêu cầu một cổng trên cùng địa chỉ máy.

**Expected Answer**

Trong lúc làm mới web context, Boot dùng factory phù hợp để tạo server nhúng và đăng ký hạ tầng servlet. Bản sau thường không bind được và khởi động thất bại.

**Giải thích chi tiết**

Em sẽ gán cổng riêng hoặc dùng server.port=0 trong kiểm thử để hệ điều hành cấp cổng. Test này xác nhận server bind được cổng.

**Ví dụ thực hành**

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HttpTest {
    @LocalServerPort int port;
    @Test void started() { assertTrue(port > 0); }
}
```

**Kiểm chứng** — Chạy hai instance và gọi endpoint theo từng cổng thực được cấp.

**Key Points**

- Server nhúng
- Cấp cổng khi kiểm thử

**Common Mistakes**

- Cài thêm một Tomcat độc lập trên cổng đó. Cổng đã bị chiếm nên tiến trình mới vẫn xung đột.

**Góc nhìn khi triển khai** — Để kiểm tra routing, em còn gửi HTTP đến chính port đã inject.

**Follow-up Trigger** — Khi ứng viên đã giải thích được cấp cổng khi kiểm thử, chuyển sang [Q5](#c10q5) để xét vòng đời runner.

---

<a id="c10q5"></a>

### Q5. Sự kiện khởi động

**Level** — Middle

**Liên kết với Q4** — Mở cổng thành công chưa nói lên dữ liệu nghiệp vụ đã sẵn sàng.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối vòng đời runner với tín hiệu readiness.

**Interviewer hỏi**

Khi nào ApplicationReadyEvent được phát? Giả sử ApplicationRunner tải dữ liệu mất ba phút.

**Expected Answer**

Trong luồng thành công, Boot hoàn tất refresh và chạy các runner trước khi phát sự kiện sẵn sàng. Sự kiện ready đến muộn dù cổng web có thể đã mở.

**Giải thích chi tiết**

Em sẽ gắn readiness với dữ liệu tối thiểu cần thiết và tách việc làm nóng tùy chọn. Runner đồng bộ chặn tiến trình đến trạng thái ready.

**Ví dụ thực hành**

```java
@Bean
ApplicationRunner warmup(Catalog catalog) {
    return args -> catalog.loadRequiredData();
}
```

**Kiểm chứng** — Giữ runner tại một latch rồi quan sát cổng, readiness và thời điểm phát event.

**Key Points**

- Vòng đời runner
- Tín hiệu readiness

**Common Mistakes**

- Chỉ kiểm tra TCP để chuyển lưu lượng. Client có thể tới khi dữ liệu bắt buộc chưa nạp xong.

**Góc nhìn khi triển khai** — Nếu chỉ khởi chạy một future rồi trả về thì Boot không tự đợi future hoàn thành.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tín hiệu readiness, chuyển sang [Q6](#c10q6) để xét quyền truy cập.

---

<a id="c10q6"></a>

### Q6. Actuator

**Level** — Senior

**Liên kết với Q5** — Bộ cân bằng tải cần quan sát được readiness mà không mở mọi endpoint.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối quyền truy cập với exposure qua HTTP.

**Interviewer hỏi**

Vì sao có Actuator nhưng gọi metrics lại không thấy? Giả sử chỉ expose health qua HTTP.

**Expected Answer**

Endpoint cần được phép sử dụng, được expose qua kênh HTTP và đi qua kiểm soát truy cập. metrics có thể tồn tại bên trong mà không có URL công khai.

**Giải thích chi tiết**

Em sẽ chỉ mở endpoint cần dùng trên mạng quản trị và cấp quyền theo vai trò. Tách cổng chỉ giúp bố trí mạng.

**Ví dụ thực hành**

```properties
management.server.port=9091
management.endpoints.web.exposure.include=health,metrics
management.endpoint.health.show-details=when_authorized
```

**Kiểm chứng** — Thử health và metrics bằng hai tài khoản khác quyền từ đúng mạng.

**Key Points**

- Quyền truy cập
- Exposure qua HTTP

**Common Mistakes**

- Mở toàn bộ endpoint ra Internet để tiện debug. Một số endpoint có thể tiết lộ cấu hình hoặc dữ liệu vận hành.

**Góc nhìn khi triển khai** — Cấu hình này vẫn cần quy tắc xác thực và giới hạn đường vào cổng quản trị.

**Follow-up Trigger** — Khi ứng viên đã giải thích được exposure qua HTTP, đưa dữ kiện ở [Q7](#c10q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c10q7"></a>

### Q7. Ca thực tế · Từ file cấu hình đến lúc nhận traffic

**Level** — Senior

**Liên kết với Q6** — Đưa exposure qua HTTP vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Ba pod phải phục vụ sau khi nạp bảng giá.

**Vấn đề và bằng chứng** — Cổng mở ở giây 4, request bắt đầu lỗi ở giây 6, log nạp xong ở giây 42.

**Ràng buộc** — Hạ tầng đang dùng TCP probe. Một dịch vụ ngoài đôi khi mất 90 giây.

**Interviewer hỏi**

Em sửa readiness mà không gây vòng khởi động lại thế nào?

**Expected Answer**

Em so mốc runner, sự kiện ready và thời điểm gateway đưa pod vào tuyến. Nếu runner chỉ tạo future thì ready có thể đến sớm. Cũng phải kiểm tra probe đang dùng đúng cổng phục vụ.

**Giải thích chi tiết · Phương án và đánh đổi**

Tách liveness của tiến trình khỏi readiness của dữ liệu bắt buộc. Chỉ cho nhận lưu lượng khi đã có snapshot dùng được. Dùng snapshot cũ làm dự phòng cải thiện khả dụng nhưng cần giới hạn độ cũ.

**Key Points**

- Readiness phụ thuộc tập dữ liệu tối thiểu để phục vụ.
- Liveness không nên phụ thuộc mọi dịch vụ ngoài.

**Common Mistakes**

- Giả định sai — mở cổng chứng minh ứng dụng đã sẵn sàng.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Tạo cold start và làm chậm nguồn giá, quan sát request đầu tiên, thời gian ready và số lần restart.

## Conditional Follow-ups · C10

Đặt điểm rẽ tại [Q2](#c10q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Đổi file thành 8081 mà lệnh chạy vẫn có --server.port=7070, cổng nào được bind?”

  **Đáp án phản biện** — Nếu xử lý đối số CLI đang bật và không có nguồn ưu tiên cao hơn, 7070 vẫn thắng. File thay đổi chưa nói lên giá trị hiệu lực. Sau đó quay lại [Q2](#c10q2).

- **Trả lời thiếu** — “Nếu bỏ tham số CLI nhưng SERVER_PORT còn là 9090 thì sao?”

  **Ý cần bổ sung** — Trong các nguồn đã cho, biến môi trường thắng file. Xác minh bằng log bind và nguồn cấu hình có hiệu lực.

- **Trả lời đúng** — “Khi nào chọn @ConfigurationProperties thay @Value?” Đối chiếu lời giải và ví dụ tại [Q3](#c10q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c10q7). Hỏi “Em sửa readiness mà không gây vòng khởi động lại thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C10

### Junior

- Giải thích được profile của bean và tệp cấu hình theo môi trường.
- Dự đoán hành vi của ví dụ tại [Q2](#c10q2) theo thứ tự ưu tiên.

### Middle

- Lập luận được về bind theo kiểu và cấp cổng khi kiểm thử khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Chạy hai instance và gọi endpoint theo từng cổng thực được cấp.

### Senior

- Đối chiếu giá trị có hiệu lực với tình trạng sẵn sàng của dịch vụ.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Tạo cold start và làm chậm nguồn giá, quan sát request đầu tiên, thời gian ready và số lần restart.

### Red Flags

- Nhận tất cả dưới dạng String rồi parse mỗi lần gọi. Lỗi đơn vị có thể chỉ xuất hiện trên đường chạy ít gặp.
- Vẫn cho rằng mở cổng chứng minh ứng dụng đã sẵn sàng sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
