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

- **Fail-Fast `void` Setters:** Setters return **`void`**, not `boolean` — reject `null` or invalid input immediately with `IllegalArgumentException` (or `Objects.requireNonNull(...)`) so callers cannot silently ignore failures.
- **Constructor Injection vs `null` Default:** Pass required dependencies in the constructor so objects start valid at birth, and add a setter only when runtime swapping is required.
- **Stub External Gateways vs. Owned State:** Never hardcode fake balances for external systems. Say out loud: *"UPI/Card hit external bank gateways, so I'm logging a receipt here and would inject a gateway client in prod; our app owns `WalletPayment` balance, so I track and deduct it in memory."*
- **Catch Specific Exceptions in Fallbacks:** Catch `IllegalStateException` (business failure → switch payment method), not broad `Exception`.
- **`interface` vs. `abstract class`:** Use `interface` for a pure contract (`Notification`, `PaymentStrategy`); use `abstract class` when subclasses share workflow, `protected` hooks (`protected abstract createNotification()`), or instance fields (`NotificationFactory`).
- **Constructor Config vs. Method Params (ISP):** Keep fixed per-instance config (`fromEmail`, API key) in the constructor of *only* the classes that need it; keep per-call data (`toUser`, `message`) in the interface method so channels like Push aren't forced to accept unused parameters.
