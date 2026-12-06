# 00 — Java Access Modifiers, Overriding & LLD Naming Conventions

Quick reference for Java visibility rules, inheritance/interface constraints, and clean LLD API design.

---

## 1. Java Access Modifiers

| Modifier | Same Class | Same Package | Subclass (Other Package) | World (Anywhere) | Typical LLD Use |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `private` | ✅ | ❌ | ❌ | ❌ | Fields (`private final`) & internal helpers |
| *(default / none)* | ✅ | ✅ | ❌ | ❌ | Package-internal helpers |
| `protected` | ✅ | ✅ | ✅ | ❌ | Template Method hooks in `abstract` classes |
| `public` | ✅ | ✅ | ✅ | ✅ | Interface contracts, constructors, public APIs |

> **C++ → Java Gotcha:** Java's `protected` is accessible to **subclasses AND every class in the same package** (folder). Also, top-level classes can only be `public` or package-private — never `private` or `protected`.

---

## 2. Overriding & Interface Visibility Rules

**Visibility Ladder (Strictest → Widest):**
`private` → *(package-private)* → `protected` → `public`

1. **Same or Wider Only (Liskov Substitution):** When overriding a method, you can keep the same visibility or make it **wider** (`protected` → `public` ✅), **never stricter** (`public` → `protected` ❌ won't compile).
2. **`interface` Methods Are Always `public`:** Abstract methods in a Java `interface` are implicitly `public`. Every implementing class **must** override them as `public` (`+` in UML).
3. **`private` Is Never Inherited or Overridden:** A subclass cannot see or call `Parent`'s `private` method. Defining a `public` method with the same name in a child creates a brand-new method.
4. **`final` Locks Both Body & Visibility:** Marking a `protected final` method blocks subclasses from overriding (and widening) it. Java has no keyword to allow overriding while forbidding widening — another reason LLD favors **composition over inheritance**.

---

## 3. Java Naming & API Conventions for LLD

| Element | Convention | Good Example | Avoid |
| :--- | :--- | :--- | :--- |
| Class / Interface / Enum | `PascalCase` | `PaymentStrategy`, `UpiPayment` | `paymentStrategy`, `UPI_payment` |
| Method / Field / Param | `camelCase` | `cardNumber`, `checkoutService` | `CardNumber`, `Name` |
| Constant (`static final`) | `UPPER_SNAKE_CASE` | `MAX_RETRIES`, `DEFAULT_CURRENCY` | `maxRetries` |
| Constructor | Matches class, **no return type** | `+ UpiPayment(upiId: String)` | `+ UpiPayment(...): void` |
| Money / Amounts | `double` or `BigDecimal` | `double amount`, `double balance` | `int amount` (drops paise/cents) |

### Key LLD API Habits
- **Tell, Don't Ask (ISP):** Keep interfaces focused on the shared action (`pay(double amount)`). Do **not** put `getBalance()` on `PaymentStrategy` if UPI/Credit Card can't meaningfully expose a bank balance — let each strategy check funds internally inside `pay()`.
- **Fail-Fast `void` Setters:** In Java, setters like `setPaymentStrategy(PaymentStrategy s)` return **`void`** and throw `IllegalArgumentException` / `Objects.requireNonNull` immediately if given `null` — instead of returning a `boolean` that callers might silently ignore.
- **Constructor Injection vs `null` Default:** Accepting a required dependency in the constructor (`CheckoutService(PaymentStrategy s)`) prevents `NullPointerException` by making the object valid at birth, while a setter lets you swap it later.
