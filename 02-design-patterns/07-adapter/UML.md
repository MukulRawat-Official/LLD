# P07 — Adapter Pattern: Lesson & UML

> **Topic:** Structural Design Pattern — Adapter *(Incompatible Interface Translation)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Structural Design Pattern *(converts the interface of an existing or third-party class into another interface clients expect so incompatible classes can work together)*

**Definition:** Wrap an incompatible class (`Adaptee`) inside a translator (`Adapter`) that implements the interface expected by callers (`Target`), enabling seamless collaboration without modifying either the client or the external class.

> **Mental Model (How to Think):** In Adapter, we **translate an incompatible 3rd-party or legacy class without editing it**. `Client` talks only to `Target`, while `Adapter` implements `Target` (`IS-A`), holds the unmodifiable `Adaptee` (`HAS-A` — **Shape A**), and converts method names, arguments, units, and responses/errors cleanly.

| Variant | How `Adapter` Connects to `Adaptee` | Trade-off & Interview Choice |
| :--- | :--- | :--- |
| **1. Object Adapter (Recommended in Java)** | `Adapter` implements `Target` and holds an injected `Adaptee` reference (**Shape A**) | Works with `final` classes, interfaces, and subclasses; avoids Java's single-inheritance limit |
| **2. Class Adapter (Inheritance)** | `Adapter` implements `Target` and `extends Adaptee` | Tightly coupled to one concrete class; impossible if `Adaptee` is `final` or `Target` is an abstract class |

**When to use:**
- **When:** You need to integrate a third-party SDK, legacy module, or external library whose method names, units, or return types do not match your domain contract and you cannot (or should not) edit its source code.
  - **Example:** Adapting a legacy Fahrenheit hardware sensor to a Celsius thermometer interface, converting an XML vendor feed into your internal JSON parser contract, or wrapping an external cloud storage SDK behind your app's file-store interface.
- **When NOT to use:** You own both sides and can cleanly refactor them to share an interface directly, or when you want to simplify a multi-class subsystem into one high-level entry point (use **Facade** instead).

### Standard GoF Object Adapter UML

```mermaid
classDiagram
    class Client {
        +execute() void
    }
    class Target {
        <<interface>>
        +request() void
    }
    class Adapter {
        -adaptee Adaptee
        +Adapter(a Adaptee)
        +request() void
    }
    class Adaptee {
        +specificRequest() void
    }

    Client ..> Target : Dependency (USES-A)
    Target <|.. Adapter : Realization (implements)
    Adapter o-- Adaptee : Aggregation (Weak HAS-A)
```

**Arrows in Standard Object Adapter UML:**
- **`Client ╌╌> Target` (Dependency — USES-A):** `Client` calls `Target` operations without knowing which concrete `Adapter` or `Adaptee` runs underneath.
- **`Target ◁╌╌ Adapter` (Realization — IS-A / implements):** `Adapter` fulfills the `Target` contract so callers can treat it polymorphically.
- **`Adapter ◇──> Adaptee` (Aggregation — Weak HAS-A):** `Adapter` receives and holds an `Adaptee` instance via constructor injection and delegates translated calls to it.

**Core Participants:**
- **`Client`:** Caller code that depends solely on the `Target` abstraction and never imports `Adaptee`.
- **`Target` (`<<interface>>`):** The clean internal contract your application defines and expects.
- **`Adaptee`:** An existing, legacy, or third-party class with useful behavior but an incompatible method signature, parameter order, or return format.
- **`Adapter`:** Implements `Target` (`IS-A`), holds a reference to `Adaptee` (`Aggregation — Weak HAS-A`), and translates every incoming request/response between them.

```java
interface CelsiusThermometer { double readCelsius(); }               // [Target]

final class LegacyFahrenheitSensor {                                 // [Adaptee] (unmodifiable / final)
    public double getTempFahrenheit() { return 98.6; }
}
class FahrenheitAdapter implements CelsiusThermometer {              // [Adapter] implements [Target]
    private final LegacyFahrenheitSensor sensor;                     // Aggregation (Weak HAS-A) to [Adaptee]
    FahrenheitAdapter(LegacyFahrenheitSensor s) { this.sensor = s; }
    public double readCelsius() { return (sensor.getTempFahrenheit() - 32.0) * 5.0 / 9.0; }
}

// Client usage (what happens behind the scenes):
CelsiusThermometer meter = new FahrenheitAdapter(new LegacyFahrenheitSensor());
meter.readCelsius();   // calls sensor.getTempFahrenheit() (98.6) -> converts & returns 37.0
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Pluggable Payment Integration Layer for Incompatible 3rd-Party Payment SDKs.**

Your application processes customer order charges and refunds during checkout. You want your checkout layer to talk to one clean internal payment abstraction, while integrating two distinct third-party payment SDKs whose source code you cannot modify and whose method names, parameter formats, amount units, and response/error conventions do not match your system.

### Functional Requirements (FR)
1. **Unified Internal Payment Contract:**
   - Define one clean internal payment abstraction supporting two operations:
     - **Charge an order:** Accepts an order reference, a decimal amount (major currency units like `149.50`), and a currency code, and returns a standardized internal outcome (success/failure status, standardized transaction reference, and human-readable message).
     - **Issue a refund:** Accepts a previous transaction reference and a decimal refund amount, and returns the same standardized internal outcome.
2. **Two Incompatible External SDKs (Unmodifiable):**
   - Simulate two distinct third-party SDK classes whose signatures cannot be changed to implement your internal contract:
     - **Vendor A (International Card-Style SDK):** Exposes its own distinct method names for charging and refunding, expects amounts in **integer minor units** (cents/paise, e.g., `149.50` → `14950`), and returns a raw receipt/token string on success (or throws a vendor exception when a transaction is declined/invalid).
     - **Vendor B (Regional / Legacy SDK):** Exposes different method names and parameter ordering (e.g., currency before amount or combined metadata), returns a raw numeric status code (`200` = success, non-`200` = failure) alongside a vendor reference ID, and exposes a separate refund method with its own parameter style.
3. **Adapter Translation Layer (Zero Vendor Leakage):**
   - Provide a dedicated adapter for each external SDK that translates method calls, decimal-to-minor-unit conversion, parameter ordering, and vendor-specific return values or exceptions into your standardized internal outcome.
   - Checkout caller code must hold **zero** references to either external SDK type.
4. **Zero-Edit Extensibility:**
   - Adding a third payment vendor later must require **zero edits** to the checkout caller or existing adapters.

### Non-Functional Requirements (NFR)
1. **Object Adapter Over Inheritance:**
   - Inject each external SDK into its adapter via constructor composition/aggregation (`HAS-A`), never inheritance (`extends`).
   - Mark the simulated external SDK classes `final` to demonstrate why Object Adapter succeeds where Class Adapter is impossible.
2. **Defensive Validation & Precision Guards:**
   - Reject `null` SDK references, `null`/blank order or transaction IDs, `null`/blank currency codes, and non-positive amounts (`<= 0`) with `IllegalArgumentException`.
   - Avoid floating-point truncation bugs when converting decimal amounts to integer minor units (e.g., `19.99 * 100` must convert cleanly to `1999`, not `1998`).
   - Catch or inspect vendor declines (vendor exceptions or non-`200` status codes) inside the adapter and translate them cleanly into a failed standardized internal outcome rather than leaking raw vendor exceptions to callers.
3. **Pure OOP (Single-Threaded Focus):**
   - Keep external SDKs as plain in-memory simulated classes — no real HTTP calls, JSON serialization libraries, or multithreading needed.
4. **Scope:**
   - *In scope:* Internal payment contract + standardized outcome, 2 `final` incompatible simulated SDKs, 2 Object Adapters, a polymorphic checkout caller, and a `main` driver verifying: successful charge and refund across both vendors, a minor-unit precision edge case (such as `19.99`), vendor decline/failure translation, and invalid-input guards.
   - *Out of scope:* Live REST API calls, webhooks, retries, idempotency stores, or persistence.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class CheckoutService {
        -gateway PaymentGateway
        +payOrder(orderId String, amount double, currency String) PaymentResult
        +refundOrder(transactionId String, amount double) PaymentResult
    }
    class PaymentGateway {
        <<interface>>
        +charge(orderId String, amount double, currency String) PaymentResult
        +refund(transactionId String, amount double) PaymentResult
    }
    class PaymentResult {
        <<record>>
        +success() boolean
        +transactionId() String
        +message() String
    }
    class StripePaymentAdapter {
        -sdk StripeSdk
        +charge(orderId String, amount double, currency String) PaymentResult
        +refund(transactionId String, amount double) PaymentResult
    }
    class RazorpayPaymentAdapter {
        -sdk RazorpaySdk
        +charge(orderId String, amount double, currency String) PaymentResult
        +refund(transactionId String, amount double) PaymentResult
    }
    class StripeSdk {
        <<final>>
        +createCharge(amountInMinorUnits long, currencyCode String, reference String) String
        +createRefund(stripeToken String, amountInMinorUnits long) String
    }
    class RazorpaySdk {
        <<final>>
        +capturePayment(currency String, orderRef String, amount double) RazorpayResponse
        +reversePayment(amount double, refId String) RazorpayResponse
    }

    CheckoutService o-- PaymentGateway : Aggregation (Weak HAS-A)
    CheckoutService ..> PaymentResult : Dependency (USES-A)
    PaymentGateway <|.. StripePaymentAdapter : Realization (implements)
    PaymentGateway <|.. RazorpayPaymentAdapter : Realization (implements)
    StripePaymentAdapter o-- StripeSdk : Aggregation (Weak HAS-A)
    RazorpayPaymentAdapter o-- RazorpaySdk : Aggregation (Weak HAS-A)
```

**Design Notes:**
- **Object Adapter With `final` SDKs:** `StripeSdk` and `RazorpaySdk` are marked `final` and injected into their respective adapters (`HAS-A`), proving Object Adapter works where Class Adapter (`extends`) cannot.
- **Minor-Unit Precision (`BigDecimal`):** Converting decimal amounts via `BigDecimal.valueOf(amount).multiply(BigDecimal.valueOf(100))` prevents `(long) (19.99 * 100)` floating-point truncation bugs (`1998`).
- **Vendor Error Translation:** `StripePaymentAdapter` catches `StripeDeclinedException` and `RazorpayPaymentAdapter` inspects non-`200` status codes, returning a uniform `PaymentResult(false, "", ...)` without leaking vendor internals.
- **Zero Vendor Leakage in `CheckoutService`:** `CheckoutService` depends strictly on `PaymentGateway` and `PaymentResult` — adding a 3rd vendor requires zero edits to checkout or existing adapters.

---

## 3. Live Example — Sample Java Code

**Verified Source:** [AdapterDemo.java](./AdapterDemo.java) *(compiled with `javac` & verified all assertions with `java -ea`)*

**Core Wiring Snapshot:**
```java
class StripePaymentAdapter implements PaymentGateway {
    private final StripeSdk sdk;

    StripePaymentAdapter(StripeSdk sdk) {
        if (sdk == null) throw new IllegalArgumentException("StripeSdk must not be null");
        this.sdk = sdk;
    }

    public PaymentResult charge(String orderId, double amount, String currency) {
        long minorUnits = PaymentValidation.toMinorUnits(amount); // BigDecimal * 100 -> 1999 for 19.99
        try {
            String token = sdk.createCharge(minorUnits, currency, orderId);
            return new PaymentResult(true, token, "Stripe charge succeeded");
        } catch (StripeDeclinedException ex) {
            return new PaymentResult(false, "", "Stripe declined: " + ex.getMessage());
        }
    }
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Use Object Adapter (`Shape A`: `Target ◁╌╌ Adapter ◇──> Adaptee`) when wrapping an unmodifiable 3rd-party SDK or legacy class whose method names, parameter order, units, or return/error formats do not match your domain contract.
- **Design Trap:** Using `(int) (amount * 100)` (floating-point truncation turns `19.99` into `1998` — always use `BigDecimal` or `Math.round`) or letting raw vendor exceptions / status codes leak out of the adapter into `CheckoutService`.
- **Vs. Confused Pattern:** **Adapter** *translates* an incompatible interface into `Target`; **Decorator** keeps the *same* interface to stack behavior; **Proxy** keeps the *same* interface to control access/caching; **Facade** *simplifies* a multi-class subsystem into one clean entry point.
- **OCP Follow-Up:** Integrating a 3rd vendor (e.g., PayPal or PhonePe) means adding one new `PaymentGateway` adapter class with zero edits to `CheckoutService` or existing adapters.
