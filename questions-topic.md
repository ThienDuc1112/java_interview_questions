1. Java Core
Đây là nền tảng quan trọng nhất. Interviewer thường hỏi sâu về bản chất, không chỉ syntax.
Các chủ đề
- OOP: Encapsulation, Inheritance, Polymorphism, Abstraction.
- Interface vs Abstract class.
- Overloading vs Overriding.
- equals() và hashCode().
- String, StringBuilder, StringBuffer.
- Immutable objects.
- Java Collections Framework.
- HashMap internals.
- ArrayList vs LinkedList.
- HashSet vs TreeSet.
- Comparable vs Comparator.
- Generics, wildcards, type erasure.
- Exception handling.
- Checked vs Unchecked exceptions.
- Garbage Collection.
- JVM, JRE, JDK.
- Stack vs Heap.
- Class loading.
- Reflection.
- Java 8+ features.
- Optional.
- Stream API.
- Lambda expressions.
- Functional interfaces.
- Records.
- Sealed classes.
Câu hỏi tiêu biểu
1. HashMap hoạt động như thế nào bên trong?
2. Khi hai key có cùng hashCode thì điều gì xảy ra?
3. Tại sao override equals() thì phải override hashCode()?
4. ArrayList và LinkedList khác nhau như thế nào?
5. Java pass-by-value hay pass-by-reference?
6. Immutable object có lợi ích gì trong concurrency?
7. String tại sao immutable?
8. Stream khác Collection như thế nào?
9. map() và flatMap() khác nhau thế nào?
10. JVM Garbage Collector hoạt động như thế nào?

2. Java Concurrency & Multithreading
Một trong những nhóm câu hỏi phân biệt Junior, Middle và Senior.
Các chủ đề
- Thread lifecycle.
- Runnable vs Callable.
- ExecutorService.
- Thread pool.
- Future vs CompletableFuture.
- Synchronization.
- synchronized.
- volatile.
- Atomic classes.
- CAS.
- Java Memory Model.
- Happens-before.
- Race condition.
- Deadlock.
- Livelock.
- Starvation.
- Lock, ReentrantLock.
- ReadWriteLock.
- CountDownLatch.
- CyclicBarrier.
- Semaphore.
- BlockingQueue.
- ForkJoinPool.
- ThreadLocal.
- Virtual threads.
- ConcurrentHashMap.
Câu hỏi tiêu biểu
1. volatile khác synchronized như thế nào?
2. Tại sao count++ không atomic?
3. Deadlock xảy ra như thế nào? Làm sao debug?
4. Thread pool hoạt động như thế nào?
5. execute() và submit() khác nhau thế nào?
6. Future và CompletableFuture khác nhau thế nào?
7. thenApply() và thenCompose() khác nhau thế nào?
8. ThreadLocal có thể gây memory leak không?
9. Khi nào sử dụng Semaphore?
10. Virtual threads giải quyết vấn đề gì?

3. Spring Framework Core
Hiểu Spring Core giúp bạn giải thích được tại sao Spring Boot hoạt động như vậy.
Các chủ đề
- IoC (Inversion of Control).
- DI (Dependency Injection).
- Spring Container.
- ApplicationContext vs BeanFactory.
- Bean lifecycle.
- Bean scopes.
- @Component, @Service, @Repository, @Controller.
- @Bean vs @Component.
- Constructor Injection vs Field Injection.
- Autowiring.
- Configuration.
- Spring AOP.
- Proxy.
- Circular dependency.
- ApplicationContext initialization.
Câu hỏi tiêu biểu
1. IoC và DI là gì? Khác nhau như thế nào?
2. Spring Container quản lý Bean như thế nào?
3. Bean được khởi tạo theo lifecycle nào?
4. @Component và @Bean khác nhau như thế nào?
5. @Autowired hoạt động như thế nào?
6. Tại sao Constructor Injection được khuyến khích?
7. @Service có khác @Component về behavior không?
8. Singleton Bean có thread-safe không?
9. Circular dependency trong Spring xảy ra như thế nào?
10. Spring AOP hoạt động như thế nào? Proxy được tạo ra khi nào?

4. Spring Boot
Đây là nhóm kiến thức cần thiết khi phỏng vấn Backend Developer sử dụng Spring Boot.
Các chủ đề
- Spring Boot là gì?
- Spring Boot vs Spring Framework.
- Auto-configuration.
- Starter dependencies.
- Spring Boot application lifecycle.
- @SpringBootApplication.
- Configuration properties.
- Profiles.
- Externalized configuration.
- YAML vs Properties.
- Embedded server.
- Spring Boot Actuator.
- Logging.
- Custom auto-configuration.
- Conditional annotations.
- Application events.
Câu hỏi tiêu biểu
1. @SpringBootApplication bao gồm những annotation nào?
2. Spring Boot Auto-configuration hoạt động như thế nào?
3. Spring Boot quyết định configuration nào được áp dụng như thế nào?
4. @ConditionalOnClass và @ConditionalOnMissingBean dùng để làm gì?
5. Starter dependencies là gì?
6. application.yml được load như thế nào?
7. Configuration precedence trong Spring Boot như thế nào?
8. @Profile dùng để làm gì?
9. Spring Boot embedded Tomcat hoạt động như thế nào?
10. Làm sao tạo custom starter?

5. Spring MVC & REST API
Nhóm này thường xuất hiện trong hầu hết các vòng phỏng vấn Backend.
Các chủ đề
- HTTP protocol.
- REST principles.
- HTTP methods.
- HTTP status codes.
- Request/Response lifecycle.
- DispatcherServlet.
- HandlerMapping.
- HandlerAdapter.
- Controller.
- DTO.
- Request validation.
- Exception handling.
- Interceptor.
- Filter.
- Servlet.
- Content negotiation.
- Pagination.
- API versioning.
- Idempotency.
- CORS.
Câu hỏi tiêu biểu
1. Request đi vào Spring Boot application được xử lý như thế nào?
2. DispatcherServlet có nhiệm vụ gì?
3. Filter vs Interceptor khác nhau thế nào?
4. @Controller và @RestController khác nhau thế nào?
5. @RequestBody hoạt động như thế nào?
6. @PathVariable và @RequestParam khác nhau thế nào?
7. @Valid hoạt động như thế nào?
8. @ControllerAdvice dùng để làm gì?
9. PUT và PATCH khác nhau như thế nào?
10. Làm thế nào để thiết kế REST API idempotent?
Request lifecycle
Client
  |
  v
HTTP Request
  |
  v
Servlet Container (Tomcat)
  |
  v
Filter Chain
  |
  v
DispatcherServlet
  |
  v
HandlerMapping
  |
  v
Controller
  |
  v
Service
  |
  v
Repository
  |
  v
Database
  |
  v
Response



6. Spring Security
Đây là chủ đề rất hay được hỏi sâu, đặc biệt khi dự án có authentication và authorization.
Các chủ đề
- Authentication vs Authorization.
- Security Filter Chain.
- SecurityContext.
- SecurityContextHolder.
- UserDetails.
- UserDetailsService.
- PasswordEncoder.
- BCrypt.
- Session-based authentication.
- Stateless authentication.
- JWT.
- OAuth2.
- OpenID Connect.
- CSRF.
- CORS.
- Role vs Authority.
- Method-level security.
- Access control.
Câu hỏi tiêu biểu
1. Authentication và Authorization khác nhau thế nào?
2. Spring Security hoạt động như thế nào?
3. SecurityFilterChain là gì?
4. SecurityContext được lưu ở đâu?
5. JWT authentication flow hoạt động như thế nào?
6. JWT có thể bị revoke không?
7. Access token và Refresh token khác nhau thế nào?
8. CSRF là gì? Khi nào cần CSRF protection?
9. BCrypt hoạt động như thế nào?
10. hasRole() và hasAuthority() khác nhau thế nào?
Authentication flow
Client
  |
  | Login credentials
  v
Authentication Filter
  |
  v
AuthenticationManager
  |
  v
AuthenticationProvider
  |
  v
UserDetailsService
  |
  v
Database
  |
  v
Password Verification
  |
  v
Authentication Success
  |
  v
Create Session / JWT



7. Spring Data JPA & Hibernate
Đây là nhóm rất quan trọng vì nhiều lỗi production xuất phát từ ORM, transaction và query performance.
Các chủ đề
- ORM.
- JPA vs Hibernate.
- Entity lifecycle.
- Persistence Context.
- EntityManager.
- Dirty checking.
- First-level cache.
- Second-level cache.
- Transaction.
- Lazy loading.
- Eager loading.
- N+1 query problem.
- JPQL.
- Native Query.
- Criteria API.
- Specification.
- Entity relationships.
- Cascade.
- Orphan removal.
- Fetch Join.
- Optimistic locking.
- Pessimistic locking.
- Pagination.
- Batch processing.
Câu hỏi tiêu biểu
1. JPA và Hibernate khác nhau thế nào?
2. Persistence Context là gì?
3. Dirty checking hoạt động như thế nào?
4. Entity lifecycle gồm những trạng thái nào?
5. Lazy loading và eager loading khác nhau thế nào?
6. N+1 query problem là gì? Làm sao xử lý?
7. CascadeType và orphanRemoval khác nhau thế nào?
8. flush() và commit() khác nhau thế nào?
9. Optimistic locking và pessimistic locking khác nhau thế nào?
10. Tại sao có LazyInitializationException?
11. save() trong Spring Data JPA hoạt động như thế nào?
12. First-level cache và second-level cache khác nhau thế nào?
Entity lifecycle
Transient
   |
   | persist()
   v
Managed
   |
   | detach() / clear() / close()
   v
Detached
   |
   | remove()
   v
Removed



8. Transaction Management
Đây là chủ đề thường được hỏi theo tình huống thực tế, đặc biệt khi xử lý nhiều database operations.
Các chủ đề
- ACID.
- Transaction.
- @Transactional.
- Transaction propagation.
- Transaction isolation.
- Rollback.
- Read-only transaction.
- Transaction timeout.
- Nested transactions.
- Distributed transactions.
- Database locking.
- Transaction boundaries.
- Self-invocation problem.
Câu hỏi tiêu biểu
1. @Transactional hoạt động như thế nào?
2. Spring quản lý transaction bằng cơ chế gì?
3. @Transactional sử dụng proxy hay Aspect?
4. Tại sao gọi method @Transactional từ method cùng class có thể không hoạt động?
5. Mặc định exception nào khiến transaction rollback?
6. Checked exception có rollback không?
7. Propagation.REQUIRED và REQUIRES_NEW khác nhau thế nào?
8. Propagation.NESTED hoạt động như thế nào?
9. Isolation level là gì?
10. Dirty read, non-repeatable read và phantom read là gì?
11. Tại sao không nên đặt @Transactional ở Controller?
12. Transaction có thể kéo dài qua HTTP call không? Tại sao không nên?
Transaction propagation
Propagation	Ý nghĩa
REQUIRED	Join transaction hiện tại hoặc tạo mới
REQUIRES_NEW	Luôn tạo transaction mới, suspend transaction hiện tại nếu có
SUPPORTS	Join nếu có, không thì chạy non-transactional
MANDATORY	Yêu cầu transaction hiện tại
NOT_SUPPORTED	Chạy non-transactional
NEVER	Không cho phép transaction
NESTED	Transaction nested, thường sử dụng savepoint nếu được hỗ trợ


9. Database & SQL
Backend Developer không thể chỉ hiểu ORM mà cần hiểu database.
Các chủ đề
- SQL.
- Index.
- Composite index.
- B-Tree.
- Query execution plan.
- JOIN.
- Subquery.
- Normalization.
- Denormalization.
- ACID.
- Isolation levels.
- Locking.
- Deadlock.
- Connection pool.
- Database transaction.
- Optimizing slow queries.
- Pagination.
- Database migration.
Câu hỏi tiêu biểu
1. Index hoạt động như thế nào?
2. Khi nào database không sử dụng index?
3. Composite index hoạt động như thế nào?
4. Thứ tự các column trong composite index có quan trọng không?
5. EXPLAIN ANALYZE dùng để làm gì?
6. JOIN khác subquery như thế nào?
7. Database deadlock xảy ra như thế nào?
8. Làm sao xử lý slow query?
9. Offset pagination và cursor pagination khác nhau thế nào?
10. Connection pool là gì? Tại sao không tạo connection cho mỗi request?

10. Spring AOP
Spring AOP thường được hỏi kết hợp với transaction, logging, security và caching.
Các chủ đề
- Aspect.
- Advice.
- Pointcut.
- Join point.
- Proxy.
- JDK Dynamic Proxy.
- CGLIB.
- Method interception.
- Proxy limitations.
- Self-invocation.
- Aspect ordering.
Câu hỏi tiêu biểu
1. AOP là gì? Giải quyết vấn đề gì?
2. Advice, Pointcut, Join Point khác nhau thế nào?
3. Spring AOP hoạt động như thế nào?
4. JDK Dynamic Proxy và CGLIB khác nhau thế nào?
5. Tại sao private method không được intercept bởi Spring AOP proxy?
6. Tại sao self-invocation không kích hoạt AOP?
7. @Transactional có liên quan gì đến AOP?
8. Có thể tạo custom annotation và intercept nó không?
9. Multiple aspects được thực hiện theo thứ tự nào?
10. AOP có ảnh hưởng performance không?
Minh họa
Client
  |
  v
Spring Proxy
  |
  |-- Logging Aspect
  |-- Transaction Aspect
  |-- Security Aspect
  |
  v
Actual Bean
  |
  v
Method Execution



11. Caching
Các chủ đề
- Cache abstraction.
- @Cacheable.
- @CachePut.
- @CacheEvict.
- Cache invalidation.
- Redis.
- Local cache.
- Distributed cache.
- Cache consistency.
- Cache stampede.
- TTL.
- Eviction policies.
Câu hỏi tiêu biểu
1. @Cacheable hoạt động như thế nào?
2. @Cacheable và @CachePut khác nhau thế nào?
3. @CacheEvict dùng để làm gì?
4. Cache invalidation là vấn đề gì?
5. Cache stampede xảy ra như thế nào?
6. Cache-aside pattern là gì?
7. Redis cache và local cache khác nhau thế nào?
8. Khi nào cache gây stale data?
9. Cache key nên thiết kế như thế nào?
10. Cache có đảm bảo consistency với database không?

12. Microservices & Distributed Systems
Đây là nhóm chủ đề thường xuất hiện ở các vòng Senior Backend hoặc System Design.
Các chủ đề
- Monolith vs Microservices.
- Service discovery.
- API Gateway.
- Load balancing.
- Inter-service communication.
- REST vs gRPC.
- Message queue.
- Kafka.
- RabbitMQ.
- Event-driven architecture.
- Distributed transaction.
- Saga pattern.
- Outbox pattern.
- Retry.
- Circuit breaker.
- Rate limiting.
- Idempotency.
- Distributed tracing.
- Observability.
- Eventual consistency.
Câu hỏi tiêu biểu
1. Khi nào nên sử dụng microservices?
2. Microservices có những disadvantages nào?
3. Service-to-service communication nên sử dụng gì?
4. Retry có thể gây ra vấn đề gì?
5. Circuit breaker hoạt động như thế nào?
6. Saga pattern giải quyết vấn đề gì?
7. Distributed transaction là gì?
8. Outbox pattern là gì?
9. Eventual consistency là gì?
10. Làm thế nào đảm bảo một message không được xử lý hai lần?
11. API Gateway giải quyết vấn đề gì?
12. Distributed tracing hoạt động như thế nào?

13. Testing trong Spring Boot
Các chủ đề
- Unit testing.
- Integration testing.
- Mocking.
- Mockito.
- JUnit 5.
- @SpringBootTest.
- @WebMvcTest.
- @DataJpaTest.
- Testcontainers.
- MockMvc.
- Test isolation.
- Testing transactions.
Câu hỏi tiêu biểu
1. Unit test và integration test khác nhau thế nào?
2. @SpringBootTest khác @WebMvcTest thế nào?
3. Mockito mock() và spy() khác nhau thế nào?
4. Mock repository có nhược điểm gì?
5. Test database nên sử dụng H2 hay Testcontainers?
6. Test transaction rollback như thế nào?
7. Tại sao test có thể pass nhưng production fail?
8. MockMvc hoạt động như thế nào?
9. Làm sao test asynchronous code?
10. Làm sao tránh flaky tests?

14. Logging, Monitoring & Production Troubleshooting
Các chủ đề
- SLF4J.
- Logback.
- Logging levels.
- Structured logging.
- MDC.
- Metrics.
- Spring Boot Actuator.
- Prometheus.
- Grafana.
- Distributed tracing.
- OpenTelemetry.
- Thread dump.
- Heap dump.
- CPU profiling.
- Memory leak investigation.
- Production debugging.
Câu hỏi tiêu biểu
1. Log level nên sử dụng như thế nào?
2. Tại sao không nên log sensitive information?
3. MDC là gì?
4. Làm sao trace một request xuyên qua nhiều microservices?
5. Thread dump giúp debug vấn đề gì?
6. Làm sao phát hiện deadlock trong production?
7. Làm sao điều tra high CPU?
8. Làm sao điều tra memory leak?
9. Heap dump và thread dump khác nhau thế nào?
10. Spring Boot Actuator cung cấp những gì?

15. System Design & Backend Architecture
Đây là nhóm giúp phân biệt developer chỉ implement feature với developer có khả năng thiết kế hệ thống.
Các chủ đề
- Layered Architecture.
- Clean Architecture.
- Hexagonal Architecture.
- SOLID.
- Design Patterns.
- Scalability.
- High availability.
- Fault tolerance.
- Horizontal scaling.
- Vertical scaling.
- Stateless services.
- API design.
- Rate limiting.
- Idempotency.
- Resilience.
- Data consistency.
- CQRS.
- Event-driven architecture.
Câu hỏi tiêu biểu
1. Thiết kế hệ thống notification như thế nào?
2. Thiết kế REST API cho hệ thống có hàng triệu users?
3. Làm sao xử lý hàng nghìn requests mỗi giây?
4. Làm sao tránh duplicate requests?
5. Làm sao thiết kế retry mechanism?
6. Làm sao xử lý khi một downstream service bị unavailable?
7. Làm sao scale Spring Boot application?
8. Làm sao thiết kế hệ thống upload file lớn?
9. Làm sao thiết kế job processing system?
10. Monolith vs Microservices: khi nào lựa chọn cái nào?