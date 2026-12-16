# Coverage Matrix · Đối chiếu với nguồn

[Tài liệu gốc](../questions-topic.md) · [Bản đồ 265 chủ đề con](knowledge-map.md) · [Hướng dẫn](README.md)

Đã đối chiếu 15 mục, 265 dòng chủ đề và 156 câu mẫu với các lượt hỏi. Một lượt có thể giải quyết nhiều câu gốc cùng cơ chế. Số câu chính không tính lặp những lần chuyển nhánh.

| Domain | Topic | Input Questions | Interview Chains | Status |
|---|---|---:|---:|---|
| Java và JVM | [Java Core](01-java/01-java-core.md) | 10 | 3 | Đã đối chiếu · 26 chủ đề con |
| Java và JVM | [Java Concurrency & Multithreading](01-java/02-concurrency.md) | 10 | 3 | Đã đối chiếu · 26 chủ đề con |
| Spring Container, Boot và AOP | [Spring Framework Core](02-spring/03-spring-core.md) | 10 | 2 | Đã đối chiếu · 15 chủ đề con |
| Spring Container, Boot và AOP | [Spring Boot](02-spring/04-spring-boot.md) | 10 | 2 | Đã đối chiếu · 16 chủ đề con |
| Spring Container, Boot và AOP | [Spring AOP](02-spring/10-spring-aop.md) | 10 | 1 | Đã đối chiếu · 11 chủ đề con |
| HTTP, REST và bảo mật | [Spring MVC & REST API](03-web/05-mvc-rest.md) | 10 | 2 | Đã đối chiếu · 20 chủ đề con |
| HTTP, REST và bảo mật | [Spring Security](03-web/06-spring-security.md) | 10 | 2 | Đã đối chiếu · 18 chủ đề con |
| Dữ liệu, giao dịch và cache | [Spring Data JPA & Hibernate](04-data/07-jpa-hibernate.md) | 12 | 3 | Đã đối chiếu · 24 chủ đề con |
| Dữ liệu, giao dịch và cache | [Transaction Management](04-data/08-transaction.md) | 12 | 2 | Đã đối chiếu · 13 chủ đề con |
| Dữ liệu, giao dịch và cache | [Database & SQL](04-data/09-database-sql.md) | 10 | 1 | Đã đối chiếu · 18 chủ đề con |
| Dữ liệu, giao dịch và cache | [Caching](04-data/11-caching.md) | 10 | 1 | Đã đối chiếu · 12 chủ đề con |
| Kiến trúc và hệ phân tán | [Microservices & Distributed Systems](05-distributed/12-microservices.md) | 12 | 1 | Đã đối chiếu · 20 chủ đề con |
| Kiến trúc và hệ phân tán | [System Design & Backend Architecture](05-distributed/15-system-design.md) | 10 | 2 | Đã đối chiếu · 18 chủ đề con |
| Kiểm thử và vận hành | [Testing trong Spring Boot](06-quality/13-testing.md) | 10 | 1 | Đã đối chiếu · 12 chủ đề con |
| Kiểm thử và vận hành | [Logging, Monitoring & Production Troubleshooting](06-quality/14-production.md) | 10 | 1 | Đã đối chiếu · 16 chủ đề con |

## 1. Java Core

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | HashMap hoạt động như thế nào bên trong? | [C02 · Q5](01-java/01-java-core.md#c02q5) |
| 2 | Khi hai key có cùng hashCode thì điều gì xảy ra? | [C02 · Q5](01-java/01-java-core.md#c02q5) |
| 3 | Tại sao override equals() thì phải override hashCode()? | [C02 · Q4](01-java/01-java-core.md#c02q4) |
| 4 | ArrayList và LinkedList khác nhau như thế nào? | [C03 · Q1](01-java/01-java-core.md#c03q1) |
| 5 | Java pass-by-value hay pass-by-reference? | [C02 · Q1](01-java/01-java-core.md#c02q1) |
| 6 | Immutable object có lợi ích gì trong concurrency? | [C02 · Q2](01-java/01-java-core.md#c02q2) · [C02 · Q3](01-java/01-java-core.md#c02q3) |
| 7 | String tại sao immutable? | [C02 · Q3](01-java/01-java-core.md#c02q3) |
| 8 | Stream khác Collection như thế nào? | [C03 · Q5](01-java/01-java-core.md#c03q5) |
| 9 | map() và flatMap() khác nhau thế nào? | [C03 · Q5](01-java/01-java-core.md#c03q5) |
| 10 | JVM Garbage Collector hoạt động như thế nào? | [C03 · Q9](01-java/01-java-core.md#c03q9) |

## 2. Java Concurrency & Multithreading

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | volatile khác synchronized như thế nào? | [C04 · Q1](01-java/02-concurrency.md#c04q1) |
| 2 | Tại sao count++ không atomic? | [C04 · Q1](01-java/02-concurrency.md#c04q1) |
| 3 | Deadlock xảy ra như thế nào? Làm sao debug? | [C04 · Q7](01-java/02-concurrency.md#c04q7) |
| 4 | Thread pool hoạt động như thế nào? | [C05 · Q3](01-java/02-concurrency.md#c05q3) |
| 5 | execute() và submit() khác nhau thế nào? | [C05 · Q2](01-java/02-concurrency.md#c05q2) |
| 6 | Future và CompletableFuture khác nhau thế nào? | [C06 · Q4](01-java/02-concurrency.md#c06q4) · [C05 · Q2](01-java/02-concurrency.md#c05q2) |
| 7 | thenApply() và thenCompose() khác nhau thế nào? | [C06 · Q4](01-java/02-concurrency.md#c06q4) |
| 8 | ThreadLocal có thể gây memory leak không? | [C05 · Q7](01-java/02-concurrency.md#c05q7) |
| 9 | Khi nào sử dụng Semaphore? | [C05 · Q5](01-java/02-concurrency.md#c05q5) |
| 10 | Virtual threads giải quyết vấn đề gì? | [C05 · Q6](01-java/02-concurrency.md#c05q6) |

## 3. Spring Framework Core

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | IoC và DI là gì? Khác nhau như thế nào? | [C07 · Q1](02-spring/03-spring-core.md#c07q1) |
| 2 | Spring Container quản lý Bean như thế nào? | [C08 · Q1](02-spring/03-spring-core.md#c08q1) · [C08 · Q2](02-spring/03-spring-core.md#c08q2) · [C07 · Q3](02-spring/03-spring-core.md#c07q3) |
| 3 | Bean được khởi tạo theo lifecycle nào? | [C08 · Q2](02-spring/03-spring-core.md#c08q2) |
| 4 | @Component và @Bean khác nhau như thế nào? | [C07 · Q3](02-spring/03-spring-core.md#c07q3) |
| 5 | @Autowired hoạt động như thế nào? | [C07 · Q5](02-spring/03-spring-core.md#c07q5) |
| 6 | Tại sao Constructor Injection được khuyến khích? | [C07 · Q1](02-spring/03-spring-core.md#c07q1) · [C08 · Q2](02-spring/03-spring-core.md#c08q2) |
| 7 | @Service có khác @Component về behavior không? | [C07 · Q2](02-spring/03-spring-core.md#c07q2) |
| 8 | Singleton Bean có thread-safe không? | [C08 · Q4](02-spring/03-spring-core.md#c08q4) |
| 9 | Circular dependency trong Spring xảy ra như thế nào? | [C07 · Q6](02-spring/03-spring-core.md#c07q6) |
| 10 | Spring AOP hoạt động như thế nào? Proxy được tạo ra khi nào? | [C08 · Q6](02-spring/03-spring-core.md#c08q6) |

## 4. Spring Boot

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | @SpringBootApplication bao gồm những annotation nào? | [C09 · Q2](02-spring/04-spring-boot.md#c09q2) |
| 2 | Spring Boot Auto-configuration hoạt động như thế nào? | [C09 · Q3](02-spring/04-spring-boot.md#c09q3) · [C09 · Q4](02-spring/04-spring-boot.md#c09q4) · [C09 · Q5](02-spring/04-spring-boot.md#c09q5) |
| 3 | Spring Boot quyết định configuration nào được áp dụng như thế nào? | [C09 · Q3](02-spring/04-spring-boot.md#c09q3) |
| 4 | @ConditionalOnClass và @ConditionalOnMissingBean dùng để làm gì? | [C09 · Q4](02-spring/04-spring-boot.md#c09q4) |
| 5 | Starter dependencies là gì? | [C09 · Q1](02-spring/04-spring-boot.md#c09q1) |
| 6 | application.yml được load như thế nào? | [C10 · Q1](02-spring/04-spring-boot.md#c10q1) · [C10 · Q2](02-spring/04-spring-boot.md#c10q2) |
| 7 | Configuration precedence trong Spring Boot như thế nào? | [C10 · Q2](02-spring/04-spring-boot.md#c10q2) |
| 8 | @Profile dùng để làm gì? | [C10 · Q1](02-spring/04-spring-boot.md#c10q1) |
| 9 | Spring Boot embedded Tomcat hoạt động như thế nào? | [C10 · Q4](02-spring/04-spring-boot.md#c10q4) |
| 10 | Làm sao tạo custom starter? | [C09 · Q5](02-spring/04-spring-boot.md#c09q5) |

## 10. Spring AOP

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | AOP là gì? Giải quyết vấn đề gì? | [C21 · Q1](02-spring/10-spring-aop.md#c21q1) |
| 2 | Advice, Pointcut, Join Point khác nhau thế nào? | [C21 · Q1](02-spring/10-spring-aop.md#c21q1) |
| 3 | Spring AOP hoạt động như thế nào? | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) · [C21 · Q1](02-spring/10-spring-aop.md#c21q1) · [C21 · Q3](02-spring/10-spring-aop.md#c21q3) |
| 4 | JDK Dynamic Proxy và CGLIB khác nhau thế nào? | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) |
| 5 | Tại sao private method không được intercept bởi Spring AOP proxy? | [C21 · Q2](02-spring/10-spring-aop.md#c21q2) |
| 6 | Tại sao self-invocation không kích hoạt AOP? | [C21 · Q3](02-spring/10-spring-aop.md#c21q3) |
| 7 | @Transactional có liên quan gì đến AOP? | [C21 · Q5](02-spring/10-spring-aop.md#c21q5) |
| 8 | Có thể tạo custom annotation và intercept nó không? | [C21 · Q4](02-spring/10-spring-aop.md#c21q4) |
| 9 | Multiple aspects được thực hiện theo thứ tự nào? | [C21 · Q5](02-spring/10-spring-aop.md#c21q5) |
| 10 | AOP có ảnh hưởng performance không? | [C21 · Q6](02-spring/10-spring-aop.md#c21q6) |

## 5. Spring MVC & REST API

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Request đi vào Spring Boot application được xử lý như thế nào? | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) · [C11 · Q2](03-web/05-mvc-rest.md#c11q2) · [C11 · Q4](03-web/05-mvc-rest.md#c11q4) · [C11 · Q7](03-web/05-mvc-rest.md#c11q7) |
| 2 | DispatcherServlet có nhiệm vụ gì? | [C11 · Q1](03-web/05-mvc-rest.md#c11q1) |
| 3 | Filter vs Interceptor khác nhau thế nào? | [C11 · Q2](03-web/05-mvc-rest.md#c11q2) |
| 4 | @Controller và @RestController khác nhau thế nào? | [C11 · Q7](03-web/05-mvc-rest.md#c11q7) |
| 5 | @RequestBody hoạt động như thế nào? | [C11 · Q4](03-web/05-mvc-rest.md#c11q4) |
| 6 | @PathVariable và @RequestParam khác nhau thế nào? | [C12 · Q2](03-web/05-mvc-rest.md#c12q2) |
| 7 | @Valid hoạt động như thế nào? | [C11 · Q5](03-web/05-mvc-rest.md#c11q5) |
| 8 | @ControllerAdvice dùng để làm gì? | [C11 · Q6](03-web/05-mvc-rest.md#c11q6) |
| 9 | PUT và PATCH khác nhau như thế nào? | [C12 · Q4](03-web/05-mvc-rest.md#c12q4) |
| 10 | Làm thế nào để thiết kế REST API idempotent? | [C12 · Q5](03-web/05-mvc-rest.md#c12q5) |

## 6. Spring Security

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Authentication và Authorization khác nhau thế nào? | [C13 · Q1](03-web/06-spring-security.md#c13q1) |
| 2 | Spring Security hoạt động như thế nào? | [C13 · Q2](03-web/06-spring-security.md#c13q2) · [C13 · Q3](03-web/06-spring-security.md#c13q3) · [C13 · Q5](03-web/06-spring-security.md#c13q5) · [C13 · Q7](03-web/06-spring-security.md#c13q7) |
| 3 | SecurityFilterChain là gì? | [C13 · Q2](03-web/06-spring-security.md#c13q2) |
| 4 | SecurityContext được lưu ở đâu? | [C13 · Q5](03-web/06-spring-security.md#c13q5) |
| 5 | JWT authentication flow hoạt động như thế nào? | [C14 · Q4](03-web/06-spring-security.md#c14q4) · [C14 · Q3](03-web/06-spring-security.md#c14q3) · [C14 · Q6](03-web/06-spring-security.md#c14q6) |
| 6 | JWT có thể bị revoke không? | [C14 · Q6](03-web/06-spring-security.md#c14q6) |
| 7 | Access token và Refresh token khác nhau thế nào? | [C14 · Q5](03-web/06-spring-security.md#c14q5) |
| 8 | CSRF là gì? Khi nào cần CSRF protection? | [C14 · Q2](03-web/06-spring-security.md#c14q2) |
| 9 | BCrypt hoạt động như thế nào? | [C13 · Q4](03-web/06-spring-security.md#c13q4) |
| 10 | hasRole() và hasAuthority() khác nhau thế nào? | [C13 · Q6](03-web/06-spring-security.md#c13q6) |

## 7. Spring Data JPA & Hibernate

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | JPA và Hibernate khác nhau thế nào? | [C15 · Q1](04-data/07-jpa-hibernate.md#c15q1) |
| 2 | Persistence Context là gì? | [C15 · Q2](04-data/07-jpa-hibernate.md#c15q2) |
| 3 | Dirty checking hoạt động như thế nào? | [C15 · Q3](04-data/07-jpa-hibernate.md#c15q3) |
| 4 | Entity lifecycle gồm những trạng thái nào? | [C15 · Q5](04-data/07-jpa-hibernate.md#c15q5) · [C15 · Q2](04-data/07-jpa-hibernate.md#c15q2) · [C15 · Q3](04-data/07-jpa-hibernate.md#c15q3) · [C15 · Q4](04-data/07-jpa-hibernate.md#c15q4) |
| 5 | Lazy loading và eager loading khác nhau thế nào? | [C16 · Q1](04-data/07-jpa-hibernate.md#c16q1) |
| 6 | N+1 query problem là gì? Làm sao xử lý? | [C16 · Q2](04-data/07-jpa-hibernate.md#c16q2) |
| 7 | CascadeType và orphanRemoval khác nhau thế nào? | [C15 · Q7](04-data/07-jpa-hibernate.md#c15q7) |
| 8 | flush() và commit() khác nhau thế nào? | [C15 · Q8](04-data/07-jpa-hibernate.md#c15q8) |
| 9 | Optimistic locking và pessimistic locking khác nhau thế nào? | [C17 · Q1](04-data/07-jpa-hibernate.md#c17q1) · [C17 · Q2](04-data/07-jpa-hibernate.md#c17q2) · [C17 · Q3](04-data/07-jpa-hibernate.md#c17q3) |
| 10 | Tại sao có LazyInitializationException? | [C16 · Q1](04-data/07-jpa-hibernate.md#c16q1) |
| 11 | save() trong Spring Data JPA hoạt động như thế nào? | [C15 · Q4](04-data/07-jpa-hibernate.md#c15q4) |
| 12 | First-level cache và second-level cache khác nhau thế nào? | [C16 · Q5](04-data/07-jpa-hibernate.md#c16q5) |

## 8. Transaction Management

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | @Transactional hoạt động như thế nào? | [C18 · Q2](04-data/08-transaction.md#c18q2) |
| 2 | Spring quản lý transaction bằng cơ chế gì? | [C18 · Q2](04-data/08-transaction.md#c18q2) |
| 3 | @Transactional sử dụng proxy hay Aspect? | [C18 · Q2](04-data/08-transaction.md#c18q2) |
| 4 | Tại sao gọi method @Transactional từ method cùng class có thể không hoạt động? | [C18 · Q3](04-data/08-transaction.md#c18q3) |
| 5 | Mặc định exception nào khiến transaction rollback? | [C18 · Q4](04-data/08-transaction.md#c18q4) |
| 6 | Checked exception có rollback không? | [C18 · Q4](04-data/08-transaction.md#c18q4) |
| 7 | Propagation.REQUIRED và REQUIRES_NEW khác nhau thế nào? | [C18 · Q6](04-data/08-transaction.md#c18q6) · [C18 · Q5](04-data/08-transaction.md#c18q5) |
| 8 | Propagation.NESTED hoạt động như thế nào? | [C18 · Q7](04-data/08-transaction.md#c18q7) |
| 9 | Isolation level là gì? | [C19 · Q1](04-data/08-transaction.md#c19q1) |
| 10 | Dirty read, non-repeatable read và phantom read là gì? | [C19 · Q1](04-data/08-transaction.md#c19q1) |
| 11 | Tại sao không nên đặt @Transactional ở Controller? | [C18 · Q2](04-data/08-transaction.md#c18q2) |
| 12 | Transaction có thể kéo dài qua HTTP call không? Tại sao không nên? | [C19 · Q2](04-data/08-transaction.md#c19q2) · [C19 · Q3](04-data/08-transaction.md#c19q3) · [C19 · Q4](04-data/08-transaction.md#c19q4) |

## 9. Database & SQL

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Index hoạt động như thế nào? | [C20 · Q4](04-data/09-database-sql.md#c20q4) |
| 2 | Khi nào database không sử dụng index? | [C20 · Q6](04-data/09-database-sql.md#c20q6) |
| 3 | Composite index hoạt động như thế nào? | [C20 · Q4](04-data/09-database-sql.md#c20q4) |
| 4 | Thứ tự các column trong composite index có quan trọng không? | [C20 · Q4](04-data/09-database-sql.md#c20q4) |
| 5 | EXPLAIN ANALYZE dùng để làm gì? | [C20 · Q6](04-data/09-database-sql.md#c20q6) |
| 6 | JOIN khác subquery như thế nào? | [C20 · Q2](04-data/09-database-sql.md#c20q2) · [C20 · Q1](04-data/09-database-sql.md#c20q1) |
| 7 | Database deadlock xảy ra như thế nào? | [C20 · Q8](04-data/09-database-sql.md#c20q8) |
| 8 | Làm sao xử lý slow query? | [C20 · Q6](04-data/09-database-sql.md#c20q6) · [C20 · Q4](04-data/09-database-sql.md#c20q4) · [C20 · Q7](04-data/09-database-sql.md#c20q7) |
| 9 | Offset pagination và cursor pagination khác nhau thế nào? | [C20 · Q5](04-data/09-database-sql.md#c20q5) |
| 10 | Connection pool là gì? Tại sao không tạo connection cho mỗi request? | [C20 · Q7](04-data/09-database-sql.md#c20q7) |

## 11. Caching

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | @Cacheable hoạt động như thế nào? | [C22 · Q1](04-data/11-caching.md#c22q1) |
| 2 | @Cacheable và @CachePut khác nhau thế nào? | [C22 · Q3](04-data/11-caching.md#c22q3) · [C22 · Q1](04-data/11-caching.md#c22q1) |
| 3 | @CacheEvict dùng để làm gì? | [C22 · Q3](04-data/11-caching.md#c22q3) |
| 4 | Cache invalidation là vấn đề gì? | [C22 · Q4](04-data/11-caching.md#c22q4) |
| 5 | Cache stampede xảy ra như thế nào? | [C22 · Q5](04-data/11-caching.md#c22q5) |
| 6 | Cache-aside pattern là gì? | [C22 · Q1](04-data/11-caching.md#c22q1) |
| 7 | Redis cache và local cache khác nhau thế nào? | [C22 · Q6](04-data/11-caching.md#c22q6) |
| 8 | Khi nào cache gây stale data? | [C22 · Q4](04-data/11-caching.md#c22q4) |
| 9 | Cache key nên thiết kế như thế nào? | [C22 · Q2](04-data/11-caching.md#c22q2) |
| 10 | Cache có đảm bảo consistency với database không? | [C22 · Q4](04-data/11-caching.md#c22q4) · [C22 · Q6](04-data/11-caching.md#c22q6) |

## 12. Microservices & Distributed Systems

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Khi nào nên sử dụng microservices? | [C23 · Q1](05-distributed/12-microservices.md#c23q1) |
| 2 | Microservices có những disadvantages nào? | [C23 · Q1](05-distributed/12-microservices.md#c23q1) |
| 3 | Service-to-service communication nên sử dụng gì? | [C23 · Q2](05-distributed/12-microservices.md#c23q2) · [C23 · Q3](05-distributed/12-microservices.md#c23q3) · [C23 · Q6](05-distributed/12-microservices.md#c23q6) |
| 4 | Retry có thể gây ra vấn đề gì? | [C23 · Q4](05-distributed/12-microservices.md#c23q4) |
| 5 | Circuit breaker hoạt động như thế nào? | [C23 · Q5](05-distributed/12-microservices.md#c23q5) |
| 6 | Saga pattern giải quyết vấn đề gì? | [C23 · Q7](05-distributed/12-microservices.md#c23q7) |
| 7 | Distributed transaction là gì? | [C23 · Q7](05-distributed/12-microservices.md#c23q7) · [C23 · Q8](05-distributed/12-microservices.md#c23q8) |
| 8 | Outbox pattern là gì? | [C23 · Q8](05-distributed/12-microservices.md#c23q8) |
| 9 | Eventual consistency là gì? | [C23 · Q7](05-distributed/12-microservices.md#c23q7) |
| 10 | Làm thế nào đảm bảo một message không được xử lý hai lần? | [C23 · Q9](05-distributed/12-microservices.md#c23q9) |
| 11 | API Gateway giải quyết vấn đề gì? | [C23 · Q3](05-distributed/12-microservices.md#c23q3) |
| 12 | Distributed tracing hoạt động như thế nào? | [C23 · Q6](05-distributed/12-microservices.md#c23q6) |

## 15. System Design & Backend Architecture

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Thiết kế hệ thống notification như thế nào? | [C26 · Q1](05-distributed/15-system-design.md#c26q1) |
| 2 | Thiết kế REST API cho hệ thống có hàng triệu users? | [C26 · Q3](05-distributed/15-system-design.md#c26q3) · [C26 · Q4](05-distributed/15-system-design.md#c26q4) · [C26 · Q6](05-distributed/15-system-design.md#c26q6) |
| 3 | Làm sao xử lý hàng nghìn requests mỗi giây? | [C26 · Q3](05-distributed/15-system-design.md#c26q3) |
| 4 | Làm sao tránh duplicate requests? | [C26 · Q6](05-distributed/15-system-design.md#c26q6) |
| 5 | Làm sao thiết kế retry mechanism? | [C26 · Q7](05-distributed/15-system-design.md#c26q7) |
| 6 | Làm sao xử lý khi một downstream service bị unavailable? | [C26 · Q5](05-distributed/15-system-design.md#c26q5) · [C26 · Q7](05-distributed/15-system-design.md#c26q7) |
| 7 | Làm sao scale Spring Boot application? | [C26 · Q3](05-distributed/15-system-design.md#c26q3) |
| 8 | Làm sao thiết kế hệ thống upload file lớn? | [C27 · Q1](05-distributed/15-system-design.md#c27q1) |
| 9 | Làm sao thiết kế job processing system? | [C27 · Q2](05-distributed/15-system-design.md#c27q2) |
| 10 | Monolith vs Microservices: khi nào lựa chọn cái nào? | [C26 · Q2](05-distributed/15-system-design.md#c26q2) |

## 13. Testing trong Spring Boot

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Unit test và integration test khác nhau thế nào? | [C24 · Q1](06-quality/13-testing.md#c24q1) · [C24 · Q4](06-quality/13-testing.md#c24q4) |
| 2 | @SpringBootTest khác @WebMvcTest thế nào? | [C24 · Q3](06-quality/13-testing.md#c24q3) |
| 3 | Mockito mock() và spy() khác nhau thế nào? | [C24 · Q2](06-quality/13-testing.md#c24q2) |
| 4 | Mock repository có nhược điểm gì? | [C24 · Q4](06-quality/13-testing.md#c24q4) |
| 5 | Test database nên sử dụng H2 hay Testcontainers? | [C24 · Q4](06-quality/13-testing.md#c24q4) |
| 6 | Test transaction rollback như thế nào? | [C24 · Q5](06-quality/13-testing.md#c24q5) |
| 7 | Tại sao test có thể pass nhưng production fail? | [C24 · Q5](06-quality/13-testing.md#c24q5) · [C24 · Q4](06-quality/13-testing.md#c24q4) · [C24 · Q6](06-quality/13-testing.md#c24q6) |
| 8 | MockMvc hoạt động như thế nào? | [C24 · Q3](06-quality/13-testing.md#c24q3) |
| 9 | Làm sao test asynchronous code? | [C24 · Q6](06-quality/13-testing.md#c24q6) |
| 10 | Làm sao tránh flaky tests? | [C24 · Q6](06-quality/13-testing.md#c24q6) |

## 14. Logging, Monitoring & Production Troubleshooting

| STT | Câu hỏi mẫu nguyên văn | Đáp án trong chuỗi |
|---:|---|---|
| 1 | Log level nên sử dụng như thế nào? | [C25 · Q1](06-quality/14-production.md#c25q1) |
| 2 | Tại sao không nên log sensitive information? | [C25 · Q1](06-quality/14-production.md#c25q1) |
| 3 | MDC là gì? | [C25 · Q2](06-quality/14-production.md#c25q2) |
| 4 | Làm sao trace một request xuyên qua nhiều microservices? | [C25 · Q3](06-quality/14-production.md#c25q3) |
| 5 | Thread dump giúp debug vấn đề gì? | [C25 · Q5](06-quality/14-production.md#c25q5) |
| 6 | Làm sao phát hiện deadlock trong production? | [C25 · Q5](06-quality/14-production.md#c25q5) |
| 7 | Làm sao điều tra high CPU? | [C25 · Q6](06-quality/14-production.md#c25q6) |
| 8 | Làm sao điều tra memory leak? | [C25 · Q7](06-quality/14-production.md#c25q7) |
| 9 | Heap dump và thread dump khác nhau thế nào? | [C25 · Q7](06-quality/14-production.md#c25q7) · [C25 · Q5](06-quality/14-production.md#c25q5) |
| 10 | Spring Boot Actuator cung cấp những gì? | [C25 · Q4](06-quality/14-production.md#c25q4) |
