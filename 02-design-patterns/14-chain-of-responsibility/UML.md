# P14 — Chain of Responsibility Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Chain of Responsibility *(Sequential Handler Pipeline & Delegation)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways`

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(passes a request along a chain of handlers so each handler decides either to process/reject it or forward it to the next handler)*

**Definition:** Avoid coupling the sender of a request to its receiver by giving multiple handler objects a chance to handle the request sequentially along a dynamically linked chain.

> **Mental Model (How to Think):** Think of **airport security checkpoints** or **customer support escalation (L1 → L2 → Manager)**. Every station implements the same `Handler` contract (`IS-A`) and holds a pointer to the `next` station (`HAS-A` — **Shape B**): each station does its check and either **blocks/resolves** the request right there or forwards it onward with `handleNext(req)`.

| Chain Style | How Forwarding Works | Common Interview Use Case |
| :--- | :--- | :--- |
| **1. Intercepting / Filter Pipeline** | Every handler validates/enriches and forwards to `next`; **any failure short-circuits** and stops the chain | Auth → Rate Limit → Role Check → Controller (HTTP/API middleware) |
| **2. First-Match / Greedy Handler** | First handler that can resolve handles it and stops (or splits work and passes the remainder) | Support Escalation (`L1 -> L2 -> Director`), ATM Cash Dispenser (`₹500 -> ₹200 -> ₹100`) |

**Core Participants:**
- **`Handler` (`<<interface>>`):** Declares the linking method (`setNext(Handler)`) and execution contract (`handle(Request)`).
- **`BaseHandler` (`<<abstract>>`):** Optional but high-ROI shared base implementing `Handler` (`IS-A`) and holding `- next : Handler` (`Aggregation — Weak HAS-A`), providing fluent `setNext` chaining (`return next;`) and a `protected handleNext(req)` helper so subclasses stay tiny.
- **`ConcreteHandlerA` / `ConcreteHandlerB`:** Extend `BaseHandler`, perform one focused responsibility, and either short-circuit or call `handleNext(req)`.

**When to use:**
- **When:** A request must pass through **multiple sequential checks or fallback levels**, and you want to add, remove, or reorder steps at runtime without editing one giant `if/else` method.
  - **Example:** HTTP/API middleware filters (`Auth -> RateLimit -> Validation`), logging level pipelines (`INFO -> WARN -> ERROR`), ATM note dispensing (`₹500 -> ₹200 -> ₹100`), and expense approval limits (`Lead -> Manager -> VP`).
- **When NOT to use:** Only 1 fixed check exists or steps depend on arbitrary branching graphs instead of a linear pipeline.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility Principle — *One class, one reason to change*):** Each handler owns exactly one rule (e.g., auth *or* rate limiting) instead of one bloated validator.
- **OCP (Open/Closed Principle — *Open for extension, closed for modification*):** Inserting a new step (e.g., IP Allowlist) means writing a new handler class and linking it into the chain — zero edits to existing handlers.
- **DIP (Dependency Inversion Principle — *Depend on abstractions, not concretions*):** Each handler holds a reference only to the `Handler` interface (`next`), never knowing what concrete handler comes after it.

### Standard GoF Chain of Responsibility UML

```mermaid
classDiagram
    class Handler {
        <<interface>>
        +setNext(h Handler) Handler
        +handle(req Request) void
    }
    class BaseHandler {
        <<abstract>>
        -next Handler
        +setNext(h Handler) Handler
        #handleNext(req Request) void
    }
    class ConcreteHandlerA {
        +handle(req Request) void
    }
    class ConcreteHandlerB {
        +handle(req Request) void
    }

    Handler <|.. BaseHandler : Realization (implements)
    BaseHandler o-- Handler : Aggregation (Weak HAS-A)
    BaseHandler <|-- ConcreteHandlerA : Inheritance (extends)
    BaseHandler <|-- ConcreteHandlerB : Inheritance (extends)
```

**Arrows in Standard Chain of Responsibility UML:**
- **`Handler ◁╌╌ BaseHandler` (Realization — IS-A / implements):** `BaseHandler` implements the `Handler` contract so every step looks identical to callers.
- **`BaseHandler ◇──> Handler` (Aggregation — Weak HAS-A):** `BaseHandler` holds a swappable `next` pointer to the next `Handler` in the chain.
- **`BaseHandler ◁── ConcreteHandlerA / ConcreteHandlerB` (Inheritance — IS-A / extends):** Concrete handlers inherit `next` storage, `setNext()`, and `handleNext()`.

```java
interface SupportHandler {                                           // [Handler]
    SupportHandler setNext(SupportHandler next);
    void handle(int severity);
}
abstract class BaseSupport implements SupportHandler {               // [BaseHandler] implements [Handler]
    private SupportHandler next;                                     // Aggregation (Weak HAS-A) to [Handler]
    public SupportHandler setNext(SupportHandler next) { this.next = next; return next; }
    protected void handleNext(int severity) { if (next != null) next.handle(severity); }
}
class Level1Support extends BaseSupport {                            // [ConcreteHandlerA] extends [BaseHandler]
    public void handle(int severity) {
        if (severity <= 1) System.out.println("L1 resolved ticket");
        else handleNext(severity);                                   // escalates to next handler
    }
}
class Level2Support extends BaseSupport {                            // [ConcreteHandlerB] extends [BaseHandler]
    public void handle(int severity) { System.out.println("L2 resolved ticket"); }
}

// Client usage (what happens behind the scenes):
SupportHandler chain = new Level1Support();
chain.setNext(new Level2Support());  // links L1 -> L2
chain.handle(1);                     // L1 handles directly -> "L1 resolved ticket" (stops)
chain.handle(2);                     // L1 calls handleNext(2) -> L2 handles -> "L2 resolved ticket"
```

---

## 1. Live Example — Problem Statement & Requirements

**Design an API Request Security & Validation Pipeline.**

An API gateway receives incoming requests and must push each request through an ordered sequence of security and validation checks before allowing it to reach the backend service. Different routes or environments may wire or reorder these checks dynamically, and any failing check must stop the pipeline immediately.

### Functional Requirements (FR)
1. **Incoming Request Data:**
   - Every incoming request carries an **auth token**, a **client identifier** (for rate tracking), a **user role** (e.g., standard user vs. admin), and a **target path** (e.g., `/orders` or `/admin/metrics`).
2. **Three Sequential Pipeline Stages:**
   - **Stage 1 — Authentication Check:** Verify that the auth token is present and valid (for example, starts with a valid prefix or matches an expected token). If invalid/missing, reject immediately without running later checks.
   - **Stage 2 — Per-Client Rate Limiter:** Track request counts per client identifier and allow up to a configurable limit (e.g., max 2–3 requests per client). If exceeded, reject immediately without reaching authorization.
   - **Stage 3 — Role-Based Path Authorization:** If the target path is an admin path (e.g., starts with `/admin`), require the user role to be admin; regular paths allow any authenticated user.
3. **Dynamic Wiring & Fluent Chaining:**
   - Callers must be able to assemble and reorder stages dynamically at runtime (e.g., linking Stage 1 → Stage 2 → Stage 3) and pass requests to the head of the chain through one uniform entry call.
4. **Zero-Edit Extensibility:**
   - Adding a new stage later (such as IP allowlisting or request-body schema validation) must require **zero edits** to existing pipeline stages.

### Non-Functional Requirements (NFR)
1. **No Monolithic Conditional Pipeline:**
   - Do not write one giant `if/else` block checking auth, rate limits, and roles inside a single method.
2. **Short-Circuit Fail-Fast & Safe Chain End:**
   - When any stage rejects a request, it must fail loudly (e.g., throwing a clear `SecurityException` or `IllegalStateException` / `IllegalArgumentException`) and **never** invoke downstream stages.
   - When the final stage passes and there is no next stage (`null`), the pipeline must finish cleanly without throwing a `NullPointerException`.
3. **Pure OOP (Single-Threaded Focus):**
   - Focus cleanly on `IS-A` + `HAS-A` recursive chaining, fluent linking, and short-circuit delegation — no HTTP servers, real JWT crypto, databases, or multithreading needed.
4. **Scope:**
   - *In scope:* Request data model, common pipeline abstraction, shared base linking logic, 3 concrete stages, and a `main` driver verifying: valid regular request, valid admin request, unauthenticated rejection (proving rate-limit count didn't increment!), rate-limit exceeded rejection, and unauthorized `/admin` rejection.
   - *Out of scope:* Real JWT parsing, sliding-window timers, network sockets, or persistence.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class UserRole {
        <<enum>>
        USER
        ADMIN
    }
    class ApiRequest {
        -authToken String
        -clientId String
        -role UserRole
        -path String
        +getAuthToken() String
        +getClientId() String
        +getRole() UserRole
        +getPath() String
    }
    class RequestHandler {
        <<interface>>
        +setNext(next RequestHandler) RequestHandler
        +handleRequest(req ApiRequest) void
    }
    class BaseHandler {
        <<abstract>>
        -next RequestHandler
        +setNext(next RequestHandler) RequestHandler
        #moveToNextHandler(req ApiRequest) void
    }
    class AuthHandler {
        +AuthHandler()
        +handleRequest(req ApiRequest) void
    }
    class RateLimitHandler {
        -maxRequests int
        -requestCounts Map~String, Integer~
        +RateLimitHandler(maxRequests int)
        +handleRequest(req ApiRequest) void
    }
    class RoleAuthHandler {
        +RoleAuthHandler()
        +handleRequest(req ApiRequest) void
    }

    ApiRequest --> UserRole : Association (HAS-A)
    RequestHandler ..> ApiRequest : Dependency (USES-A)
    RequestHandler <|.. BaseHandler : Realization (implements)
    BaseHandler o-- RequestHandler : Aggregation (Weak HAS-A)
    BaseHandler <|-- AuthHandler : Inheritance (extends)
    BaseHandler <|-- RateLimitHandler : Inheritance (extends)
    BaseHandler <|-- RoleAuthHandler : Inheritance (extends)
```

**Design Notes:**
- **Fluent Chaining (`setNext`):** `BaseHandler.setNext(next)` stores `this.next = next` and returns `next`, letting callers wire or reorder any pipeline via `head.setNext(stage2).setNext(stage3)`.
- **Single-Call Domino Flow:** The caller invokes `head.handleRequest(req)` only **once** per request; each passing handler internally calls `moveToNextHandler(req)` (`if (next != null) next.handleRequest(req);`), triggering downstream stages automatically like dominoes without `main` ever calling later handlers manually.
- **Short-Circuit Fail-Fast:** Any failing handler throws immediately (e.g., `SecurityException`) *before* calling `moveToNextHandler(req)`, so downstream handlers (and `RateLimitHandler` counters) are never touched.
- **Safe Chain Termination:** `BaseHandler.moveToNextHandler(req)` checks `if (next != null) next.handleRequest(req)` so reaching the end of the pipeline finishes cleanly with zero NPE.
- **Stateful Per-Client Tracking:** `RateLimitHandler` encapsulates `maxRequests` and `requestCounts` (`Map<String, Integer>`) inside its own class, keeping `ApiRequest` clean.
- **Zero-Edit OCP Extensibility:** Adding a new stage (e.g., `IpAllowlistHandler`) requires only extending `BaseHandler` and plugging it into `setNext(...)` — zero edits to existing handlers.

---

## 3. Live Example — Sample Java Code

**Verified Source:** [ChainOfResponsibilityDemo.java](./ChainOfResponsibilityDemo.java) *(compiled with `javac` & verified all 5 test cases with `java -ea`)*

**Core Wiring Snapshot:**
```java
abstract class BaseRequestHandler implements RequestHandler {
    private RequestHandler nextHandler;

    @Override
    public RequestHandler setNext(RequestHandler handler) {
        this.nextHandler = handler;
        return handler; // return next so fluent .setNext(...) links tail-to-tail
    }

    protected void moveToNextHandler(ApiRequest request) {
        if (this.nextHandler != null) this.nextHandler.resolveRequest(request);
    }
}

// Single-call domino pipeline wiring in main:
RequestHandler pipeline = new AuthHandler();
pipeline.setNext(new RateLimitHandler(2)).setNext(new RoleAuthHandler());
pipeline.resolveRequest(new ApiRequest("client-1", "/orders", "Bearer tok-1", UserRole.USER));
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Use Chain of Responsibility when a request must pass through **sequential checks or fallback levels** (`Auth → RateLimit → Role`, ATM notes, support escalation) where stages can be added, skipped, or reordered at runtime.
- **Design Trap:** Returning `this` instead of `next` in `setNext` (overwrites the head's `next` and drops middle stages!), forgetting `moveToNextHandler(req)` inside a passing handler, or omitting `if (nextHandler != null)` at the tail.
- **Vs. Confused Pattern:** **State (P15)** bakes transitions inside states for a long-lived lifecycle; **Chain of Responsibility (P14)** wires stages externally at runtime so one request cascades through a pipeline in a single call.
- **OCP Follow-Up:** Adding `IpAllowlistHandler` or `SchemaValidationHandler` means extending `BaseRequestHandler` and plugging it into `setNext(...)` — zero edits to existing handlers.
