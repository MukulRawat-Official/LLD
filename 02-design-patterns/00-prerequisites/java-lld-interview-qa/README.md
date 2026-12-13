# 00 — Java LLD Interview Q&A Bank (Living Reference)

> High-frequency Java & OOP questions asked during Low-Level Design (LLD) and Machine Coding interviews — grows organically whenever a sharp concept comes up during prep.

---

## Q1. Why use an `abstract class` if Java `interface` already has `default` methods?

**3 things an `abstract class` can do that an `interface` (even with `default` methods) NEVER can:**

1. **Hold Instance Fields (Per-Object State):**
   - Interfaces can **only** hold `public static final` constants — they cannot store mutable or per-instance fields like `private String productId;` or `protected int retryCount;`.
2. **Have Constructors:**
   - Abstract classes can run a constructor to initialize and validate shared fields at object creation time; interfaces have no constructors.
3. **Control Visibility & Lock Workflows (`protected` / `final`):**
   - Interface `default` methods are **always `public` and overridable**.
   - An `abstract class` lets you hide internal hooks as `protected abstract` and lock the top-level workflow as `public final` (classic **Template Method** & **Factory Method** pattern).

```mermaid
classDiagram
    class StockObserver {
        <<interface>>
        +update(e RestockEvent) void
        +formatMessage(e RestockEvent) String
    }
    class BaseNotificationFactory {
        <<abstract>>
        #senderId String
        +BaseNotificationFactory(senderId String)
        +sendAlert(msg String) void
        #createChannel()* Channel
    }
    class EmailAlert {
        -email String
        +update(e RestockEvent) void
    }
    class EmailFactory {
        #createChannel() Channel
    }

    StockObserver <|.. EmailAlert : Realization (implements)
    BaseNotificationFactory <|-- EmailFactory : Inheritance (extends)
```

| Feature | `interface` (+ `default` / `static`) | `abstract class` |
| :--- | :---: | :---: |
| Instance fields (state) | ❌ Constants only (`public static final`) | ✅ `private` / `protected` / `final` fields |
| Constructors | ❌ No | ✅ Yes |
| `protected` / `final` methods | ❌ `default` is always `public` & overridable | ✅ Yes (`public final` template + `protected` hooks) |
| Multiple inheritance | ✅ `implements A, B, C` | ❌ Single `extends` only |
| Works with Java `record` & lambdas | ✅ Yes | ❌ Records cannot `extends` a class |

> **1-Line Interview Answer:** *"Use an `interface` (with `default` helpers if needed) for pure behavioral contracts with no shared state (`Strategy`, `Observer`); use an `abstract class` when subclasses genuinely share instance fields, constructor initialization, or a `final` workflow with `protected` hooks (`Template Method`, `Factory Method`)."*

---

## Q2. Why must you override BOTH `equals()` and `hashCode()` for `HashSet` / `LinkedHashSet` / `HashMap` keys?

**How Hash Collections Work Internally (2-Step Lookup):**
1. **`hashCode()` → Pick the Bucket (O(1)):** Internally, `HashSet` / `LinkedHashSet` / `HashMap` store items in an array of slots (**buckets**). `hashCode()` turns your object's key field into an `int` to jump straight to `table[hash % len]`.
2. **`equals(Object o)` → Confirm Exact Class & Value:** Inside that bucket, Java calls `equals()` to handle hash collisions and confirm both objects have the **exact same runtime class** (`getClass() == o.getClass()`) and **equal field values** (`Objects.equals(...)`, never `==` on `String`!).

**The Golden Contract:**
- If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` **MUST** also be `true`.
- **What breaks if you skip them:** `Object.equals()` defaults to memory address (`==`), so `new EmailAlert("a@b.com")` twice creates **duplicates** in a `Set`, and `set.remove(new EmailAlert("a@b.com"))` **fails to find it**.
- **Common Trap:** Writing `equals(EmailAlert o)` instead of `equals(Object o)` **overloads** instead of overriding — `HashSet` will never call it! Always add `@Override` so `javac` catches it.

**Clean Standard Implementation (`import java.util.Objects;`):**
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;                           // same reference fast-path
    if (o == null || getClass() != o.getClass()) return false; // prevents ClassCastException
    EmailAlert other = (EmailAlert) o;
    return Objects.equals(this.emailId, other.emailId);   // value check (never == for String!)
}

@Override
public int hashCode() {
    return Objects.hash(this.emailId);                    // must use the exact same field(s)!
}
```
> **Java 16+ Shortcut & Built-Ins:** Built-in types (`String`, wrapper types `Integer`/`Long`/`Double`, `enum`, and Java `record`s) **already** implement value-based `equals()` & `hashCode()` — you only override them for your own custom `class`es! *(Also remember: `HashSet`/`HashMap` use `hashCode`+`equals`, while sorted `TreeSet`/`TreeMap`/`PriorityQueue` use `Comparator`/`Comparable`.)*

---

## Q3. `HashSet` vs. `LinkedHashSet` vs. `TreeSet` — When to use which in LLD?

| Set Type | Internal Structure | Time (`add` / `remove` / `contains`) | Iteration Order | `null` Allowed? | Lookup Mechanism | Best LLD Use Case |
| :--- | :--- | :---: | :--- | :---: | :--- | :--- |
| **`HashSet`** | Hash table (`HashMap`) | **O(1)** avg | **Unpredictable** (hash bucket order) | Yes (1 `null`) | `hashCode()` + `equals()` | Fast membership / deduplication when order does not matter (`visited` sets, tags) |
| **`LinkedHashSet`** | Hash table + **doubly-linked list** | **O(1)** avg | **Insertion order (FIFO)** | Yes (1 `null`) | `hashCode()` + `equals()` | **Observer subscriber lists** (first to subscribe gets alerted first + deterministic tests), ordered unique queues |
| **`TreeSet`** | Red-Black Tree (`TreeMap`) | **O(log n)** | **Sorted** (natural order or `Comparator`) | **No** (`NullPointerException`) | `Comparable` / `Comparator` | Leaderboards, nearest parking slot / elevator floor (`floor()`, `ceiling()`, `first()`, `last()`) |
| **`ConcurrentHashMap.newKeySet()`** | Striped concurrent hash table | **O(1)** avg | Unpredictable (thread-safe) | **No** | `hashCode()` + `equals()` | Multi-threaded LLD systems (concurrent subscribers, active locks/sessions) |

> **1-Line Interview Answer:** *"Use `HashSet` for pure O(1) dedup, **`LinkedHashSet`** when you want O(1) dedup **plus FIFO traversal order** (like Observer subscribers), `TreeSet` when you need sorted/range queries (`floor`/`ceiling`), and `ConcurrentHashMap.newKeySet()` for thread-safe concurrent sets."*

---

## Q4. What is a Java Method Reference (`obj::method`) vs. a Lambda (`() -> obj.method()`)?

A **method reference (`::`)** is concise syntax for a lambda that simply calls one existing method without transforming its arguments. It passes a **reference to the method without executing it yet** — the receiver decides *when* to invoke it.

| Form | Method Reference | Equivalent Lambda | Common LLD Use |
| :--- | :--- | :--- | :--- |
| **Bound instance method** | `o1::ship` | `() -> o1.ship()` | Passing deferred actions to `Runnable` test helpers (`assertIllegalState(o1::ship, ...)`) |
| **Unbound instance method** | `User::getAge` | `u -> u.getAge()` | Sorting (`Comparator.comparingInt(User::getAge)`) & stream mapping |
| **Static method** | `Integer::parseInt` | `s -> Integer.parseInt(s)` | Parsing / mapping pipelines |
| **Constructor reference** | `ArrayList::new` | `() -> new ArrayList<>()` | Factory suppliers & `computeIfAbsent` |

> **1-Line Interview Answer:** *"A method reference like `o1::ship` is identical to `() -> o1.ship()` — it packages a call as a functional interface (like `Runnable`) without running it immediately, so a helper or scheduler can invoke it later via `action.run()`."*
