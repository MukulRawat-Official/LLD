# P03 — Singleton Pattern: Lesson & UML

> **Topic:** Creational Design Pattern — Singleton *(Double-Checked Locking, Bill Pugh & `enum` Singleton)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Creational Design Pattern *(guarantees a class has only one instance and provides a global point of access to it)*

**Definition:** Restrict instantiation of a class to a single shared object in the JVM by hiding its constructor (`private`) and exposing one static accessor (`getInstance()`).

> **Mental Model (How to Think):** Lock the constructor (`private`) so nobody can call `new`, store the single object inside the class itself (`private static`), and expose one `public static getInstance()` door that returns the **exact same instance (`==`)** every time.

### Thread-Safe Java Singleton Variants (Know the Trade-Offs!)

| Variant | How It Works | Interview Trade-off |
| :--- | :--- | :--- |
| **1. Eager Initialization** | `private static final S INSTANCE = new S();` created when class loads | Simple & thread-safe, **but** creates object even if never used (no lazy init) |
| **2. Double-Checked Locking (DCL)** | `private static volatile S instance;` + check `null` → `synchronized` → check `null` again | **Most asked in LLD interviews** — lazy, fast after init, and explicitly proves `volatile` knowledge |
| **3. Bill Pugh (Static Inner Class)** | Inner `static class Holder { static final S INSTANCE = new S(); }` | Clean lazy init without `synchronized` overhead (JVM loads inner class only when `getInstance()` is called) |
| **4. `enum` Singleton** *(Effective Java)* | `enum Config { INSTANCE; ... }` | **Simplest & safest** — thread-safe by JVM, immune to reflection and serialization hacks (but cannot be lazy or extend a class) |

**Core Participants:**
- **`Singleton`:**
  - `private static volatile Singleton instance;` — holds the single shared instance inside the class itself (`HAS-A` self-reference).
  - `private Singleton()` — blocks any external class from calling `new Singleton()`.
  - `public static Singleton getInstance()` — global access door creating/returning that single instance.

**When to use:**
- **When:** Exactly **one** shared coordinator must exist across the whole app (creating duplicates would waste resources or cause conflicting state).
  - **Example:** `AppConfig`, `Logger`, `DatabaseConnectionPool`, or an in-memory `MetricsRegistry`.

**SOLID & Interview Trade-Offs:**
- **SRP Caution:** A Singleton manages **both** its business logic and its own lifecycle (creating/caching itself). In large apps, overusing Singletons hides dependencies as global state and makes unit testing harder — prefer passing the instance via Dependency Injection when you can, and reserve Singleton for truly app-wide shared resources.

```mermaid
classDiagram
    class Client {
        +main() void
    }
    class Singleton {
        -instance$ Singleton
        -Singleton()
        +getInstance()$ Singleton
        +doWork() void
    }

    Client ..> Singleton : calls getInstance() (Dependency / USES-A)
    Singleton --> Singleton : holds own instance (Association / HAS-A)
```

**Arrows in Singleton:**
- **`Client ╌╌> Singleton` (Dependency — USES-A):** `Client` calls `Singleton.getInstance()` inside a method without necessarily owning its creation (`new` is blocked).
- **`Singleton ──> Singleton` (Association — HAS-A / static self-reference):** The class holds its own single instance in a `private static` field *(plain Association, **no diamond** — diamonds are only for Whole–Part relationships, not a class referencing itself)*.

```java
class PrinterSpooler {                                             // [Singleton]
    private static volatile PrinterSpooler instance;               // Association (HAS-A self-ref); volatile prevents half-built reads
    private PrinterSpooler() {}                                    // blocks external `new PrinterSpooler()`

    public static PrinterSpooler getInstance() {                   // global access door
        if (instance == null) {                                    // 1st check (fast path, no lock)
            synchronized (PrinterSpooler.class) {
                if (instance == null) {                            // 2nd check (safe inside lock)
                    instance = new PrinterSpooler();
                }
            }
        }
        return instance;
    }
    public void printJob(String doc) { System.out.println("Printing: " + doc); }
}
// Client: PrinterSpooler s = PrinterSpooler.getInstance(); s.printJob("invoice.pdf");
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Thread-Safe Application Configuration Manager.**

An application loads environment settings (for example: `env`, `db.url`, `max.retries`) and shares them across many services and concurrent worker threads. Two threads must **never** accidentally create two different config instances.

### Functional Requirements (FR)
1. **Shared Key-Value Config Store:**
   - Support storing and reading string configuration settings:
     - `set(key, value)` — saves/updates a setting.
     - `get(key)` — returns the configured value (or throws / handles missing keys cleanly — you decide the contract!).
     - `getAll()` — returns a **read-only snapshot** (`Map<String, String>`) so callers cannot mutate the internal map directly.
2. **Part A — Double-Checked Locking (`DCL + volatile`):**
   - Lazy-initialize the single instance safely under concurrent access.
   - Spin up **10 concurrent threads** calling `getInstance()` simultaneously and assert that every thread receives the **exact same object reference (`==`)**, plus setting a key from one reference is visible from all others.
3. **Part B — `enum` Singleton:**
   - Implement the same thread-safe config manager using Java's **`enum` Singleton** idiom and verify multiple lookups/threads share the exact same `INSTANCE`.

### Non-Functional Requirements (NFR)
1. **Thread Safety:** Use `ConcurrentHashMap` (not plain `HashMap`) so concurrent `get`/`set` calls from multiple threads never corrupt map state.
2. **Fail-Fast Validation:** Reject `null` or blank keys and `null` values immediately with clear `IllegalArgumentException`s.
3. **Encapsulation:** Keep the constructor `private` (Part A) and return an unmodifiable copy from `getAll()`.
4. **Scope:**
   - *In scope:* In-memory thread-safe config manager, multi-threaded verification in `main`.
   - *Out of scope:* Reading `.properties` / `.yaml` files from disk, hot-reloading watchers, remote config servers.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class Client {
        +main(args String[]) void
    }
    class Configurator {
        -instance$ Configurator
        -settings Map~String, String~
        -Configurator()
        +getInstance()$ Configurator
        +set(key String, value String) void
        +get(key String) String
        +getAll() Map~String, String~
    }
    class EnumConfigurator {
        <<enum>>
        INSTANCE
        -settings Map~String, String~
        +set(key String, value String) void
        +get(key String) String
        +getAll() Map~String, String~
    }

    Client ..> Configurator : calls getInstance() (Dependency / USES-A)
    Client ..> EnumConfigurator : uses INSTANCE (Dependency / USES-A)
    Configurator --> Configurator : holds own instance (Association / HAS-A)
```

**Key Design Decisions Locked:**
- **Part A (`Configurator` — DCL = Double-Checked Locking + `volatile`):** `private static volatile Configurator instance`, `private Configurator()`, zero-arg `public static Configurator getInstance()`, backed by `ConcurrentHashMap<String, String>`.
- **Part B (`<<enum>> EnumConfigurator`):** Single `INSTANCE` constant managed by the JVM — no `private` constructor or `getInstance()` needed.
- **Encapsulation & Validation:** Fail-fast `IllegalArgumentException` on null/blank key or null value; `getAll()` returns `Map.copyOf(settings)`.

---

## 3. Live Example — Sample Java Code

Full verified implementation (Part A DCL + Part B `enum` + 10-thread concurrency test): [`./SingletonDemo.java`](./SingletonDemo.java)

**Core Wiring Snapshot (DCL + `enum`):**
```java
class Configurator {                                              // Part A: Lazy DCL Singleton
    private static volatile Configurator config;                  // static self-ref; volatile stops reordering
    private final Map<String, String> keys = new ConcurrentHashMap<>();
    private Configurator() {}                                     // blocks external `new`

    public static Configurator getInstance() {
        if (config == null) {                                     // 1st check (fast path, no lock)
            synchronized (Configurator.class) {                   // class-level lock (never lock on null!)
                if (config == null) config = new Configurator();  // 2nd check (safe inside lock)
            }
        }
        return config;
    }
    public Map<String, String> getAll() { return Map.copyOf(keys); }
}

enum EnumConfigurator {                                           // Part B: Effective Java enum Singleton
    INSTANCE;                                                     // JVM-locked, reflection/serialization-safe
    private final Map<String, String> keys = new ConcurrentHashMap<>();
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Exactly **one** shared coordinator must exist across the entire JVM (`AppConfig`, `Logger`, `ConnectionPool`, `MetricsRegistry`), where duplicate instances would waste resources or cause split state.
- **Classic Design Trap:** Omitting `volatile` on the DCL `instance` field — JVM/CPU instruction reordering can publish a half-constructed object to another thread before the constructor finishes! Also never `synchronized (instance)` (throws `NullPointerException` when `null`).
- **Singleton vs. Static Utility Class:** A Singleton is a real **object** that can `implements` interfaces, be passed via Dependency Injection, hold polymorphic state, and be lazy-initialized — a `static`-only utility class (`Math`) cannot.
- **Interview / DI Follow-Up:** Overusing Singletons hides dependencies as global state and hurts unit testing (SRP caution). In production systems, prefer **Dependency Injection** (injecting a single shared instance via constructor) or an **`enum` implementing an interface** so callers remain mockable.
