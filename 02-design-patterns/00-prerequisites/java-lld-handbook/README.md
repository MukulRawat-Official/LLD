# 00 — Java & Machine Coding Handbook (Living Reference)

One shared place for all reusable Java rules, syntax traps, and Machine Coding interview habits — so individual pattern sheets stay crisp and pattern-focused.

---

## 1. Access Modifiers & Default Scopes

| Modifier | Same Class | Same Package | Subclass (Other Package) | World (Anywhere) | Typical LLD Use |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `private` | ✅ | ❌ | ❌ | ❌ | Fields (`private final`) & internal helpers |
| *(default / none)* | ✅ | ✅ | ❌ | ❌ | Package-internal helpers |
| `protected` | ✅ | ✅ | ✅ | ❌ | Template Method hooks in `abstract` classes |
| `public` | ✅ | ✅ | ✅ | ✅ | Interface contracts, constructors, public APIs |

> **C++ → Java Gotcha:** Java's `protected` is accessible to **subclasses AND every class in the same package** (folder). Top-level classes can only be `public` or package-private — never `private` or `protected`.

### Default Access Scope (When You Omit the Modifier)

| Construct | Default Scope | Habit to Follow |
| :--- | :--- | :--- |
| Top-level `class` / `interface` / `enum` | **package-private** | Write `public` so other packages can import it |
| Fields & methods inside a `class` | **package-private** | Write `private` on fields, `public` on API / `@Override` methods |
| Constructor of a `class` | **package-private** | Write `public` so other packages can call `new` |
| Methods inside an `interface` | **`public abstract`** | `public` is automatic — optional to write |
| Fields inside an `interface` | **`public static final`** | Constants only |
| Constructor of an `enum` | **`private`** | Automatic — cannot call `new` from outside |

---

## 2. Overriding, Interfaces & Type Safety

**Visibility Ladder (Strictest → Widest):** `private` → *(package-private)* → `protected` → `public`

- **Same or Wider Only (Liskov Substitution):** Overriding methods can keep visibility the same or widen it (`protected` → `public` ✅), **never narrow it** (`public` → `protected` ❌ won't compile).
- **`interface` Methods Are Implicitly `public`:** Implementing classes **must** mark overridden interface methods `public`.
- **`private` Is Never Inherited or Overridden:** A subclass cannot see or override `Parent`'s `private` method; defining the same name in a child creates a brand-new method.
- **`protected final` Locks Overriding:** Blocks subclasses from overriding (and widening) a `protected` method.
- **`default` vs `static` Interface Helpers (DRY):**
  - `default void validateAmount(...)` → inherited instance method; subclasses can call directly or override.
  - `static void requireNonBlank(...)` → interface utility (not inherited, cannot override); call via `InterfaceName.method(...)` — ideal for repeated constructor validation.
- **Compile-Time Type Safety vs `null`:** If a method accepts `PaymentStrategy`, `javac` blocks passing any unrelated class at compile time. `strategy == null` is the **only** runtime check needed (never use `instanceof` to branch on concrete types!).

---

## 3. Java Exceptions for LLD

Writing `new IllegalArgumentException("...")` only allocates an object — you **must** write **`throw new ...`** to raise it.

| Type | Kind | When to Use | Requires `throws`? |
| :--- | :--- | :--- | :---: |
| **`IllegalArgumentException`** | Unchecked | Bad caller input (`amount <= 0`, `null`, blank ID) | No ✅ |
| **`IllegalStateException`** | Unchecked | Invalid object state / business rule (`balance < amount`) | No ✅ |
| **`UnsupportedOperationException`** | Unchecked | Operation not allowed (`add()` on leaf, mutating immutable list) | No ✅ |
| **Custom `extends RuntimeException`** | Unchecked | Domain-specific failure (`InsufficientBalanceException`) | No ✅ |
| `Exception` (Checked) | Checked | External file/network I/O — **avoid in LLD interfaces** | Yes ❌ |

---

## 4. Formatting, Validation & Runtime Traps

### `printf` / `.formatted(...)` Specifiers
`System.out.println(...)` takes only **1** argument. Use `System.out.printf("...", args)` or `"...".formatted(args)`:

| Specifier | Type | Example |
| :--- | :--- | :--- |
| `%s` | `String` or any object (`.toString()`) | `"User: %s"` |
| `%d` | Integer (`int`, `long`) — **no `%i` in Java** | `"Count: %d"` |
| `%f` / `%.2f` | Decimal (`double`, `float`) — `.2` = 2 decimals | `"Paid: %.2f"` |
| `%b` / `%c` | `boolean` / `char` | `"Active: %b"` |
| `%n` / `%%` | Platform newline / literal `%` sign | `"Tax: 18%%%n"` |

- **Runtime Trap (`%d` on `double`):** Passing a `double` to `%d` compiles but crashes at runtime with `IllegalFormatConversionException` — always use `%.2f` for money/decimals.
- **Short-Circuit String Check (`||` stops at first `true`):** Check `s == null || s.isBlank()` first so subsequent `.contains(...)` or `.length()` calls never throw `NullPointerException`.
- **Guard `.substring()` Slices:** Mention heavy regex/Luhn checks verbally in interviews, **but** guard `cardNumber.length() < 4` whenever code calls `.substring(length() - 4)` to prevent `StringIndexOutOfBoundsException`.
- **`enum` in `switch` + `null` Guard:** Inside `switch (type)`, write `case EMAIL -> ...` (unqualified — `case MessageType.EMAIL` is a compile error); outside `switch`, always qualify (`MessageType.EMAIL`). Always guard `if (type == null)` before `switch` to avoid a raw `NullPointerException`.
- **`static` Helpers Called From `main()`:** The JVM invokes `ClassName.main(args)` directly on the class without creating `new ClassName()`, so any helper called directly from `main()` must be `static` (like a standalone C++ function).
- **`BigDecimal` for Exact Money:** `import java.math.BigDecimal;` — construct via `new BigDecimal("120.50")` or `BigDecimal.valueOf(120.50)` (never `new BigDecimal(0.1)`), arithmetic is immutable (`.add(...)`, `.subtract(...)`, `.multiply(...)`), and compare numeric values with `a.compareTo(b) == 0` (not `equals()`, which checks scale like `10.0` vs `10.00`).
- **`private static final` for Immutable Constants:** Hoist fixed immutable values (`BigDecimal`, `String`) to `private static final` class constants (like C++ `static const`) so 1 shared instance is allocated once at class load instead of per method call/instance.

---

## 5. Files & Compilation (`javac -d runs` / `java -cp runs`)

- **Same Folder = Zero `import`s:** Classes in the same folder/package see each other automatically; only import from other packages (`import java.util.Objects;`). `java.lang` (`String`, `System`, `RuntimeException`) is auto-imported.
- **Single-File vs Multi-File:** At most **one** top-level class/interface per file can be `public`, and its name **must** match the filename (`Strategy.java` → `public class Strategy` with `main()`). Other classes in that file omit `public`.
- **`-d runs` & `-cp runs`:** `javac -d runs File.java` compiles `.class` bytecode cleanly into `runs/` (out of your source tree), and `java -cp runs ClassName` executes its `main()`.

---

## 6. Machine Coding Interview Habits

| Element | Convention | Good Example | Avoid |
| :--- | :--- | :--- | :--- |
| Class / Interface / Enum | `PascalCase` | `PaymentStrategy`, `WalletPayment` | `walletPayment` |
| Method / Field / Param | `camelCase` | `cardNumber`, `checkoutService` | `CardNumber`, `Name` |
| Constant (`static final`) | `UPPER_SNAKE_CASE` | `MAX_RETRIES` | `maxRetries` |

- **3-Rule LLD Naming Formula (for Interviews):**
  1. **Interfaces & Pattern Roles = `<Domain><Role>`** (`StockSubject`, `StockObserver`, `RestockEvent`, `PaymentStrategy`, `NotificationFactory`, `CoffeeDecorator`) — tells the interviewer both the domain and the pattern in 2 words.
     - *Exception — Core Objects Being Created or Wrapped:* Use the **plain domain noun** (`Notification`, `Coffee` / `Beverage`, `DataSource`, `FileSystemNode`) — never `Interface`/`I` prefixes or GoF `Product`/`Component` suffixes (`CoffeeInterface`, `ICoffee`, `NotificationProduct`).
  2. **Concrete Classes = `<Specific><Noun>`** (`ProductStock`, `EmailAlert`, `SmsAlert`, `PushAlert`, `Espresso`) — never generic placeholders like `ChannelA` or `Impl1`.
  3. **Methods = Action Verbs, Fields = Specific Nouns** (`subscribe`, `addStock`, `reduceStock`, `update`; `productName`, `stockCount`, `email`, `phoneNumber` — avoid vague names like `toUser`, `data`, or `flag`).

### Standard `<Role>` Suffixes for LLD Interviews

| `<Role>` Suffix | Meaning / Responsibility | Interview Examples |
| :--- | :--- | :--- |
| **`Strategy` / `Policy`** | Swappable algorithm or business rule | `PaymentStrategy`, `PricingPolicy`, `EvictionPolicy` |
| **`Factory`** | Creates concrete objects cleanly | `NotificationFactory`, `ParkingSpotFactory` |
| **`Builder`** | Step-by-step construction + validation | `HttpRequest.Builder`, `QueryBuilder` |
| **`Subject` / `Publisher`** | Owns state & broadcasts changes (Observer) | `StockSubject`, `OrderEventPublisher` |
| **`Observer` / `Listener`** | Reacts to broadcasted events (Observer) | `StockObserver`, `RestockListener` |
| **`Event` / `Request` / `Config`** | Immutable data payload (often a `record`) | `RestockEvent`, `BookingRequest`, `AppConfig` |
| **`Decorator`** | Wraps an object to stack extra behavior | `BeverageDecorator`, `LoggingDecorator` |
| **`Adapter`** | Translates an incompatible 3rd-party API | `StripePaymentAdapter`, `LegacyLoggerAdapter` |
| **`Facade`** | 1-click orchestrator over multiple subsystems | `OrderCheckoutFacade`, `BookingFacade` |
| **`Command`** | Encapsulates an action (often with `undo()`) | `PlaceOrderCommand`, `LightOnCommand` |
| **`State`** | Encapsulates mode/lifecycle-specific behavior | `VendingMachineState`, `OrderState` |
| **`Handler` / `Filter`** | One step in a Chain of Responsibility | `AuthFilter`, `RateLimitHandler` |
| **`Proxy`** | Controls access, caching, or lazy loading | `CachedServiceProxy`, `AuthServiceProxy` |
| **`Service` / `Manager`** | Core business logic & workflow coordinator | `BookingService`, `InventoryManager` |
| **`Repository` / `Store`** | In-memory or DB CRUD lookup layer | `UserRepository`, `TicketStore` |
| **`Validator`** | Isolated input or business-rule checker | `PaymentValidator`, `BookingValidator` |

```mermaid
classDiagram
    class Client
    class Builder
    class EventRequest["Event / Request / Config"] { <<immutable>> }
    class ServiceFacade["Service / Manager / Facade"]
    class Validator["Validator / Filter / Handler"]
    class Strategy["Strategy / Policy / State"] { <<interface>> }
    class Factory
    class Subject["Subject / Publisher"] { <<interface>> }
    class Repository["Repository / Store"]
    class DecoratorProxy["Decorator / Proxy"]
    class Adapter
    class Observer["Observer / Listener"] { <<interface>> }

    Client ..> ServiceFacade : calls (Dependency / USES-A)
    Builder ..> EventRequest : creates (Dependency / USES-A)
    ServiceFacade ..> EventRequest : uses (Dependency / USES-A)
    ServiceFacade ..> Validator : validates via (Dependency / USES-A)
    ServiceFacade --> Strategy : delegates (Association / HAS-A)
    ServiceFacade ..> Factory : creates via (Dependency / USES-A)
    ServiceFacade --> Subject : updates (Association / HAS-A)
    ServiceFacade --> Repository : persists via (Association / HAS-A)
    DecoratorProxy ..> Strategy : wraps (Dependency / USES-A)
    Factory ..> Adapter : creates (Dependency / USES-A)
    Subject o-- Observer : notifies (Aggregation / Weak HAS-A)
```

- **Fail-Fast `void` Setters:** Setters return **`void`**, not `boolean` — reject `null` or invalid input immediately with `IllegalArgumentException` (or `Objects.requireNonNull(...)`) so callers cannot silently ignore failures.
- **Constructor Injection vs `null` Default:** Pass required dependencies in the constructor so objects start valid at birth, and add a setter only when runtime swapping is required.
- **Stub External Gateways vs. Owned State:** Never hardcode fake balances for external systems. Say out loud: *"UPI/Card hit external bank gateways, so I'm logging a receipt here and would inject a gateway client in prod; our app owns `WalletPayment` balance, so I track and deduct it in memory."*
- **Catch Specific Exceptions in Fallbacks:** Catch `IllegalStateException` (business failure → switch payment method), not broad `Exception`.
- **`interface` vs. `abstract class`:** Use `interface` for a pure contract (`Notification`, `PaymentStrategy`); use `abstract class` when subclasses share workflow, `protected` hooks (`protected abstract createNotification()`), or instance fields (`NotificationFactory`).
- **Constructor Config vs. Method Params (ISP):** Keep fixed per-instance config (`fromEmail`, API key) in the constructor of *only* the classes that need it; keep per-call data (`toUser`, `message`) in the interface method so channels like Push aren't forced to accept unused parameters.
- **45-Min Interview Time-Saving Rule (Skip Boilerplate, Keep Invariants):** You can skip repetitive `null`/blank DTO checks verbally (*"Assuming validated input; I'd add `Objects.requireNonNull` in prod"*), **but always keep** domain/state invariants (`IllegalStateException`), encapsulation (package-private `setState`, `private` fields), and per-entity concurrency locks.

---

## 7. C++ → Java LLD Syntax, Collections & Concurrency Cheat Sheet

### 7.1 C++ STL → Java Collections (With Everyday Methods)

| C++ STL | Java Equivalent | Import | Key Methods to Remember |
| :--- | :--- | :--- | :--- |
| `std::vector<T>` | `List<T> list = new ArrayList<>();` | `java.util.*` | `add(x)`, `get(i)`, `set(i, x)`, `remove(i)`, `size()`, `isEmpty()`, `List.copyOf(list)` |
| `std::unordered_map<K,V>` | `Map<K,V> m = new HashMap<>();` | `java.util.*` | `put(k,v)`, `get(k)`, `getOrDefault(k, def)`, `containsKey(k)`, `remove(k)`, `entrySet()`, `Map.copyOf(m)` |
| `std::map<K,V>` (sorted) | `NavigableMap<K,V> m = new TreeMap<>();` | `java.util.*` | Same + `firstKey()`, `lastKey()`, `floorKey(k)`, `ceilingKey(k)` |
| Ordered map / LRU | `Map<K,V> m = new LinkedHashMap<>(16, 0.75f, true);` | `java.util.*` | Preserves insertion order (`false`) or access order (`true`); `entrySet().iterator().next()` = oldest |
| Thread-safe map | `Map<K,V> m = new ConcurrentHashMap<>();` | `java.util.concurrent.*` | `putIfAbsent(k,v)`, `computeIfAbsent(k, x -> new ...)` (no `null` keys/values!) |
| `std::unordered_set<T>` | `Set<T> s = new HashSet<>();` | `java.util.*` | `add(x)`, `contains(x)`, `remove(x)`, `Set.copyOf(s)` |
| `std::queue` / `std::stack` | `Deque<T> q = new ArrayDeque<>();` | `java.util.*` | Queue: `offer(x)` / `poll()` / `peek()`; Stack: `push(x)` / `pop()` / `peek()` |
| `std::priority_queue<T>` | `PriorityQueue<T> pq = new PriorityQueue<>(cmp);` | `java.util.*` | Min-heap by default! Max-heap: `new PriorityQueue<>(Comparator.reverseOrder())`; `offer()`, `poll()`, `peek()` |

> **Java Generics Rule:** Collections only hold **objects**, never primitives — use wrapper types: `Integer`, `Long`, `Double`, `Boolean` (not `int`, `double`).

### 7.2 Everyday C++ → Java Idioms

| Concept | C++ | Java LLD Idiom |
| :--- | :--- | :--- |
| String / Object equality | `a == b` | **`a.equals(b)`** (`==` checks memory reference / same pointer!) |
| Null + blank check | `s.empty()` | `if (s == null \|\| s.isBlank()) throw new IllegalArgumentException("...");` |
| Non-null guard | `assert(ptr != nullptr)` | `Objects.requireNonNull(obj, "cannot be null");` |
| Immutable value struct | `struct Point { const int x, y; };` | **`record Point(int x, int y) {}`** (auto `equals`, `hashCode`, `toString`, getters `p.x()`) |
| `std::optional<T>` | `std::optional<string>` | `Optional<String>` (`Optional.of(v)`, `Optional.empty()`, `opt.orElse("def")`, `opt.orElseThrow()`) |
| Read-only snapshot | `const map&` | **`Map.copyOf(map)`** / **`List.copyOf(list)`** (returns unmodifiable copy) |
| Custom sort / comparator | `[](auto& a, auto& b){ return a.age < b.age; }` | `list.sort(Comparator.comparingInt(User::getAge))` or `(a, b) -> Integer.compare(a.age, b.age)` |
| Map iteration | `for (auto& [k, v] : mp)` | `for (Map.Entry<K, V> e : mp.entrySet()) { e.getKey(); e.getValue(); }` or `mp.forEach((k, v) -> ...)` |
| Method reference (deferred call) | `[&]{ obj.fn(); }` | **`obj::method`** (shorthand for `() -> obj.method()`; passes a reference without invoking it yet — e.g. `assertThrows(o1::ship)` via `Runnable`) |

### 7.3 Concurrency Quick Map (C++ → Java)

| C++ | Java | LLD Use Case |
| :--- | :--- | :--- |
| `std::atomic<T*>` (acquire/release) | **`volatile`** | Visibility + stops instruction reordering (**DCL Singleton**, simple stop flag `volatile boolean running`). *Warning: C++ `volatile` ≠ Java `volatile`!* |
| `std::atomic<int>` (`++`) | **`AtomicInteger` / `AtomicLong`** | Lock-free counters (`incrementAndGet()`, `compareAndSet(exp, upd)`) |
| `std::mutex` + `std::lock_guard` | **`synchronized (lockObj) { ... }`** | Simple mutual exclusion (auto-releases lock even on exception) |
| `std::unique_lock` / `try_lock` | **`ReentrantLock`** (`lock()` + `try { ... } finally { unlock(); }`) | Per-seat / per-user fine-grained locking, `tryLock(timeout)` |
| `std::shared_mutex` | **`ReentrantReadWriteLock`** | Concurrent reads, exclusive writes (e.g., `LRU Cache`) |
| `std::thread` + `join()` | `Thread t = new Thread(() -> ...); t.start(); t.join();` | Spawning threads in tests / `ExecutorService` thread pools in systems |
