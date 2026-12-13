# P04 — Builder Pattern: Lesson & UML

> **Topic:** Creational Design Pattern — Builder *(Static Nested Fluent, Classic GoF Director & Step Builder)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Creational Design Pattern *(constructs complex objects step-by-step and separates construction & validation from the final object representation)*

**Definition:** Separate the step-by-step construction of a complex object from its final representation so callers can configure optional fields cleanly, enforce cross-field validation at build time, and produce an **immutable** object.

> **Mental Model (How to Think):** Instead of stuffing 8 arguments into one unreadable constructor (or exposing setters that leave an object half-built), you hand the caller a mutable **staging workbench (`Builder`)** with readable chained methods — and only when `.build()` is called do you validate everything and stamp out the final **frozen (`final`) `Product`**.

### Three Java Builder Variants (Know All 3!)

| Variant | How It Works | Interview Use Case |
| :--- | :--- | :--- |
| **1. Static Nested Fluent Builder** *(Effective Java)* | `public static class Builder` inside `Product`, required fields in `Builder(...)` constructor, optional methods return `this`, `build()` validates & returns immutable `Product` | **#1 in Java LLD interviews** — many optional fields, defaults, immutability, and cross-field validation (`HttpRequest`, `UserProfile`, `Query`) |
| **2. Classic GoF Director Builder** | `Builder` interface + `ConcreteBuilder`s + `Director` that executes the same build recipe in a fixed order | When the **same construction recipe** must produce different representations (`HouseBuilder` → `WoodenHouse` / `GlassHouse`, `ReportBuilder` → `Pdf` / `Html`) |
| **3. Step Builder** *(Staged Interfaces)* | Chain of interfaces (`Step1` → `Step2` → `BuildStep`); each required method returns the *next* interface, so `.build()` is only callable at the end | **Compile-time safety** when there are 3+ required fields or strict step ordering and you want the compiler (not a runtime check) to enforce every mandatory step |

**Core Participants:**
- **`Product`:** The final complex (ideally **immutable**) object with `private final` fields and a `private` constructor.
- **`Builder`:**
  - *Fluent style:* `public static class Builder` nested inside `Product` holding temporary mutable fields, fluent methods (`return this`), and `build()`.
  - *GoF style:* `<<interface>> Builder` declaring each construction step (`buildPartA()`, `buildPartB()`, `build()`).
  - *Step style:* Sequence of small interfaces (`Step1`, `Step2`, `BuildStep`) all implemented by one private/nested builder class.
- **`ConcreteBuilder`** *(GoF only)*: Implements the `Builder` steps for one specific representation and assembles the `Product`.
- **`Director`** *(GoF, optional)*: Holds a `Builder` reference (`Aggregation`) and executes build steps in a predefined recipe order.

**When to use:**
- **Static Nested Fluent Builder (Effective Java):**
  - **When:** A class has **many optional parameters** (4+), where overloading constructors creates an unreadable "telescoping constructor" chain (`new Req(url, "GET", null, null, 3000, true)`), OR you want an **immutable** object whose fields must be validated together before the object ever exists.
  - **Example:** `HttpRequest`, `EmailMessage`, `DatabaseConfig`, `SearchFilter`.
- **Classic GoF Director Builder:**
  - **When:** Building an object requires a **multi-step recipe** whose exact sequence stays the same, while different builders produce different final representations.
  - **Example:** Building a `Report` in PDF vs. HTML, or constructing a `House` from standard presets via a `Director`.
- **Step Builder (Staged Builder):**
  - **When:** An object has **several mandatory fields** that must be provided in a guided order, and you want IDE autocomplete + the compiler to make forgetting a required field impossible *(accepting extra interface boilerplate)*.
  - **Example:** `Email.builder().to("a@b.com").subject("Hi").body("...").build()`, or multi-stage `Order` / `Pipeline` builders.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility Principle — *One class, one reason to change*):** The `Builder` owns staging, defaults, and construction validation; the `Product` owns only its immutable domain state and behavior.
- **OCP (Open/Closed Principle — *Open for extension, closed for modification*):** In the GoF variant, adding a new representation means adding a new `ConcreteBuilder` without touching `Director`. In the Fluent variant, adding a new optional field with a default does not break existing callers.

---

### Variant A: Static Nested Fluent Builder *(Effective Java — Most Used in Java)*

```mermaid
classDiagram
    class Client {
        +main() void
    }
    class ProductBuilder["Product.Builder"] {
        <<static nested>>
        -requiredA Type
        -optionalB Type
        +Builder(requiredA)
        +optionalB(val) Builder
        +build() Product
    }
    class Product {
        <<immutable>>
        -requiredA Type
        -optionalB Type
        -Product(b Builder)
        +getRequiredA() Type
        +getOptionalB() Type
    }

    Client ..> ProductBuilder : configures & calls build() (Dependency / USES-A)
    ProductBuilder ..> Product : validates & creates (Dependency / USES-A)
    Client ..> Product : receives immutable instance (Dependency / USES-A)
```

**Arrows in Static Nested Fluent Builder:**
- **`Client ╌╌> Product.Builder` (Dependency — USES-A):** `Client` instantiates `new Product.Builder(required)`, chains optional methods, and calls `.build()`.
- **`Product.Builder ╌╌> Product` (Dependency — USES-A):** Inside `build()`, `Builder` validates all invariants and invokes `Product`'s `private` constructor (`new Product(this)`).
- **`Client ╌╌> Product` (Dependency — USES-A):** `Client` receives and uses the finished immutable `Product` without ever being able to call `new Product(...)` directly.

```java
class Computer {                                                    // [Product] (immutable)
    private final String cpu;                                       // required
    private final int ramGb;                                        // optional (default 16)
    private Computer(Builder b) { this.cpu = b.cpu; this.ramGb = b.ramGb; }

    public static class Builder {                                   // [Product.Builder]
        private final String cpu;                                   // required in constructor
        private int ramGb = 16;                                     // sensible default
        public Builder(String cpu) { this.cpu = cpu; }
        public Builder ramGb(int ramGb) { this.ramGb = ramGb; return this; }
        public Computer build() {                                   // validates & creates [Product] (Dependency — USES-A)
            if (cpu == null || cpu.isBlank()) throw new IllegalArgumentException("CPU required");
            if (ramGb <= 0) throw new IllegalArgumentException("RAM must be > 0");
            return new Computer(this);
        }
    }
}
// Client: Computer pc = new Computer.Builder("M4 Pro").ramGb(32).build();
```

---

### Variant B: Classic GoF Builder (+ Optional Director)

```mermaid
classDiagram
    class Client {
        +main() void
    }
    class Director {
        -builder Builder
        +Director(b Builder)
        +construct() Product
    }
    class Builder {
        <<interface>>
        +buildPartA() Builder
        +buildPartB() Builder
        +build() Product
    }
    class ConcreteBuilder {
        -partA Type
        -partB Type
        +buildPartA() Builder
        +buildPartB() Builder
        +build() Product
    }
    class Product {
        -partA Type
        -partB Type
        +getSummary() String
    }

    Client ..> Director : triggers construct() (Dependency / USES-A)
    Director o-- Builder : Aggregation (Weak HAS-A)
    Builder <|.. ConcreteBuilder : Realization (implements)
    ConcreteBuilder ..> Product : creates (Dependency / USES-A)
```

**Arrows in Classic GoF Builder:**
- **`Client ╌╌> Director` (Dependency — USES-A):** `Client` picks a concrete builder, hands it to `Director`, and triggers `construct()`.
- **`Director ◇── Builder` (Aggregation — Weak HAS-A):** `Director` holds an injected `Builder` reference and calls its steps in a fixed recipe order (does not own the builder's lifecycle).
- **`Builder ◁╌╌ ConcreteBuilder` (Realization — IS-A / implements):** `ConcreteBuilder` implements each step for one specific representation.
- **`ConcreteBuilder ╌╌> Product` (Dependency — USES-A):** `ConcreteBuilder` assembles and returns the `Product` from `build()`.

```java
interface HouseBuilder { HouseBuilder walls(); HouseBuilder roof(); House build(); } // [Builder]
class WoodenHouseBuilder implements HouseBuilder {                  // [ConcreteBuilder] implements [Builder]
    private String walls, roof;
    public HouseBuilder walls() { this.walls = "Timber"; return this; }
    public HouseBuilder roof()  { this.roof = "Shingles"; return this; }
    public House build()        { return new House(walls, roof); }  // creates [Product] (Dependency — USES-A)
}
class HouseDirector {                                               // [Director]
    private final HouseBuilder builder;                             // Aggregation (Weak HAS-A) to [Builder]
    HouseDirector(HouseBuilder b) { this.builder = b; }
    public House construct() { return builder.walls().roof().build(); }
}

// Client usage (what happens behind the scenes):
HouseDirector director = new HouseDirector(new WoodenHouseBuilder()); // injects [ConcreteBuilder]
House cabin = director.construct();                                   // runs walls() -> roof() -> build() -> Wooden House
```

---

### Variant C: Step Builder *(Compile-Time Staged Interfaces)*

```mermaid
classDiagram
    class Step1 {
        <<interface>>
        +requiredA(a) Step2
    }
    class Step2 {
        <<interface>>
        +requiredB(b) BuildStep
    }
    class BuildStep {
        <<interface>>
        +optionalC(c) BuildStep
        +build() Product
    }
    class ProductSteps["Product.Steps"] {
        <<static nested>>
        -reqA Type
        -reqB Type
        -optC Type
        +requiredA(a) Step2
        +requiredB(b) BuildStep
        +optionalC(c) BuildStep
        +build() Product
    }
    class Product {
        <<immutable>>
        -Product(s Steps)
        +builder()$ Step1
    }

    Step1 ..> Step2 : returns (Dependency / USES-A)
    Step2 ..> BuildStep : returns (Dependency / USES-A)
    Step1 <|.. ProductSteps : Realization (implements)
    Step2 <|.. ProductSteps : Realization (implements)
    BuildStep <|.. ProductSteps : Realization (implements)
    ProductSteps ..> Product : creates (Dependency / USES-A)
```

**Arrows in Step Builder:**
- **`Step1 ╌╌> Step2 ╌╌> BuildStep` (Dependency — USES-A):** Each interface's method returns the *next* stage's interface, guiding the caller step-by-step at compile time.
- **`Step1 / Step2 / BuildStep ◁╌╌ Product.Steps` (Realization — IS-A / implements):** One concrete builder class implements all stage interfaces and returns `this` as the next interface type.
- **`Product.Steps ╌╌> Product` (Dependency — USES-A):** `build()` (only exposed on the final `BuildStep`) validates and constructs the immutable `Product`.

```java
class Email {                                                       // [Product] (immutable)
    interface ToStep      { SubjectStep to(String to); }            // [Step1] -> returns [Step2]
    interface SubjectStep { BuildStep subject(String s); }          // [Step2] -> returns [BuildStep]
    interface BuildStep   { BuildStep cc(String cc); Email build(); } // [BuildStep] (optionals + build)

    private static class Steps implements ToStep, SubjectStep, BuildStep { // [Product.Steps] implements all steps
        private String to, subject, cc;
        public SubjectStep to(String to)      { this.to = to; return this; }
        public BuildStep subject(String s)    { this.subject = s; return this; }
        public BuildStep cc(String cc)        { this.cc = cc; return this; }
        public Email build()                  { return new Email(this); }  // creates [Product] (Dependency — USES-A)
    }
    public static ToStep builder() { return new Steps(); }          // entry point forces Step1 first!
}
// Client: Email e = Email.builder().to("a@b.com").subject("Hi").cc("c@d.com").build();
```

---

## 1. Live Example — Problem Statement & Requirements

**Design an Immutable HTTP Request Construction System.**

A backend SDK needs to let developers construct outgoing HTTP requests cleanly without messy multi-argument constructors or mutable setter objects that can be modified mid-flight.

### Functional Requirements (FR)
1. **Required Fields (must always be provided):**
   - **HTTP Method** (e.g., `GET`, `POST`, `PUT`, `DELETE` — restrict to a valid fixed set, not arbitrary strings).
   - **Target URL** (must be non-null, non-blank, and start with `http://` or `https://`).
2. **Optional Fields (with sensible defaults):**
   - **Headers** (key-value string pairs — default: empty; allow adding one header at a time and/or bulk headers).
   - **Query Parameters** (key-value string pairs — default: empty; allow adding one param at a time).
   - **Request Body** (optional string payload — default: `null` / absent).
   - **Timeout in Milliseconds** (default: `5000` ms).
   - **Follow Redirects** (boolean flag — default: `true`).
3. **Fluent Step-by-Step Construction:**
   - Callers should be able to chain optional configurations in any order and finalize the object in one terminal call.
4. **Build-Time Validation (Single Field + Cross-Field Rules):**
   - Reject missing/blank URL or URL without `http://` / `https://`.
   - Reject `timeoutMs <= 0`.
   - Reject null/blank header keys or query parameter keys.
   - **Cross-field rule:** A `GET` or `DELETE` request must **not** carry a non-empty request body (fail fast on build!).

### Non-Functional Requirements (NFR)
1. **True Immutability:**
   - Once built, the request object must be **completely immutable** — all fields `private final`, no setters, and external callers must **not** be able to mutate headers or query params even if they keep a reference to a map passed in during building or call the getter (defensive copy + unmodifiable map).
2. **Encapsulation:**
   - External callers must **not** be able to bypass validation by calling `new` directly on the request class.
3. **Pure OOP (No Threading):**
   - Focus cleanly on object construction, validation, defensive copying, and readability — no concurrency or actual network I/O needed.
4. **Scope:**
   - *In scope:* Immutable request model, fluent builder with defaults & cross-field validation, and a `main` driver verifying valid builds, immutability (attempting to mutate returned maps / input maps), and invalid builds (catching validation exceptions).
   - *Out of scope:* Actually opening sockets or sending real HTTP calls over the network.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class Client {
        +main(args String[]) void
    }
    class HttpMethod {
        <<enum>>
        GET
        POST
        PUT
        DELETE
    }
    class HttpRequestBuilder["HttpRequest.Builder"] {
        <<static nested>>
        -method HttpMethod
        -url String
        -headers Map~String, String~
        -queryParams Map~String, String~
        -body String
        -timeoutMs int
        -followRedirects boolean
        +Builder(method HttpMethod, url String)
        +header(key String, value String) Builder
        +headers(map Map~String, String~) Builder
        +queryParam(key String, value String) Builder
        +body(body String) Builder
        +timeoutMs(ms int) Builder
        +followRedirects(flag boolean) Builder
        +build() HttpRequest
    }
    class HttpRequest {
        <<immutable>>
        -method HttpMethod
        -url String
        -headers Map~String, String~
        -queryParams Map~String, String~
        -body String
        -timeoutMs int
        -followRedirects boolean
        -HttpRequest(b Builder)
        +getMethod() HttpMethod
        +getUrl() String
        +getHeaders() Map~String, String~
        +getQueryParams() Map~String, String~
        +getBody() String
        +getTimeoutMs() int
        +isFollowRedirects() boolean
    }

    Client ..> HttpRequestBuilder : configures & builds (Dependency / USES-A)
    HttpRequestBuilder ..> HttpRequest : validates & creates (Dependency / USES-A)
    Client ..> HttpRequest : receives immutable instance (Dependency / USES-A)
    HttpRequestBuilder --> HttpMethod : Association (HAS-A)
    HttpRequest --> HttpMethod : Association (HAS-A)
```

**Key Design Decisions Locked:**
- **`<<enum>> HttpMethod`:** Restricts HTTP methods at compile time to `GET`, `POST`, `PUT`, `DELETE` (no arbitrary strings).
- **Required vs. Optional Split:** `Builder(HttpMethod method, String url)` enforces the 2 required fields upfront; optional methods (`header`, `headers`, `queryParam`, `body`, `timeoutMs`, `followRedirects`) all return **`Builder`** (`return this;`) for fluent chaining.
- **Validation Gatekeeper (`build()`):** Validates URL (`http://` or `https://`), `timeoutMs > 0`, non-blank header/query keys, and the **cross-field rule** (`GET`/`DELETE` cannot have a non-empty body) before calling `private HttpRequest(Builder b)`.
- **True Immutability:** All `HttpRequest` fields are `private final`; `headers` and `queryParams` are copied via `Map.copyOf(...)` inside `private HttpRequest(Builder b)` so neither the caller's original map nor getter calls can mutate the built request.

---

## 3. Live Example — Sample Java Code

Full verified implementation (`HttpMethod` + immutable `HttpRequest` + `HttpRequest.Builder` + validation tests): [`./BuilderDemo.java`](./BuilderDemo.java)

**Core Wiring Snapshot (Effective Java Static Nested Fluent Builder):**
```java
class HttpRequest {                                                 // [Product] (immutable)
    private final HttpMethod method;
    private final String url;
    private final Map<String, String> query, headers;
    private final String body; private final int timeout; private final boolean redirect;

    private HttpRequest(Builder b) {                                // private: forces build() validation
        this.method = b.method; this.url = b.url;
        this.query = Map.copyOf(b.queries);                         // defensive unmodifiable copy
        this.headers = Map.copyOf(b.headers);
        this.body = b.body; this.timeout = b.timeout; this.redirect = b.redirect;
    }

    public static class Builder {                                   // [Product.Builder] (mutable draft)
        private final HttpMethod method; private final String url;  // required fields
        private final Map<String, String> queries = new HashMap<>(), headers = new HashMap<>();
        private String body = null; private int timeout = 5000; private boolean redirect = true;
        public Builder(HttpMethod method, String url) { /* null & http(s):// checks */ }
        public Builder addHeader(String k, String v)  { /* validate */ headers.put(k, v); return this; }
        public HttpRequest build() {                                // cross-field gatekeeper
            if ((method == HttpMethod.GET || method == HttpMethod.DELETE) && body != null && !body.isBlank())
                throw new IllegalArgumentException(method + " request cannot have a non-empty body");
            return new HttpRequest(this);
        }
    }
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** A complex object has **4+ optional parameters** (avoiding telescoping constructors), needs **true immutability** once constructed, or requires **cross-field validation** before the object can exist (`HttpRequest`, `Email`, `Query`).
- **Classic Design Trap:** Copying mutable collections by reference (`this.headers = b.headers;`) instead of **`Map.copyOf(b.headers)`** — leaks mutability if the caller reuses the `Builder` or calls `req.getHeaders().put(...)`. Also never mark optional fields `final` inside `Builder` (only inside `Product`).
- **Builder vs. Factory:** **Factory** picks *which concrete subclass* to instantiate in one step (`Email` vs `SMS`); **Builder** configures *one complex object* step-by-step across many optional fields and validates invariants at `.build()`.
- **Interview / OCP Follow-Up:** Put 1–3 required fields in `Builder(...)` for compile-time safety; if an interviewer asks *"how do you enforce 4+ required fields in a strict order at compile time?"*, answer **Step Builder** (chained stage interfaces where `.build()` only exists on the final `BuildStep`).
