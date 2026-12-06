# ⚡ Java Prerequisites Cheat Sheet (C++ / Python → Java)

Read & run [`JavaBasics.java`](./JavaBasics.java) before starting `1-classes-and-encapsulation`.

---

## 1. Printing & String Formatting (No `f"..."` in Java)
- `System.out.println("Hello");` — prints with newline
- `System.out.print("No newline");` — prints without newline
- `System.out.printf("Paid Rs. %.2f by %s%n", 150.5, "UPI");`
- `"Ticket#%d [%s, paid=%b]".formatted(1, "KA-01", true)` — Java 15+ clean inline formatting
- **Specifiers:** `%s` (string/object), `%d` (integer), `%.2f` (decimal), `%b` (boolean), `%n` (newline)

## 2. Primitives vs Wrapper Classes
- Primitives (fast, non-null): `int`, `long`, `double`, `boolean`, `char`
- Wrappers (required inside `List<>`, `Map<>`, `Set<>`, `Optional<>`): `Integer`, `Long`, `Double`, `Boolean`
- Java auto-converts between them (*autoboxing*), e.g., `List<Integer> nums = new ArrayList<>(); nums.add(42);`

## 3. Critical String Methods & Rules
- **NEVER compare strings with `==`!** Always use `a.equals(b)` (or `Objects.equals(a, b)` for null safety).
- Useful checks: `s.isBlank()` (empty or spaces), `s.length()`, `s.contains("abc")`, `s.split(",")`, `s.trim()`.
- Building strings in a loop: use `StringBuilder sb = new StringBuilder(); sb.append(...); sb.toString();`.

## 4. Loops, `var`, & Modern `switch`
- Classic loop: `for (int i = 0; i < 5; i++) { ... }`
- Enhanced for-each (like Python `for x in items`): `for (String item : items) { ... }`
- Local type inference: `var map = new HashMap<String, Integer>();` (valid inside methods)
- Modern `switch` expression (no `break` needed!):
  ```java
  int fee = switch (type) {
      case "BIKE" -> 10;
      case "CAR"  -> 25;
      default     -> 50;
  };
  ```

## 5. Essential Built-In Helpers Used in LLD
- `Math.max(a, b)`, `Math.min(a, b)`, `Math.abs(x)`, `(int) Math.ceil(a / (double) b)`
- `System.currentTimeMillis()` / `System.nanoTime()` — timestamps for Rate Limiter, Cache TTL, Parking Ticket
- `UUID.randomUUID().toString()` — unique IDs for bookings, transactions, orders
- `Arrays.toString(arr)` — readable array printing
- `Objects.requireNonNull(obj, "msg")` — quick null guard in constructors

## 6. Top C++ → Java Gotchas
| C++ | Java |
| :--- | :--- |
| `public:` / `private:` blocks | Modifier goes on **every** field/method (`private int x;`) |
| Unmarked class member = `private` | Unmarked member = **package-private** (always write `private`!) |
| `const` | `final` (cannot reassign variable / override method / extend class) |
| Pointers (`*`, `->`) & `delete` | Everything non-primitive is a reference (`.`); Garbage Collector cleans memory |
| Any `.cpp` filename | `public class Foo` **must** be in `Foo.java` (no leading digits or spaces) |
