import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.*;

// Chạy bằng JDK 21. Mã C và Q trỏ tới các lượt hỏi trong Markdown.
public class PhongVanJava {
    static int verified;

    static void check(String id, boolean condition) {
        if (!condition) throw new AssertionError(id);
        System.out.println("OK " + id);
        verified++;
    }

    static String log(Object x) { return "Object"; }
    static String log(String x) { return "String"; }

    static void change(List<String> xs) {
        xs.add("A");
        xs = new ArrayList<>();
        xs.add("B");
    }

    record Cart(List<String> items) {
        Cart { items = List.copyOf(items); }
    }

    static <T> void copy(List<? extends T> src, List<? super T> dst) {
        for (T item : src) dst.add(item);
    }

    static <T> List<T> read(List<?> input, Class<T> type) {
        return input.stream().map(type::cast).toList();
    }

    sealed interface Result permits Paid, Pending {}
    record Paid(long id) implements Result {}
    record Pending() implements Result {}

    static String label(Result r) {
        return switch (r) {
            case Paid p -> "Đã trả " + p.id();
            case Pending p -> "Đang chờ";
        };
    }

    static void javaCore() {
        Object x = "hi";
        check("C01 Q3", log(x).equals("Object") && log((String) x).equals("String"));
        check("C01 Q4", label(new Paid(4)).endsWith("4") && label(new Pending()).equals("Đang chờ"));

        var original = new ArrayList<String>();
        change(original);
        check("C02 Q1", original.equals(List.of("A")));
        var cart = new Cart(original);
        original.clear();
        check("C02 Q2", cart.items().equals(List.of("A")));

        String raw = "  SKU-1  ";
        raw.trim();
        check("C02 Q3", !raw.equals("SKU-1") && raw.trim().equals("SKU-1"));

        record UserKey(long id) {}
        var users = new HashSet<UserKey>();
        users.add(new UserKey(42));
        check("C02 Q4", !users.add(new UserKey(42)) && users.size() == 1);
        var map = new HashMap<String, Integer>();
        map.put("FB", 1);
        map.put("Ea", 2);
        check("C02 Q5", "FB".hashCode() == "Ea".hashCode()
            && map.get("FB") == 1 && map.get("Ea") == 2 && map.size() == 2);

        // Riêng kết quả khi phá hợp đồng khóa là quan sát trên OpenJDK 21.
        var key = new ArrayList<>(List.of("A"));
        var broken = new HashMap<List<String>, Integer>();
        broken.put(key, 1);
        key.add("B");
        check("C02 Q6", broken.size() == 1 && broken.get(key) == null);
        record Employee(long id, int salary) {}
        var order = Comparator.comparingInt(Employee::salary)
                              .thenComparingLong(Employee::id);
        var staff = new TreeSet<>(order);
        staff.add(new Employee(1, 500));
        staff.add(new Employee(2, 500)); // true
        check("C02 Q7", staff.size() == 2 && staff.first().id() == 1);

        List<Number> dst = new ArrayList<>();
        copy(List.of(1, 2), dst);
        check("C03 Q2", dst.equals(List.of(1, 2)));
        try {
            read(List.of("A", 2), String.class);
            throw new AssertionError("C03 Q3");
        } catch (ClassCastException expected) {
            check("C03 Q3", true);
        }
        int limit = 5;
        int threshold = limit;
        Predicate<Integer> allowed = n -> n >= threshold;
        long count = Stream.of(2, 5, 8).filter(allowed).count();
        check("C03 Q4", count == 2);
        record Order(List<String> items) {}
        var orders = List.of(new Order(List.of("A", "B")), new Order(List.of()), new Order(List.of("C")));
        List<String> items = orders.stream()
            .flatMap(purchase -> purchase.items().stream())
            .toList();
        check("C03 Q5", items.equals(List.of("A", "B", "C")));
        var calls = new AtomicInteger();
        Optional.of(7).orElse(calls.incrementAndGet());
        Optional.of(7).orElseGet(calls::incrementAndGet);
        check("C03 Q6", calls.get() == 1);
    }

    static void concurrency() throws Exception {
        var count = new AtomicInteger();
        IntStream.range(0, 10_000).parallel()
            .forEach(i -> count.incrementAndGet());
        check("C04 Q1", count.get() == 10_000);
        Thread t = new Thread(() -> {});
        t.start();
        t.join();
        try {
            t.start();
            throw new AssertionError("C05 Q1");
        } catch (IllegalThreadStateException expected) {
            check("C05 Q1", t.getState() == Thread.State.TERMINATED);
        }

        var gate = new CountDownLatch(1);
        var pool = new ThreadPoolExecutor(2, 8, 30, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(20), new ThreadPoolExecutor.AbortPolicy());
        try (pool) {
            Runnable blocked = () -> {
                try { gate.await(); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            };
            try {
                for (int n = 0; n < 28; n++) pool.execute(blocked);
                pool.execute(blocked);
                throw new AssertionError("C05 Q3");
            } catch (RejectedExecutionException expected) {
                check("C05 Q3", pool.getPoolSize() == 8 && pool.getQueue().size() == 20);
            } finally { gate.countDown(); }
        }

        var source = new CompletableFuture<Integer>();
        var total = source.thenApply(n -> n * 2);
        boolean waiting = !total.isDone();
        source.complete(21);
        check("C24 Q6", waiting && total.get(1, TimeUnit.SECONDS) == 42);
    }

    public static void main(String[] args) throws Exception {
        javaCore();
        concurrency();
        System.out.println("Passed: " + verified);
    }
}
