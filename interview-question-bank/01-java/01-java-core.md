# Java Core

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)

<a id="c01"></a>

## Interview Chain 01 · Mở rộng thanh toán bằng plugin

**Mục tiêu** — Thiết kế hợp đồng cho nhiều kênh thanh toán và khoanh vùng lỗi khi nạp plugin.

**Kiến thức cần đánh giá** — Đóng gói · Đa hình · Overload và override · Sealed class · Class loading và reflection · Ngoại lệ.

**Độ khó** — Junior → Middle → Senior

---

<a id="c01q1"></a>

### Q1. Đóng gói

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối quy tắc số dư với ranh giới đóng gói.

**Interviewer hỏi**

Vì sao ví điện tử cần phương thức rút tiền riêng? Giả sử ví có 50 mà khách rút 70.

**Expected Answer**

Đóng gói giúp ví tự bảo vệ quy tắc số dư bằng cách kiểm tra mọi thay đổi tại một chỗ. Yêu cầu phải bị từ chối và số dư vẫn là 50.

**Giải thích chi tiết**

Em sẽ ẩn số dư, kiểm tra số tiền dương và đủ tiền trước khi trừ trong withdraw. Đoạn này bảo vệ quy tắc trong một lần gọi.

**Ví dụ thực hành**

```java
void withdraw(long amount) {
    if (amount <= 0 || amount > balance) {
        throw new IllegalArgumentException("Số tiền không hợp lệ");
    }
    balance -= amount;
}
```

**Kiểm chứng** — Thử rút âm, rút đúng 50 và rút quá số dư trên ba ví độc lập.

**Key Points**

- Quy tắc số dư
- Ranh giới đóng gói

**Common Mistakes**

- Để controller kiểm tra rồi gọi setter. Job chạy đêm cũng có thể gọi setter và bỏ qua quy tắc.

**Góc nhìn khi triển khai** — Nếu hai request rút cùng lúc, em còn phải bảo vệ cả bước kiểm tra và trừ tiền, chẳng hạn bằng UPDATE có điều kiện trong database.

**Follow-up Trigger** — Khi ứng viên đã giải thích được ranh giới đóng gói, chuyển sang [Q2](#c01q2) để xét hợp đồng chung.

---

<a id="c01q2"></a>

### Q2. Đa hình

**Level** — Middle

**Liên kết với Q1** — Quy tắc ví đã nằm trong ví, còn checkout cần gọi nhiều cách trả tiền.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối hợp đồng chung với trạng thái kế thừa.

**Interviewer hỏi**

Khi nào em chọn interface thay cho abstract class? Giả sử biến Payment trỏ tới đối tượng Card và gọi pay() đã được override.

**Expected Answer**

Interface mô tả việc đối tượng làm được. Lớp trừu tượng tiện khi các lớp con thực sự chung trạng thái và cách khởi tạo. JVM gọi phiên bản của Card theo kiểu thật của đối tượng.

**Giải thích chi tiết**

Em sẽ trừu tượng hóa pay qua Payment và truyền từng cách trả tiền vào Checkout. Checkout chỉ biết hợp đồng pay. Kế thừa lớp còn kéo theo constructor và invariant của lớp cha. Một lớp chỉ có một superclass trực tiếp nhưng có thể triển khai nhiều interface.

**Ví dụ thực hành**

```java
interface Payment { void pay(long amount); }
class Checkout {
    void submit(Payment method, long total) {
        method.pay(total);
    }
}
```

**Kiểm chứng** — Chạy cùng kịch bản thanh toán với hai triển khai và kiểm tra nơi nhận tiền.

**Key Points**

- Hợp đồng chung
- Trạng thái kế thừa

**Common Mistakes**

- Kế thừa Card để viết thanh toán tiền mặt. Tiền mặt sẽ phải mang theo các ràng buộc về số thẻ.

**Góc nhìn khi triển khai** — Khi thêm ví điện tử, em cung cấp một triển khai Payment mới mà không sửa nhánh xử lý thẻ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được trạng thái kế thừa, chuyển sang [Q3](#c01q3) để xét kiểu khai báo khi overload.

---

<a id="c01q3"></a>

### Q3. Overload và override

**Level** — Middle

**Liên kết với Q2** — Cùng tên pay chưa đủ để biết Java chọn hàm nào.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối kiểu khai báo khi overload với kiểu thực khi override.

**Interviewer hỏi**

Java chọn chữ ký phương thức ở thời điểm nào? Với hai overload log(Object) và log(String), biến Object x = "hi" sẽ vào nhánh nào? Nếu thêm log(Integer), lời gọi log(null) có biên dịch được không?

**Expected Answer**

Compiler giải quyết overload theo kiểu khai báo của đối số. Với phương thức instance có thể override, kiểu thật của bên nhận quyết định phần thân chạy. Chữ ký được chọn là log(Object) dù giá trị là chuỗi.

**Giải thích chi tiết**

Em sẽ dùng tên riêng khi hai thao tác khác nghĩa hoặc khai báo kiểu đối số rõ ràng. Hai lời gọi truyền cùng một đối tượng.

**Ví dụ thực hành**

```java
static String log(Object x) { return "Object"; }
static String log(String x) { return "String"; }

Object x = "hi";
System.out.println(log(x));          // Object
System.out.println(log((String) x)); // String
```

**Kiểm chứng** — Biên dịch các lời gọi với String, Object và null có ép kiểu rồi xem nhánh được gọi.

**Key Points**

- Kiểu khai báo khi overload
- Kiểu thực khi override

**Common Mistakes**

- Thêm log(Integer) rồi gọi log(null). String và Integer không bao hàm nhau nên lời gọi trở nên mơ hồ.

**Góc nhìn khi triển khai** — Phép ép kiểu làm thay đổi thông tin mà compiler dùng để chọn chữ ký.

**Follow-up Trigger** — Khi ứng viên đã giải thích được kiểu thực khi override, chuyển sang [Q4](#c01q4) để xét phạm vi kiểu con.

---

<a id="c01q4"></a>

### Q4. Sealed class

**Level** — Middle

**Liên kết với Q3** — Tập phương thức đã rõ, giờ bên gọi phải xử lý đủ các kết quả trả về.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phạm vi kiểu con với switch bao phủ đủ nhánh.

**Interviewer hỏi**

Khi nào em giới hạn lớp con bằng sealed? Giả sử thêm kiểu Pending vào Result đang được xử lý bằng switch exhaustive trên Java 21 không có default.

**Expected Answer**

Khi miền nghiệp vụ có tập biến thể được kiểm soát, sealed cho biết chính xác những kiểu con trực tiếp nào được phép. Khi biên dịch lại, các switch thiếu trường hợp mới có thể bị báo lỗi.

**Giải thích chi tiết**

Em sẽ khai báo các biến thể bằng record và xử lý riêng từng nhánh của Result. Ví dụ dùng pattern matching của Java 21.

**Ví dụ thực hành**

```java
sealed interface Result permits Paid, Pending {}
record Paid(long id) implements Result {}
record Pending() implements Result {}

String label(Result r) {
    return switch (r) {
        case Paid p -> "Đã trả " + p.id();
        case Pending p -> "Đang chờ";
    };
}
```

**Kiểm chứng** — Thêm tạm một biến thể được phép rồi biên dịch lại các nơi tiêu thụ kết quả.

**Key Points**

- Phạm vi kiểu con
- Switch bao phủ đủ nhánh

**Common Mistakes**

- Thêm default luôn trả thành công. Trạng thái chờ sẽ bị ghi nhận sai và người dùng tưởng giao dịch hoàn tất.

**Góc nhìn khi triển khai** — Nếu thêm Failed vào permits và định nghĩa lớp tương ứng, switch cần bổ sung nhánh để bao phủ đủ các kiểu.

**Follow-up Trigger** — Khi ứng viên đã giải thích được switch bao phủ đủ nhánh, chuyển sang [Q5](#c01q5) để xét danh tính lớp theo loader.

---

<a id="c01q5"></a>

### Q5. Class loading và reflection

**Level** — Middle

**Liên kết với Q4** — Kết quả có thể đóng nhưng các kênh thanh toán cần nạp thêm từ jar.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối danh tính lớp theo loader với giới hạn của reflection.

**Interviewer hỏi**

Vì sao cùng tên lớp vẫn có thể ép kiểu thất bại? Giả sử hai plugin tự nạp hai bản của cùng interface.

**Expected Answer**

Danh tính lớp bao gồm cả tên đầy đủ và class loader định nghĩa lớp đó. Đối tượng triển khai bản thứ nhất không nhất thiết là instance của bản thứ hai.

**Giải thích chi tiết**

Em sẽ nạp API chung ở loader cha và chỉ tách phần triển khai plugin. Hai loader khác nhau vẫn có thể dùng chung interface do cha nạp. Khi dùng reflection, getMethod tra phương thức public theo tên và kiểu tham số. invoke vẫn kiểm tra quyền truy cập. Nếu thân phương thức ném lỗi, cần xem cause của InvocationTargetException.

**Ví dụ thực hành**

```java
Class<?> api = Payment.class;
Class<?> impl = plugin.getClass();
System.out.println(api.getClassLoader());
System.out.println(impl.getClassLoader());
System.out.println(api.isAssignableFrom(impl));
```

**Kiểm chứng** — In getClassLoader của hai Class rồi kiểm tra isAssignableFrom trước khi đăng ký.

**Key Points**

- Danh tính lớp theo loader
- Giới hạn của reflection

**Common Mistakes**

- Dùng reflection gọi phương thức theo tên để bỏ qua mọi kiểm tra. Sai chữ ký và quyền truy cập chỉ bị phát hiện lúc chạy.

**Góc nhìn khi triển khai** — Phép isAssignableFrom mới cho biết kiểu có tương thích hay không.

**Follow-up Trigger** — Khi ứng viên đã giải thích được giới hạn của reflection, chuyển sang [Q6](#c01q6) để xét checked và unchecked.

---

<a id="c01q6"></a>

### Q6. Ngoại lệ

**Level** — Senior

**Liên kết với Q5** — Nạp plugin còn phải đọc và đóng tài nguyên kể cả khi khởi tạo thất bại.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối checked và unchecked với lỗi gốc và suppressed exception.

**Interviewer hỏi**

Checked exception khác unchecked ở ràng buộc nào? Giả sử đọc tệp thất bại và close cũng ném lỗi trong try-with-resources.

**Expected Answer**

Với checked exception, compiler yêu cầu bắt hoặc khai báo throws. RuntimeException và các lớp con không có yêu cầu này. Lỗi đọc là lỗi chính và lỗi đóng được lưu trong getSuppressed().

**Giải thích chi tiết**

Em sẽ bắt lỗi tại nơi có thể xử lý hoặc bọc bằng ngoại lệ có ngữ cảnh và giữ cause. Có thể xem ex.getSuppressed() trên lỗi gốc.

**Ví dụ thực hành**

```java
try (var in = Files.newBufferedReader(path)) {
    return in.readLine();
} catch (IOException ex) {
    throw new UncheckedIOException("Không đọc được tệp nhập", ex);
}
```

**Kiểm chứng** — Dùng tài nguyên giả ném hai lỗi rồi kiểm tra nguyên nhân và lỗi bị nén.

**Key Points**

- Checked và unchecked
- Lỗi gốc và suppressed exception

**Common Mistakes**

- Bắt Exception rồi trả danh sách rỗng. Người gọi sẽ hiểu nhầm sự cố đọc thành tệp hợp lệ không có dữ liệu.

**Góc nhìn khi triển khai** — Giữ cause giúp người trực phân biệt lỗi mở tệp, lỗi đọc và lỗi đóng tài nguyên.

**Follow-up Trigger** — Khi ứng viên đã giải thích được lỗi gốc và suppressed exception, đưa dữ kiện ở [Q7](#c01q7) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c01q7"></a>

### Q7. Ca thực tế · Mở rộng thanh toán bằng plugin

**Level** — Senior

**Liên kết với Q6** — Đưa lỗi gốc và suppressed exception vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Một checkout nạp plugin từ jar và phải giữ được thanh toán thẻ cũ.

**Vấn đề và bằng chứng** — Sau nâng cấp, 1 trong 3 máy báo ClassCastException dù hai tên interface giống nhau.

**Ràng buộc** — Không thể dừng cả cụm. Có cả bản API trong thư mục chung và trong jar mới.

**Interviewer hỏi**

Em phân biệt lỗi đóng gói với lỗi chọn overload thế nào?

**Expected Answer**

Em tạm rút máy lỗi khỏi tuyến thanh toán và so class loader, nguồn jar và chữ ký mà từng bản gọi. Nếu hai Class khác danh tính thì đổi overload không giải quyết phép ép kiểu.

**Giải thích chi tiết · Phương án và đánh đổi**

Kiểm tra thêm việc hai bản dùng ABI khác nhau. Dùng chung API ở loader cha giúp ổn định kiểu nhưng đòi hỏi quản lý tương thích. Cô lập sau biên DTO tốn chi phí chuyển đổi.

**Key Points**

- Cùng tên lớp chưa đủ, cần so defining loader.
- Phân biệt lỗi kiểu lúc chạy và lỗi liên kết do lệch phiên bản.

**Common Mistakes**

- Giả định sai — tên đầy đủ của lớp đủ chứng minh hai kiểu tương thích.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Nạp hai phiên bản cạnh nhau, kiểm tra isAssignableFrom rồi chạy đơn thử cho cả thẻ lẫn plugin.

## Conditional Follow-ups · C01

Đặt điểm rẽ tại [Q2](#c01q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Thanh toán tiền mặt sẽ trả số thẻ nào nếu kế thừa Card? Nếu phải trả null, hợp đồng của Card còn đúng không?”

  **Đáp án phản biện** — Một lớp con phải dùng được ở nơi cần lớp cha. Ép tiền mặt mang invariant của thẻ khiến caller có thể lỗi dù thao tác tiền mặt hợp lệ. Sau đó quay lại [Q2](#c01q2).

- **Trả lời thiếu** — “Nếu hai kênh dùng chung bước kiểm tra hạn mức, em đặt ở đâu?”

  **Ý cần bổ sung** — Tách chính sách hạn mức để dùng qua composition. Abstract class phù hợp khi các lớp con thật sự chung quy trình và trạng thái cần bảo vệ.

- **Trả lời đúng** — “Java chọn chữ ký phương thức ở thời điểm nào?” Đối chiếu lời giải và ví dụ tại [Q3](#c01q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q7](#c01q7). Hỏi “Em phân biệt lỗi đóng gói với lỗi chọn overload thế nào?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C01

### Junior

- Giải thích được quy tắc số dư và ranh giới đóng gói.
- Dự đoán hành vi của ví dụ tại [Q2](#c01q2) theo hợp đồng chung.

### Middle

- Lập luận được về kiểu khai báo khi overload và switch bao phủ đủ nhánh khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Thêm tạm một biến thể được phép rồi biên dịch lại các nơi tiêu thụ kết quả.

### Senior

- Thiết kế hợp đồng cho nhiều kênh thanh toán và khoanh vùng lỗi khi nạp plugin.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Nạp hai phiên bản cạnh nhau, kiểm tra isAssignableFrom rồi chạy đơn thử cho cả thẻ lẫn plugin.

### Red Flags

- Thêm log(Integer) rồi gọi log(null). String và Integer không bao hàm nhau nên lời gọi trở nên mơ hồ.
- Vẫn cho rằng tên đầy đủ của lớp đủ chứng minh hai kiểu tương thích sau khi xem dữ kiện trái chiều.

<a id="c02"></a>

## Interview Chain 02 · Giỏ hàng mất dấu sản phẩm

**Mục tiêu** — Theo dõi tham chiếu, khóa và định nghĩa trùng trong từng cấu trúc dữ liệu.

**Kiến thức cần đánh giá** — Truyền tham số · Record · String · equals và hashCode · HashMap · Khóa thay đổi · Thứ tự trong Set.

**Độ khó** — Junior → Middle → Senior

---

<a id="c02q1"></a>

### Q1. Truyền tham số

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối bản sao tham chiếu với gán lại và sửa tại chỗ.

**Interviewer hỏi**

Java truyền đối tượng theo cách nào? Giả sử hàm thêm A vào list rồi gán tham số bằng list mới.

**Expected Answer**

Java truyền theo giá trị. Với đối tượng, thứ được sao chép là giá trị tham chiếu nên hai biến có thể cùng trỏ một nơi. Bên gọi vẫn thấy A trong danh sách ban đầu. Phép gán sau chỉ đổi biến cục bộ.

**Giải thích chi tiết**

Em sẽ sao chép danh sách trước khi sửa và trả kết quả qua giá trị trả về. Sau phép gán, xs trỏ sang danh sách khác.

**Ví dụ thực hành**

```java
static void change(List<String> xs) {
    xs.add("A");
    xs = new ArrayList<>();
    xs.add("B");
}

var original = new ArrayList<String>();
change(original);
System.out.println(original); // [A]
```

**Kiểm chứng** — Giữ tham chiếu gốc, so nội dung hai list sau lời gọi và thử cả phần tử mutable.

**Key Points**

- Bản sao tham chiếu
- Gán lại và sửa tại chỗ

**Common Mistakes**

- Đặt tham số thành final để bảo vệ dữ liệu. final chỉ cấm gán lại biến, thao tác add vẫn được phép.

**Góc nhìn khi triển khai** — Thêm B chỉ tác động lên danh sách mới.

**Follow-up Trigger** — Khi ứng viên đã giải thích được gán lại và sửa tại chỗ, chuyển sang [Q2](#c02q2) để xét bất biến nông.

---

<a id="c02q2"></a>

### Q2. Record

**Level** — Junior

**Liên kết với Q1** — Tham chiếu bị chia sẻ khiến việc chụp giỏ hàng trước thanh toán trở nên cần thiết.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối bất biến nông với bản sao phòng vệ.

**Interviewer hỏi**

Record có đủ để chia sẻ dữ liệu bất biến giữa các luồng không? Giả sử record Cart giữ trực tiếp List do caller truyền vào rồi caller gọi clear.

**Expected Answer**

Record cố định các tham chiếu thành phần nhưng đối tượng phía sau tham chiếu vẫn có thể thay đổi. Giỏ hàng nhìn qua accessor cũng trở thành rỗng dù không hề có setter.

**Giải thích chi tiết**

Em sẽ dùng List.copyOf trong constructor và sao chép sâu nếu phần tử có thể thay đổi. Đây là compact constructor. Java gán tham số đã chuẩn hóa vào field sau thân constructor. Đối tượng bất biến được công bố đúng cách có thể được nhiều luồng đọc mà không cần khóa từng lần. Thay cả giỏ hàng bằng phiên bản mới vẫn cần phối hợp giữa các luồng ghi.

**Ví dụ thực hành**

```java
record Cart(List<String> items) {
    Cart { items = List.copyOf(items); }
}
```

**Kiểm chứng** — Sửa cả list gốc lẫn một phần tử sau khi tạo Cart và đọc từ luồng khác qua Future.

**Key Points**

- Bất biến nông
- Bản sao phòng vệ

**Common Mistakes**

- Bọc list gốc bằng unmodifiableList. Bên giữ list ban đầu vẫn sửa được dữ liệu mà view nhìn thấy.

**Góc nhìn khi triển khai** — List.copyOf cũng từ chối phần tử null.

**Follow-up Trigger** — Khi ứng viên đã giải thích được bản sao phòng vệ, chuyển sang [Q3](#c02q3) để xét nội dung chuỗi ổn định.

---

<a id="c02q3"></a>

### Q3. String

**Level** — Middle

**Liên kết với Q2** — Bản sao nông ở đây chỉ đủ vì phần tử là chuỗi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối nội dung chuỗi ổn định với so sánh theo giá trị.

**Interviewer hỏi**

Tính bất biến của String giúp ích gì? Giả sử gọi s.trim() mà không nhận kết quả với s chứa khoảng trắng ở hai đầu.

**Expected Answer**

Nhiều nơi có thể dùng chung một chuỗi, kể cả chuỗi trong pool, mà nội dung và kết quả băm vẫn ổn định. Chuỗi gốc vẫn giữ khoảng trắng nên tra mã sản phẩm có thể thất bại.

**Giải thích chi tiết**

Em sẽ nhận kết quả chuẩn hóa vào biến riêng rồi so nội dung bằng equals. String có thể được chia sẻ trong pool hoặc dùng làm khóa. Nếu một nơi được phép đổi nội dung tại chỗ, những nơi giữ cùng tham chiếu có thể bị đổi giá trị và thông tin băm sau khi lưu.

**Ví dụ thực hành**

```java
String raw = "  SKU-1  ";
raw.trim();
System.out.println(raw.equals("SKU-1"));        // false
System.out.println(raw.trim().equals("SKU-1")); // true
```

**Kiểm chứng** — Dùng chuỗi tạo từ dữ liệu đọc vào và một literal cùng nội dung để thử.

**Key Points**

- Nội dung chuỗi ổn định
- So sánh theo giá trị

**Common Mistakes**

- So chuỗi bằng toán tử ==. Hai chuỗi cùng nội dung có thể là hai đối tượng khác nhau.

**Góc nhìn khi triển khai** — Nếu đầu vào có khoảng trắng Unicode, em xem xét strip() và thống nhất quy tắc chuẩn hóa với nơi lưu khóa.

**Follow-up Trigger** — Khi ứng viên đã giải thích được so sánh theo giá trị, chuyển sang [Q4](#c02q4) để xét điều kiện bằng nhau.

---

<a id="c02q4"></a>

### Q4. equals và hashCode

**Level** — Middle

**Liên kết với Q3** — Khi dùng mã chuỗi trong khóa tự định nghĩa, hợp đồng bằng nhau chuyển sang lớp khóa.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối điều kiện bằng nhau với tính nhất quán của hash.

**Interviewer hỏi**

Hai đối tượng bằng nhau phải tuân thủ hợp đồng nào? Giả sử hai User bằng nhau theo id nhưng băm theo email khác nhau.

**Expected Answer**

Khi equals trả true, hai giá trị hashCode phải bằng nhau để cấu trúc băm tìm đúng nhóm ứng viên. HashSet có thể giữ cả hai vì chúng đi vào các vị trí tìm kiếm khác nhau.

**Giải thích chi tiết**

Em sẽ chọn cùng bộ trường ổn định cho equals và hashCode, chẳng hạn mã khách hàng. Record tự sinh equals và hashCode theo các thành phần.

**Ví dụ thực hành**

```java
record UserKey(long id) {}
var users = new HashSet<UserKey>();
users.add(new UserKey(42));
System.out.println(users.add(new UserKey(42))); // false
```

**Kiểm chứng** — Thêm hai bản sao cùng mã vào Set rồi tìm bằng bản thứ ba và kiểm tra kích thước.

**Key Points**

- Điều kiện bằng nhau
- Tính nhất quán của hash

**Common Mistakes**

- Cho mọi đối tượng trả hashCode bằng 1. Hợp đồng vẫn đúng nhưng nhiều phần tử va chạm làm tăng chi phí tra cứu.

**Góc nhìn khi triển khai** — Nếu thêm email vào record này thì tiêu chí nhận diện cũng đổi.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tính nhất quán của hash, chuyển sang [Q5](#c02q5) để xét chọn bucket.

---

<a id="c02q5"></a>

### Q5. HashMap

**Level** — Middle

**Liên kết với Q4** — Hai khóa bằng nhau phải cùng hash, nhưng chiều ngược lại cần kiểm tra.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chọn bucket với phân biệt khóa va chạm.

**Interviewer hỏi**

HashMap tìm giá trị từ key như thế nào? Giả sử hai khóa khác nhau có cùng hashCode.

**Expected Answer**

HashMap dùng mã băm đã trộn để chọn bucket rồi xét mã băm và so sánh khóa trong bucket đó. Cả hai vẫn lưu được. Chỉ khi khóa bằng nhau thì put mới thay giá trị cũ.

**Giải thích chi tiết**

Em sẽ giữ nguyên khóa nghiệp vụ và để Map giải quyết va chạm bằng phép so sánh khóa. Hai chuỗi này có cùng mã băm Java nhưng equals trả false. Trong OpenJDK 21, với bảng có độ dài là lũy thừa của hai, chỉ số dùng các bit thấp của hash đã trộn. Một bucket đông có thể chuyển sang dạng cây khi đủ điều kiện. Đây là chi tiết triển khai, hợp đồng Map không quy định ngưỡng cây hóa.

**Ví dụ thực hành**

```java
var map = new HashMap<String, Integer>();
map.put("FB", 1);
map.put("Ea", 2);
System.out.println("FB".hashCode() == "Ea".hashCode()); // true
System.out.println(map.size()); // 2
```

**Kiểm chứng** — Tạo hai khóa cố ý trùng hash, cập nhật một khóa và đọc lại cả hai.

**Key Points**

- Chọn bucket
- Phân biệt khóa va chạm

**Common Mistakes**

- Dùng riêng mã băm làm mã đơn hàng. Hai đơn hợp lệ có thể ghi đè nhau vì mã băm không duy nhất.

**Góc nhìn khi triển khai** — Nếu put lại FB với giá trị 3 thì size vẫn bằng 2.

**Follow-up Trigger** — Khi ứng viên đã giải thích được phân biệt khóa va chạm, chuyển sang [Q6](#c02q6) để xét hash lúc chèn.

---

<a id="c02q6"></a>

### Q6. Khóa thay đổi

**Level** — Middle

**Liên kết với Q5** — Tìm đúng bucket còn phụ thuộc khóa không đổi kể từ lần put.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối hash lúc chèn với trường nhận diện bất biến.

**Interviewer hỏi**

Vì sao Map vẫn có phần tử nhưng get lại trả null? Giả sử đổi tên thuộc trường tính hash sau khi put khiến hash thay đổi.

**Expected Answer**

Map lưu thông tin băm lúc chèn và không tự sắp xếp lại khi thuộc tính của khóa thay đổi. Tìm bằng chính đối tượng đó cũng có thể trượt trong khi duyệt entrySet vẫn thấy nó.

**Giải thích chi tiết**

Em sẽ dùng ID bất biến làm khóa và đặt tên có thể sửa trong value. Có thể chụp khóa bằng List.copyOf(key) trước khi put và tra bằng danh sách có nội dung ban đầu.

**Ví dụ thực hành**

```java
var key = new ArrayList<>(List.of("A"));
var map = new HashMap<List<String>, Integer>();
map.put(key, 1);
key.add("B");
System.out.println(map.get(key)); // null trên OpenJDK 21
```

**Kiểm chứng** — Đổi tên sau khi lưu rồi kiểm tra cả get và remove bằng ID ban đầu.

**Key Points**

- Hash lúc chèn
- Trường nhận diện bất biến

**Common Mistakes**

- Tăng initialCapacity. Sức chứa không khắc phục sự khác biệt giữa hash cũ và mới.

**Góc nhìn khi triển khai** — Ở đây phần tử String đã bất biến.

**Follow-up Trigger** — Khi ứng viên đã giải thích được trường nhận diện bất biến, chuyển sang [Q7](#c02q7) để xét equals và compare bằng 0.

---

<a id="c02q7"></a>

### Q7. Thứ tự trong Set

**Level** — Senior

**Liên kết với Q6** — Nếu chuyển từ băm sang sắp thứ tự, tiêu chí trùng cũng thay đổi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối equals và compare bằng 0 với tiêu chí phụ khi bằng lương.

**Interviewer hỏi**

TreeSet xác định phần tử trùng bằng cách nào? Giả sử Comparator chỉ xét lương của hai nhân viên cùng lương.

**Expected Answer**

TreeSet coi hai phần tử là một khi phép so sánh trả 0. HashSet dựa trên hashCode và equals. Lần thêm thứ hai trả false dù hai người có mã khác nhau.

**Giải thích chi tiết**

Em sẽ truyền Comparator theo ngữ cảnh và thêm tiêu chí ID để phân biệt khi bằng lương, giữ nhất quán với equals. Lương là khóa sắp xếp chính, ID chỉ được xét khi bằng lương.

**Ví dụ thực hành**

```java
record Employee(long id, int salary) {}
var order = Comparator.comparingInt(Employee::salary)
                      .thenComparingLong(Employee::id);
var staff = new TreeSet<>(order);
staff.add(new Employee(1, 500));
staff.add(new Employee(2, 500)); // true
```

**Kiểm chứng** — Thêm hai người cùng lương rồi kiểm tra size, thứ tự và contains.

**Key Points**

- Equals và compare bằng 0
- Tiêu chí phụ khi bằng lương

**Common Mistakes**

- Đổi thứ tự tự nhiên Comparable theo từng màn hình. Một lớp chỉ có một cách compareTo nên các nhu cầu sắp xếp dễ xung đột.

**Góc nhìn khi triển khai** — Nếu nghiệp vụ coi ID là duy nhất dù lương đổi, em lưu theo Map rồi sắp khi đọc.

**Follow-up Trigger** — Khi ứng viên đã giải thích được tiêu chí phụ khi bằng lương, đưa dữ kiện ở [Q8](#c02q8) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c02q8"></a>

### Q8. Ca thực tế · Giỏ hàng mất dấu sản phẩm

**Level** — Senior

**Liên kết với Q7** — Đưa tiêu chí phụ khi bằng lương vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Dịch vụ giỏ hàng phải giữ đúng một dòng cho mỗi SKU.

**Vấn đề và bằng chứng** — Sau đổi nhãn hiển thị, 4 trong 100 giỏ có dòng nhìn giống nhau và tìm theo khóa cũ bị trượt.

**Ràng buộc** — Không được gộp hai biến thể khác màu. Một tiến trình nhập hàng vẫn dùng khóa cũ.

**Interviewer hỏi**

Em xác định thế nào là trùng trước khi dọn dữ liệu?

**Expected Answer**

Em chụp hai khóa cùng thời điểm và so SKU, màu, equals, hash và lịch sử sửa. Nếu nhãn tham gia tính hash thì đổi nhãn có thể làm lệch bucket. Nếu SKU đầu vào khác cách chuẩn hóa thì nguyên nhân nằm trước Map.

**Giải thích chi tiết · Phương án và đánh đổi**

Chuyển sang khóa bất biến gồm thuộc tính nhận diện, xây lại chỉ mục từ dữ liệu gốc và báo xung đột. Gộp tự động rẻ nhưng có thể mất số lượng hoặc sai biến thể.

**Key Points**

- Khóa phải giữ được cả SKU lẫn biến thể.
- Cần phát hiện xung đột trước khi xây lại chỉ mục.

**Common Mistakes**

- Giả định sai — nhìn trùng tên là có thể xóa một dòng.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Thử đổi nhãn, hai màu cùng SKU và thêm lại cùng màu. Đối chiếu tổng số lượng từng biến thể.

## Conditional Follow-ups · C02

Đặt điểm rẽ tại [Q2](#c02q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu record tự bảo vệ danh sách thì tại sao clear trên biến gốc lại đổi số phần tử trong giỏ?”

  **Đáp án phản biện** — Accessor trả tham chiếu tới cùng list. Trường final chỉ bảo vệ việc gán lại. Hãy vẽ hai mũi tên tới một đối tượng rồi thử lại sau copyOf. Sau đó quay lại [Q2](#c02q2).

- **Trả lời thiếu** — “Đổi String thành Line có setter thì List.copyOf còn đủ không?”

  **Ý cần bổ sung** — Hai list vẫn có thể trỏ tới cùng Line. Cần sao chép phần tử có thể thay đổi hoặc dùng kiểu giá trị bất biến.

- **Trả lời đúng** — “Tính bất biến của String giúp ích gì?” Đối chiếu lời giải và ví dụ tại [Q3](#c02q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q8](#c02q8). Hỏi “Em xác định thế nào là trùng trước khi dọn dữ liệu?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C02

### Junior

- Giải thích được bản sao tham chiếu và gán lại và sửa tại chỗ.
- Dự đoán hành vi của ví dụ tại [Q2](#c02q2) theo bất biến nông.

### Middle

- Lập luận được về nội dung chuỗi ổn định và tính nhất quán của hash khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Thêm hai bản sao cùng mã vào Set rồi tìm bằng bản thứ ba và kiểm tra kích thước.

### Senior

- Theo dõi tham chiếu, khóa và định nghĩa trùng trong từng cấu trúc dữ liệu.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Thử đổi nhãn, hai màu cùng SKU và thêm lại cùng màu. Đối chiếu tổng số lượng từng biến thể.

### Red Flags

- So chuỗi bằng toán tử ==. Hai chuỗi cùng nội dung có thể là hai đối tượng khác nhau.
- Vẫn cho rằng nhìn trùng tên là có thể xóa một dòng sau khi xem dữ kiện trái chiều.

<a id="c03"></a>

## Interview Chain 03 · Đường xuất báo cáo triệu dòng

**Mục tiêu** — Từ kiểu dữ liệu đầu vào tới chi phí cấp phát và vòng đời bộ nhớ.

**Kiến thức cần đánh giá** — ArrayList và LinkedList · Generics · Type erasure · Lambda · Stream API · Optional · Ghép chuỗi · JVM và GC · GC roots.

**Độ khó** — Junior → Middle → Senior

---

<a id="c03q1"></a>

### Q1. ArrayList và LinkedList

**Level** — Junior

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chi phí truy cập theo chỉ số với iterator tuần tự.

**Interviewer hỏi**

Chọn List nào cho màn hình đọc theo vị trí? Một bạn dùng get(i) để duyệt LinkedList và cho rằng danh sách liên kết lúc nào cũng chèn giữa nhanh hơn. Em đánh giá hai thao tác này thế nào?

**Expected Answer**

ArrayList truy cập theo chỉ số trực tiếp trên mảng. LinkedList phải đi qua các nút từ đầu hoặc cuối gần hơn. Tổng số bước có thể tăng theo bình phương số phần tử.

**Giải thích chi tiết**

Em sẽ dùng ArrayList khi đọc ngẫu nhiên và iterator khi cần duyệt tuần tự. Trong Collections Framework, List giữ thứ tự và cho phép trùng, Set áp dụng tiêu chí duy nhất, Queue mô tả cách lấy phần tử tiếp theo. Map lưu cặp khóa và giá trị, không kế thừa Collection. Với hàng đợi hai đầu thông thường, ArrayDeque cũng là lựa chọn đáng đo.

**Ví dụ thực hành**

```java
long sum(List<Integer> values) {
    long result = 0;
    for (int value : values) result += value;
    return result;
}
```

**Kiểm chứng** — Đo thời gian đọc hết ở hai cỡ dữ liệu với cùng nội dung sau khi JVM đã nóng.

**Key Points**

- Chi phí truy cập theo chỉ số
- Iterator tuần tự

**Common Mistakes**

- Chọn LinkedList vì chèn giữa luôn nhanh. Nối nút rẻ khi đã có iterator đúng chỗ, còn tìm vị trí vẫn mất thời gian.

**Góc nhìn khi triển khai** — Vòng for này dùng iterator, vì vậy không phải tìm lại nút thứ i từ đầu hoặc cuối LinkedList sau mỗi bước.

**Follow-up Trigger** — Khi ứng viên đã giải thích được iterator tuần tự, chuyển sang [Q2](#c03q2) để xét nguồn extends.

---

<a id="c03q2"></a>

### Q2. Generics

**Level** — Junior

**Liên kết với Q1** — Hàm duyệt sẽ dùng lại cho nhiều kiểu số và cần chép sang danh sách đích.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối nguồn extends với đích super.

**Interviewer hỏi**

Vì sao `List<Integer>` không gán được cho `List<Number>`? Giả sử nguồn có kiểu `List<? extends Number>`.

**Expected Answer**

Nếu phép gán được chấp nhận, bên nhận có quyền thêm Double vào danh sách vốn chỉ chứa Integer. Có thể đọc dưới dạng Number nhưng compiler không biết kiểu cụ thể để cho thêm một Integer.

**Giải thích chi tiết**

Em sẽ nhận nguồn bằng extends và đích bằng super T khi viết hàm copy phần tử kiểu T. Nguồn cung cấp T còn đích nhận T.

**Ví dụ thực hành**

```java
static <T> void copy(List<? extends T> src, List<? super T> dst) {
    for (T item : src) dst.add(item);
}

List<Number> dst = new ArrayList<>();
copy(List.of(1, 2), dst);
```

**Kiểm chứng** — Biên dịch ví dụ copy từ Integer sang Number và thử đảo chiều để thấy ràng buộc.

**Key Points**

- Nguồn extends
- Đích super

**Common Mistakes**

- Ép sang raw List. Việc mất kiểm tra kiểu có thể đẩy lỗi sang lúc đọc ở một nơi rất xa.

**Góc nhìn khi triển khai** — Đọc ngược từ dst ở bên trong hàm chỉ chắc chắn nhận được Object.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đích super, chuyển sang [Q3](#c03q3) để xét chữ ký sau erasure.

---

<a id="c03q3"></a>

### Q3. Type erasure

**Level** — Middle

**Liên kết với Q2** — Compiler kiểm tra kiểu khi sao chép nhưng dữ liệu giải mã đến lúc chạy mới rõ kiểu.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối chữ ký sau erasure với kiểm tra kiểu lúc chạy.

**Interviewer hỏi**

Vì sao không overload được hai hàm nhận `List<String>` và `List<Long>`? Em có thể dùng instanceof `List<String>` để phân biệt với `List<Long>` không? Nếu đoán kiểu bằng cách đọc phần tử đầu tiên thì sao?

**Expected Answer**

Sau khi xóa kiểu, cả hai tham số đều có chữ ký dạng List nên JVM không phân biệt được hai hàm này. Compiler không cho phép vì đối tượng list thường không mang đủ thông tin kiểu phần tử lúc chạy.

**Giải thích chi tiết**

Em sẽ tách tên hai thao tác và truyền thông tin kiểu cho lớp giải mã dữ liệu. read(List.of("A", 2), String.class) sẽ báo ClassCastException tại phần tử 2.

**Ví dụ thực hành**

```java
static <T> List<T> read(List<?> input, Class<T> type) {
    return input.stream().map(type::cast).toList();
}
```

**Kiểm chứng** — Thử đầu vào rỗng và danh sách có phần tử cuối sai kiểu để kiểm tra báo lỗi.

**Key Points**

- Chữ ký sau erasure
- Kiểm tra kiểu lúc chạy

**Common Mistakes**

- Suy kiểu từ phần tử đầu tiên. Danh sách có thể rỗng hoặc chứa dữ liệu không đồng nhất từ nguồn ngoài.

**Góc nhìn khi triển khai** — `Class<T>` ở đây chỉ đủ cho kiểu đơn, chưa mô tả được `List<String>` lồng nhau.

**Follow-up Trigger** — Khi ứng viên đã giải thích được kiểm tra kiểu lúc chạy, chuyển sang [Q4](#c03q4) để xét functional interface.

---

<a id="c03q4"></a>

### Q4. Lambda

**Level** — Middle

**Liên kết với Q3** — Sau khi xác nhận kiểu, bộ lọc cần giữ ngưỡng ổn định suốt lần chạy.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối functional interface với biến effectively final.

**Interviewer hỏi**

Điều gì khiến một interface dùng được với lambda? Giả sử lambda đọc biến cục bộ limit rồi bên ngoài gán lại limit.

**Expected Answer**

Functional interface có một phương thức trừu tượng theo quy tắc của Java. Phương thức default có thân nên không thêm nghĩa vụ triển khai. Compiler báo lỗi vì biến được bắt phải final hoặc effectively final.

**Giải thích chi tiết**

Em sẽ chụp ngưỡng vào biến riêng và dùng filter với Predicate rồi count. Nếu limit là 5 thì count bằng 2.

**Ví dụ thực hành**

```java
int threshold = limit;
Predicate<Integer> allowed = n -> n >= threshold;
long count = Stream.of(2, 5, 8).filter(allowed).count();
```

**Kiểm chứng** — Thử dữ liệu dưới, bằng và trên ngưỡng với cả stream tuần tự và song song.

**Key Points**

- Functional interface
- Biến effectively final

**Common Mistakes**

- Dùng mảng một phần tử để sửa biến qua lambda song song. Tham chiếu ổn định nhưng cập nhật nội dung mảng vẫn có thể tranh chấp.

**Góc nhìn khi triển khai** — Đổi limit sau khi tạo lambda không tác động lên threshold.

**Follow-up Trigger** — Khi ứng viên đã giải thích được biến effectively final, chuyển sang [Q5](#c03q5) để xét pipeline lười.

---

<a id="c03q5"></a>

### Q5. Stream API

**Level** — Middle

**Liên kết với Q4** — Predicate lọc được từng dòng, nhưng mỗi đơn còn chứa nhiều dòng con.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối pipeline lười với độ phẳng của kết quả.

**Interviewer hỏi**

Stream khác Collection ở cách giữ và xử lý dữ liệu nào? Mỗi đơn có một danh sách sản phẩm. map và flatMap cho kết quả khác nhau thế nào? Sau collect, có dùng lại stream để đếm được không?

**Expected Answer**

Collection chứa phần tử còn Stream mô tả chuỗi xử lý thường chỉ chạy khi có thao tác kết thúc. Kết quả là danh sách các danh sách, mỗi đơn đóng góp một nhóm.

**Giải thích chi tiết**

Em sẽ dùng flatMap để nối các stream sản phẩm thành một luồng rồi lưu kết quả nếu cần dùng nhiều lần. Với các nhóm [A, B], [] và [C], kết quả là [A, B, C]. Stream có từ Java 8. Phép map giữ một kết quả cho mỗi đầu vào, flatMap nối các stream con và có thể trả từ không tới nhiều phần tử. Ví dụ dùng Stream.toList từ Java 16.

**Ví dụ thực hành**

```java
List<String> items = orders.stream()
    .flatMap(order -> order.items().stream())
    .toList();
```

**Kiểm chứng** — Đưa vào ba đơn chứa hai, không và một sản phẩm rồi kiểm tra ba phần tử phẳng.

**Key Points**

- Pipeline lười
- Độ phẳng của kết quả

**Common Mistakes**

- Dùng lại stream đã collect để đếm sản phẩm. Stream đã tiêu thụ không hỗ trợ chạy lại.

**Góc nhìn khi triển khai** — Đơn rỗng đóng góp đúng 0 phần tử.

**Follow-up Trigger** — Khi ứng viên đã giải thích được độ phẳng của kết quả, chuyển sang [Q6](#c03q6) để xét vắng kết quả.

---

<a id="c03q6"></a>

### Q6. Optional

**Level** — Middle

**Liên kết với Q5** — Có thể không còn phần tử sau khi lọc nên cần quyết định khi nào tạo giá trị thay thế.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối vắng kết quả với đánh giá đối số dự phòng.

**Interviewer hỏi**

Khi nào nên trả Optional từ repository? Giả sử gọi orElse(createUser()) khi đã tìm thấy người dùng.

**Expected Answer**

Optional diễn đạt trường hợp tìm hợp lệ nhưng không có kết quả, buộc bên gọi cân nhắc nhánh thiếu dữ liệu. Java vẫn tính đối số nên createUser có thể chạy thừa.

**Giải thích chi tiết**

Em sẽ dùng orElseGet cho phương án dự phòng tốn công hoặc orElseThrow khi bắt buộc phải có. Lambda chỉ chạy khi Optional rỗng.

**Ví dụ thực hành**

```java
User user = findByEmail(email).orElseGet(() -> createUser(email));
```

**Kiểm chứng** — Đếm số lần gọi hàm dự phòng khi dữ liệu có mặt và khi vắng mặt.

**Key Points**

- Vắng kết quả
- Đánh giá đối số dự phòng

**Common Mistakes**

- Gọi get trực tiếp cho gọn. Khi rỗng sẽ có NoSuchElementException thiếu ngữ cảnh nghiệp vụ.

**Góc nhìn khi triển khai** — Hai request vẫn có thể đồng thời không tìm thấy email nên cần ràng buộc duy nhất nếu email là khóa nghiệp vụ.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đánh giá đối số dự phòng, chuyển sang [Q7](#c03q7) để xét phạm vi bộ đệm.

---

<a id="c03q7"></a>

### Q7. Ghép chuỗi

**Level** — Middle

**Liên kết với Q6** — Đã lấy được giá trị cho từng dòng, bước tiếp theo là ghép CSV song song.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối phạm vi bộ đệm với chi phí sao chép chuỗi.

**Interviewer hỏi**

Khi nào StringBuilder có lợi hơn phép cộng chuỗi? Giả sử dùng chung một builder cho hai yêu cầu xuất CSV.

**Expected Answer**

Trong vòng lặp dài, nối dần vào vùng đệm có thể tránh sao chép lại toàn bộ phần đã ghép ở từng bước. Các dòng có thể xen lẫn hoặc vùng đệm bị cập nhật sai.

**Giải thích chi tiết**

Em sẽ tạo builder riêng cho mỗi lần xuất, hoặc ghi từng dòng vào Writer khi tệp lớn. Mỗi lần gọi có vùng đệm riêng kể cả khi render nằm trên singleton.

**Ví dụ thực hành**

```java
String render(List<Long> ids) {
    var out = new StringBuilder();
    for (long id : ids) out.append(id).append(',');
    return out.toString();
}
```

**Kiểm chứng** — Xuất song song hai tập có dấu nhận biết riêng và đo bộ nhớ theo kích thước tệp.

**Key Points**

- Phạm vi bộ đệm
- Chi phí sao chép chuỗi

**Common Mistakes**

- Đổi sang StringBuffer rồi dùng chung. Đồng bộ từng lần append vẫn cho phép yêu cầu khác chen giữa hai lần gọi.

**Góc nhìn khi triển khai** — Ví dụ cố ý giữ dấu phẩy cuối để tập trung vào phạm vi của builder.

**Follow-up Trigger** — Khi ứng viên đã giải thích được chi phí sao chép chuỗi, chuyển sang [Q8](#c03q8) để xét stack theo luồng.

---

<a id="c03q8"></a>

### Q8. JVM và GC

**Level** — Middle

**Liên kết với Q7** — Tăng kích thước tệp làm lộ lỗi bộ nhớ, cần nhận diện đúng vùng gặp lỗi.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối stack theo luồng với heap và vai trò JVM.

**Interviewer hỏi**

JDK, JRE và JVM đảm nhiệm phần nào khi chạy Java? Máy chạy ứng dụng Java báo StackOverflowError dù biểu đồ heap còn nhiều chỗ. Em có tăng heap không?

**Expected Answer**

JDK cung cấp công cụ như javac. JRE là môi trường chạy gồm thư viện và JVM, còn JVM thực thi bytecode và quản lý bộ nhớ. Các frame lời gọi làm cạn stack của luồng và có thể gây StackOverflowError.

**Giải thích chi tiết**

Em sẽ sửa điều kiện dừng hoặc thay đệ quy sâu bằng vòng lặp. Bản lặp giữ số frame ổn định.

**Ví dụ thực hành**

```java
static long sum(int n) {
    if (n < 0) throw new IllegalArgumentException();
    long total = 0;
    while (n > 0) total += n--;
    return total;
}
```

**Kiểm chứng** — Xem chuỗi frame lặp trong stack trace rồi chạy lại với đầu vào sâu nhất dự kiến.

**Key Points**

- Stack theo luồng
- Heap và vai trò JVM

**Common Mistakes**

- Tăng heap để chữa lỗi đệ quy. GC chỉ có thể thu hồi vùng nhớ của đối tượng không còn được giữ sống. Các frame đang chạy vẫn chiếm stack của luồng.

**Góc nhìn khi triển khai** — Với hàm đệ quy sum(n - 1) không có điểm dừng, tăng heap không giải quyết được chuỗi lời gọi vô hạn.

**Follow-up Trigger** — Khi ứng viên đã giải thích được heap và vai trò JVM, chuyển sang [Q9](#c03q9) để xét GC roots.

---

<a id="c03q9"></a>

### Q9. GC roots

**Level** — Senior

**Liên kết với Q8** — Sau khi loại trừ tràn stack, heap vẫn tăng qua nhiều lần xuất.

**Interviewer Intent** — Đánh giá cách ứng viên kết nối GC roots với đường giữ đối tượng.

**Interviewer hỏi**

Heap đầy dù đã xử lý xong từng lô, GC có bỏ quên chúng không?

**Expected Answer**

Em xem các đối tượng còn đường tham chiếu mạnh từ GC roots như stack luồng sống hay trường static của lớp đang được giữ hay không. Nếu còn, biến cục bộ ra khỏi phạm vi cũng chưa đủ để giải phóng lô.

**Giải thích chi tiết**

Việc đánh dấu, di chuyển, chia thế hệ và thời gian dừng tùy bộ thu gom. Mỗi phần tử ở đây giữ nguyên mảng. Xóa tham chiếu khi hết nhu cầu mới cho phép thu hồi, còn lúc nào thu hồi do JVM quyết định.

**Ví dụ thực hành**

```java
static final List<byte[]> history = new ArrayList<>();
void process(byte[] batch) { history.add(batch); }
```

**Kiểm chứng** — So retained size của history và đường tới GC roots trước và sau khi giới hạn số lô lưu lại.

**Key Points**

- GC roots
- Đường giữ đối tượng

**Common Mistakes**

- Ép GC trong khi danh sách static vẫn giữ từng mảng.

**Góc nhìn khi triển khai** — Gọi System.gc() không bảo đảm chạy ngay hay thu được mảng còn sống.

**Follow-up Trigger** — Khi ứng viên đã giải thích được đường giữ đối tượng, đưa dữ kiện ở [Q10](#c03q10) và yêu cầu kiểm chứng giả thuyết trước khi chọn phương án.

---

<a id="c03q10"></a>

### Q10. Ca thực tế · Đường xuất báo cáo triệu dòng

**Level** — Senior

**Liên kết với Q9** — Đưa đường giữ đối tượng vào hệ thống có nhiều nguyên nhân khả dĩ.

**Interviewer Intent** — Xác định bằng chứng nào đủ để ra quyết định trong giới hạn đã cho.

**Bối cảnh** — Job CSV phải chạy với heap 512 MiB.

**Vấn đề và bằng chứng** — Tệp tăng từ 50 nghìn lên 2 triệu dòng, heap sau GC tăng từ 90 lên 440 MiB.

**Ràng buộc** — Không tăng RAM. Log cho thấy nhiều mảng byte và một danh sách kết quả lớn.

**Interviewer hỏi**

Em chọn streaming hay thay GC trước, và bằng chứng nào khiến em đổi ý?

**Expected Answer**

Em xem đường giữ mảng và mức heap sau khi kết thúc từng lô. Nếu danh sách kết quả giữ tất cả dòng thì đổi collector không làm chúng mất tham chiếu. Nếu nền ổn mà cấp phát cao, em đo chi phí ghép chuỗi trước.

**Giải thích chi tiết · Phương án và đánh đổi**

Đọc theo lô và ghi qua Writer giới hạn bộ nhớ nhưng lỗi giữa chừng để lại tệp dở. Em ghi tệp tạm rồi công bố sau khi xác nhận đủ dòng.

**Key Points**

- Đối chiếu tốc độ cấp phát với phần bộ nhớ còn sống.
- Chỉ công bố tệp đã ghi và kiểm tra đủ dữ liệu.

**Common Mistakes**

- Giả định sai — mọi đồ thị heap hình răng cưa đều là rò bộ nhớ.

**Follow-up Trigger** — Nếu ứng viên đã chọn giải pháp, hỏi “Em sẽ dựng phép thử nào để quyết định giữ hay bỏ thay đổi này?”

**Cách kiểm chứng mong đợi** — Chạy hai kích thước, so số dòng, checksum, đỉnh heap và nền sau GC.

## Conditional Follow-ups · C03

Đặt điểm rẽ tại [Q2](#c03q2). Chọn một nhánh theo câu trả lời. Các liên kết mở câu hỏi đầy đủ và đáp án của nhánh đó.

- **Trả lời sai** — “Nếu `List<Integer>` là `List<Number>`, chuyện gì ngăn caller thêm 1.5 vào danh sách số nguyên?”

  **Đáp án phản biện** — Một Double hợp lệ với Number nhưng phá hợp đồng đọc Integer. Tính bất biến của tham số kiểu chặn phép gán ngay lúc biên dịch. Sau đó quay lại [Q2](#c03q2).

- **Trả lời thiếu** — “Tại sao `List<? super Integer>` nhận được 2 nhưng đọc lại chỉ chắc chắn là Object?”

  **Ý cần bổ sung** — Đích có thể là `List<Object>` chứa cả chuỗi. Compiler chỉ bảo đảm có thể ghi Integer và đọc bằng kiểu chung an toàn.

- **Trả lời đúng** — “Vì sao không overload được hai hàm nhận `List<String>` và `List<Long>`?” Đối chiếu lời giải và ví dụ tại [Q3](#c03q3).

- **Trả lời rất tốt** — Cung cấp trước bối cảnh, ràng buộc và số liệu tại [Q10](#c03q10). Hỏi “Em chọn streaming hay thay GC trước, và bằng chứng nào khiến em đổi ý?” Dùng lập luận trong ca này để chấm, rồi quay lại những lượt chưa kiểm tra.

## Interviewer Evaluation · C03

### Junior

- Giải thích được chi phí truy cập theo chỉ số và iterator tuần tự.
- Dự đoán hành vi của ví dụ tại [Q2](#c03q2) theo nguồn extends.

### Middle

- Lập luận được về chữ ký sau erasure và biến effectively final khi thay đổi điều kiện.
- Đề xuất phép thử cụ thể. Thử dữ liệu dưới, bằng và trên ngưỡng với cả stream tuần tự và song song.

### Senior

- Từ kiểu dữ liệu đầu vào tới chi phí cấp phát và vòng đời bộ nhớ.
- Chỉ ra giả định có thể sai và chọn cách xác nhận. Chạy hai kích thước, so số dòng, checksum, đỉnh heap và nền sau GC.

### Red Flags

- Suy kiểu từ phần tử đầu tiên. Danh sách có thể rỗng hoặc chứa dữ liệu không đồng nhất từ nguồn ngoài.
- Vẫn cho rằng mọi đồ thị heap hình răng cưa đều là rò bộ nhớ sau khi xem dữ kiện trái chiều.

[Mục lục](../README.md) · [Bản đồ](../knowledge-map.md) · [Đối chiếu nguồn](../coverage-matrix.md)
