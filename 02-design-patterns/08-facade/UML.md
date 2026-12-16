# P08 — Facade Pattern: Lesson & UML

> **Topic:** Structural Design Pattern — Facade *(Simplified Subsystem Orchestrator)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Structural Design Pattern *(provides one clean, high-level entry point over a complex multi-class subsystem so callers avoid wiring noisy internal steps)*

**Definition:** Provide a unified, simplified interface to a set of interfaces or classes in a subsystem, hiding orchestration order, cross-service coordination, and cleanup logic behind one cohesive method call.

> **Mental Model (How to Think):** In Facade, we **hide multi-class orchestration behind one thin entry point**. Instead of making every caller wire 3–4 subsystems in sequence (**Shape D**), `Facade` holds injected references to each subsystem (`HAS-A`), exposes one clean workflow + rollback method, and still leaves every subsystem directly callable on its own.

**When to use:**
- **When:** A common client task repeatedly orchestrates 3+ subsystems in a fixed sequence (with error handling or rollback) and callers are getting tightly coupled to internal subsystem details.
  - **Example:** A `HomeTheaterFacade.watchMovie()` method coordinating projector, amplifier, screen, and lights; a compiler facade hiding lexer, parser, and code generator; or a video-transcoder API wrapping audio, codec, and bitrate modules.
- **When NOT to use:** When you only need to translate **one** incompatible 3rd-party class into your interface (use **Adapter**), or when `Facade` starts absorbing business rules itself and becomes a bloated **God Object**.

### Standard GoF Facade UML

```mermaid
classDiagram
    class Client {
        +run() void
    }
    class Facade {
        -subA SubsystemA
        -subB SubsystemB
        -subC SubsystemC
        +executeWorkflow() void
    }
    class SubsystemA {
        +stepA() void
    }
    class SubsystemB {
        +stepB() void
    }
    class SubsystemC {
        +stepC() void
    }

    Client ..> Facade : Dependency (USES-A)
    Facade o-- SubsystemA : Aggregation (Weak HAS-A)
    Facade o-- SubsystemB : Aggregation (Weak HAS-A)
    Facade o-- SubsystemC : Aggregation (Weak HAS-A)
```

**Arrows in Standard Facade UML:**
- **`Client ╌╌> Facade` (Dependency — USES-A):** `Client` calls `Facade`'s high-level workflow method without importing or wiring subsystem classes.
- **`Facade ◇──> SubsystemA / B / C` (Aggregation — Weak HAS-A):** `Facade` receives independent subsystem instances via constructor injection and delegates steps to them in order.

**Core Participants:**
- **`Client`:** Caller code that invokes the high-level `Facade` workflow instead of coupling itself to every subsystem class.
- **`Facade`:** Holds injected references to `SubsystemA`, `SubsystemB`, `SubsystemC` (`Aggregation — Weak HAS-A`), orchestrates the exact call sequence, and handles cleanup/rollback if a step fails.
- **`SubsystemA` / `SubsystemB` / `SubsystemC`:** Focused, independent classes that own their own domain logic and have zero knowledge of `Facade`.

```java
class Projector { void on() { System.out.println("Projector ON"); } }           // [SubsystemA]
class SoundSystem { void setSurround() { System.out.println("Surround ON"); } }  // [SubsystemB]
class Lights { void dim(int pct) { System.out.println("Lights " + pct + "%"); } }// [SubsystemC]

class HomeTheaterFacade {                                                        // [Facade]
    private final Projector projector;                                           // Aggregation (Weak HAS-A) to [SubsystemA]
    private final SoundSystem sound;                                             // Aggregation (Weak HAS-A) to [SubsystemB]
    private final Lights lights;                                                 // Aggregation (Weak HAS-A) to [SubsystemC]
    HomeTheaterFacade(Projector p, SoundSystem s, Lights l) { projector = p; sound = s; lights = l; }
    void watchMovie() { lights.dim(15); projector.on(); sound.setSurround(); }
}

// Client usage (what happens behind the scenes):
HomeTheaterFacade theater = new HomeTheaterFacade(new Projector(), new SoundSystem(), new Lights());
theater.watchMovie();  // dims lights -> turns on projector -> sets surround sound in one call
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a 1-Click E-Commerce Order Checkout Orchestrator.**

Your e-commerce backend has four separate internal modules — inventory management, payment processing, shipping dispatch, and customer notifications. Requiring every API controller or batch caller to manually wire all four modules and undo partial work when a downstream step fails creates duplicated, fragile code. You need one clean orchestrator that coordinates a full 1-click checkout safely.

### Functional Requirements (FR)
1. **Four Independent Subsystems:**
   - **Inventory Module:** Supports reserving stock for a given item and quantity, and releasing previously reserved stock if checkout aborts.
   - **Payment Module:** Supports charging a customer for an amount and issuing a refund if a later step fails.
   - **Shipping Module:** Supports scheduling a shipment for an order and address, returning a tracking reference.
   - **Notification Module:** Supports sending an order confirmation message to the customer.
2. **One Unified Checkout Entry Operation:**
   - Expose a single high-level checkout operation accepting customer ID, item ID, quantity, order amount, and shipping address, returning a standardized checkout outcome (success/failure flag, order/tracking reference, and clear status message).
3. **Ordered Orchestration With Compensating Rollback:**
   - Execute the workflow in strict order: **Reserve Stock → Charge Payment → Schedule Shipping → Send Confirmation**.
   - **Rollback Rule 1:** If payment fails, immediately **release the reserved stock** and return a failed checkout outcome (never schedule shipping or send confirmation).
   - **Rollback Rule 2:** If shipping fails after payment succeeded, immediately **refund the payment AND release the reserved stock**, then return a failed checkout outcome (never send confirmation).
4. **Subsystems Stay Independently Usable & Injected:**
   - Inject all four subsystems into the orchestrator via constructor (never instantiate them internally with `new`), and keep every subsystem independently callable outside the orchestrator.

### Non-Functional Requirements (NFR)
1. **Thin Orchestrator (Zero God-Object Bloat):**
   - Keep stock math, payment rules, tracking generation, and message formatting inside their own subsystems — the orchestrator only coordinates steps and compensating rollbacks.
2. **Defensive Validation & Edge Cases:**
   - Reject `null` subsystem dependencies, `null`/blank customer ID, item ID, or shipping address, `quantity <= 0`, and non-positive/non-finite amounts (`<= 0`) with `IllegalArgumentException` before mutating any subsystem state.
3. **Pure OOP (Single-Threaded Focus):**
   - Plain in-memory subsystems with deterministic failure toggles/rules for testing rollback paths — no real database, HTTP calls, or multithreading needed.
4. **Scope:**
   - *In scope:* 4 independent subsystems, 1 orchestrator + standardized checkout outcome, and a `main` driver verifying: successful 1-click checkout, payment-failure rollback (stock restored), shipping-failure rollback (payment refunded + stock restored), and invalid-input guards.
   - *Out of scope:* Distributed sagas/queues, retries, database transactions, or concurrency locks.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class CheckoutResult {
        <<record>>
        +success() boolean
        +orderId() String
        +trackingId() String
        +message() String
    }
    class OrderCheckoutFacade {
        -inventory InventoryService
        -payment PaymentService
        -shipping ShippingService
        -notifications NotificationService
        +placeOrder(customerId String, itemId String, qty int, amount double, address String) CheckoutResult
    }
    class InventoryService {
        +reserve(itemId String, qty int) boolean
        +release(itemId String, qty int) void
    }
    class PaymentService {
        +charge(customerId String, amount double) String
        +refund(txnId String, amount double) void
    }
    class ShippingService {
        +scheduleShipment(orderId String, address String) String
    }
    class NotificationService {
        +sendOrderConfirmation(customerId String, orderId String, trackingId String) void
    }

    OrderCheckoutFacade ..> CheckoutResult : Dependency (USES-A)
    OrderCheckoutFacade o-- InventoryService : Aggregation (Weak HAS-A)
    OrderCheckoutFacade o-- PaymentService : Aggregation (Weak HAS-A)
    OrderCheckoutFacade o-- ShippingService : Aggregation (Weak HAS-A)
    OrderCheckoutFacade o-- NotificationService : Aggregation (Weak HAS-A)
```

**Design Notes:**
- **Thin Orchestrator (`OrderCheckoutFacade`):** Coordinates only the 4-step sequence (`Reserve -> Charge -> Ship -> Notify`) and compensating rollbacks; all domain state stays inside the 4 subsystems.
- **Compensating Rollbacks:** Payment failure immediately releases reserved stock (`inventory.release`); shipping failure refunds the payment (`payment.refund`) AND releases reserved stock.
- **Constructor Injection (`Aggregation — Weak HAS-A`):** All four subsystems are injected into `OrderCheckoutFacade` rather than instantiated with `new`, keeping them testable and independently callable.
- **Pre-Mutation Validation:** Input checks (`null`/blank IDs, `qty <= 0`, `amount <= 0`) fail fast with `IllegalArgumentException` before mutating any subsystem.

---

## 3. Live Example — Sample Java Code

**Verified Source:** [FacadeDemo.java](./FacadeDemo.java) *(compiled with `javac` & verified all assertions with `java -ea`)*

**Core Wiring Snapshot:**
```java
public CheckoutResult placeOrder(String customerId, String itemId, int qty, double amount, String address) {
    String orderId = "ORD-" + orderSeq.incrementAndGet();
    if (!inventory.reserve(itemId, qty))
        return new CheckoutResult(false, orderId, "", "Out of stock for item: " + itemId);

    String txnId = payment.charge(customerId, amount);
    if (txnId == null) {
        inventory.release(itemId, qty); // Rollback step 1
        return new CheckoutResult(false, orderId, "", "Payment declined; stock released");
    }
    String trackingId = shipping.scheduleShipment(orderId, address);
    if (trackingId == null) {
        payment.refund(txnId, amount);  // Rollback step 2
        inventory.release(itemId, qty); // Rollback step 1
        return new CheckoutResult(false, orderId, "", "Shipping unavailable; payment refunded and stock released");
    }
    notifications.sendOrderConfirmation(customerId, orderId, trackingId);
    return new CheckoutResult(true, orderId, trackingId, "Order placed successfully");
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Use Facade (`Shape D`) when callers repeatedly orchestrate 3+ subsystems in sequence (with cleanup/rollback) and shouldn't couple to every internal service.
- **Design Trap:** Letting the Facade absorb domain logic and turn into a **God Object**, hard-coding `new Subsystem()` inside instead of constructor injection, or forgetting compensating rollbacks when a downstream step fails.
- **Vs. Confused Pattern:** **Adapter** translates **1** incompatible class to fit an existing `Target` interface; **Facade** creates a **new, simpler** entry point over **many** collaborating subsystems.
- **OCP Follow-Up:** Backing each subsystem with an interface (e.g., `PaymentGateway`, `NotificationChannel`) lets you swap Stripe/Razorpay or Email/SMS implementations with zero edits to `OrderCheckoutFacade`.
