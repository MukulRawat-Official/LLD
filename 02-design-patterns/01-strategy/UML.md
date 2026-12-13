# P01 — Strategy Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Strategy  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision PDF` (Done ✅)

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(controls how objects delegate behavior/algorithms at runtime)*

**Definition:** Encapsulate a family of interchangeable algorithms behind a common interface and compose them into a `Context`, so the algorithm can vary and swap at runtime independently of the client that uses it.

> **Mental Model (How to Think):** In Strategy, we focus on **swapping behavior at runtime**. We put each interchangeable behavior behind one `interface` (and its concrete classes), hold that `interface` as a **field** inside a `Context` class (`HAS-A` Aggregation), and let the caller switch behaviors anytime via constructor or setter (`void`) without ever editing `Context`.

**Core Participants:**
- **`Strategy` (`interface`):** Defines the common contract for all interchangeable algorithms.
- **`ConcreteStrategyA / B`:** Implements a specific algorithm variant.
- **`Context`:** Holds a `Strategy` reference (`has-a` composition), delegates execution to it, and supports runtime swapping via constructor or setter.

**When to use:**
- You have multiple variants of a behavior/algorithm (pricing, payment, sorting, routing) and want to swap them at runtime.
- You want to eliminate `if-else` / `switch` chains that select behavior based on type flags.
- You want adding a new behavior variant to require **zero changes** to the `Context`.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility):** *One class, one reason to change* — each algorithm lives in its own class instead of one giant `Context`.
- **OCP (Open/Closed):** *Open for extension, closed for modification* — add a new strategy class without editing `Context`.
- **DIP (Dependency Inversion):** *Depend on abstractions, not concretions* — `Context` depends on the `Strategy` interface, not concrete classes.

```mermaid
classDiagram
    class Context {
        -Strategy strategy
        +Context(Strategy strategy)
        +setStrategy(Strategy strategy) void
        +execute() void
    }
    class Strategy {
        <<interface>>
        +execute() void
    }
    class ConcreteStrategyA {
        +execute() void
    }
    class ConcreteStrategyB {
        +execute() void
    }

    Context o-- Strategy : Aggregation (weak has-a)
    Strategy <|.. ConcreteStrategyA : Realization (implements)
    Strategy <|.. ConcreteStrategyB : Realization (implements)
```

**Reading the Arrows:**
- **`Context ◇── Strategy` (Aggregation, weak `has-a`):** `Context` holds a `Strategy` passed in via constructor/setter; the strategy object can exist independently (unlike Composition `◆──`, where the child dies with the parent).
- **`Strategy ◁╌╌ ConcreteStrategyA / B` (Realization, `implements`):** Concrete classes implement the `Strategy` interface (unlike Inheritance `◁──` / `extends`).

```java
interface RouteStrategy {                          // [Strategy]
    void buildRoute(String from, String to);
}
class FastestRoute implements RouteStrategy {      // [ConcreteStrategyA] - implements Strategy (Realization)
    public void buildRoute(String from, String to) { System.out.println("Highway route"); }
}
class Navigator {                                  // [Context]
    private RouteStrategy strategy;                // Aggregation (weak has-a) to [Strategy]
    Navigator(RouteStrategy s) { this.strategy = s; }
    void setStrategy(RouteStrategy s) { this.strategy = s; }
    void navigate(String from, String to) { strategy.buildRoute(from, to); }
}

// Client usage (what happens behind the scenes):
Navigator nav = new Navigator(new FastestRoute()); // injects [ConcreteStrategyA]
nav.navigate("Delhi", "Agra");                     // delegates -> FastestRoute.buildRoute() -> "Highway route"
nav.setStrategy((a, b) -> System.out.println("Scenic route")); // swaps strategy at runtime (zero edits to Navigator)
nav.navigate("Delhi", "Agra");                     // SAME call -> prints "Scenic route"
```

---

## 1. Live Example — Problem Statement & Requirements

**Design an E-Commerce Checkout Payment System.**

An e-commerce application has a checkout flow where a customer pays a given `amount` for an order using one of several supported payment methods, and may switch methods during checkout.

### Functional Requirements (FR)
1. **Multiple Payment Methods (v1):**
   - **UPI:** Pays using a UPI ID (e.g., `mukul@upi`).
   - **Credit Card:** Pays using a card number and cardholder name. Any printed/logged output must **mask** the card number (display only the last 4 digits).
   - **Wallet:** Maintains a wallet ID and an in-memory balance. Paying deducts from the balance; if `balance < amount`, payment must fail cleanly without deducting.
2. **Runtime Switching:** During checkout, the customer must be able to **switch** their payment method dynamically (for example: Wallet fails due to insufficient balance → switch to UPI) without recreating the checkout flow.
3. **Validation:** Reject invalid payment amounts (`<= 0`) and missing/invalid payment details or null payment methods.

### Non-Functional Requirements (NFR)
1. **Open/Closed Principle (Extensibility):** Adding a new payment method tomorrow (e.g., NetBanking, Crypto, BNPL) must require **zero edits** to the checkout flow.
2. **No `if-else` / `switch` Sprawl:** Checkout must not branch on payment type strings or enums to decide how to execute a payment.
3. **Fail-Fast & Clean Errors:** Invalid inputs or insufficient funds must fail explicitly with meaningful exceptions (no silent failures or null pointer errors).
4. **Scope:**
   - *In scope:* Clean OO design, in-memory wallet balance state, console receipt output.
   - *Out of scope:* External payment gateway HTTP calls, database persistence, retries, concurrency.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class CheckoutService {
        -PaymentStrategy paymentStrategy
        +CheckoutService(PaymentStrategy strategy)
        +setPaymentStrategy(PaymentStrategy strategy) void
        +checkout(double amount) void
    }
    class PaymentStrategy {
        <<interface>>
        +pay(double amount) void
    }
    class UpiPayment {
        -String upiId
        +UpiPayment(String upiId)
        +pay(double amount) void
    }
    class CreditCardPayment {
        -String cardNumber
        -String cardHolder
        +CreditCardPayment(String cardNumber, String cardHolder)
        -maskCardNumber() String
        +pay(double amount) void
    }
    class WalletPayment {
        -String walletId
        -double balance
        +WalletPayment(String walletId, double initialBalance)
        +getBalance() double
        +pay(double amount) void
    }

    CheckoutService o-- PaymentStrategy : Aggregation (weak has-a)
    PaymentStrategy <|.. UpiPayment : Realization (implements)
    PaymentStrategy <|.. CreditCardPayment : Realization (implements)
    PaymentStrategy <|.. WalletPayment : Realization (implements)
```

**Design Choices Locked In:**
- **ISP & Tell-Don't-Ask:** `PaymentStrategy` defines only `+ pay(amount: double): void`; `getBalance()` stays strictly inside `WalletPayment`.
- **Fail-Fast Validation:** Constructors validate their own fields (`private final` where immutable); `setPaymentStrategy(...)` returns `void` and rejects `null`; `WalletPayment.pay(...)` throws `IllegalStateException` if `balance < amount` without deducting.
- **Encapsulation:** `CreditCardPayment` hides masking behind `- maskCardNumber(): String` so only the last 4 digits are ever exposed.

---

## 3. Live Example — Sample Java Code

- **Full Verified Implementation:** [`Strategy.java`](./Strategy.java) *(compiled & tested with `javac` + `java -ea Strategy`)*

**Core Wiring Snapshot (Quick Revision):**
```java
interface PaymentStrategy { void pay(double amount); }

class CheckoutService {
    private PaymentStrategy strategy;
    CheckoutService(PaymentStrategy s) { setPaymentStrategy(s); }
    public void setPaymentStrategy(PaymentStrategy s) {
        if (s == null) throw new IllegalArgumentException("Strategy cannot be null");
        this.strategy = s;
    }
    public void checkout(double amount) { strategy.pay(amount); }
}

// Runtime switching & fallback in main():
CheckoutService checkout = new CheckoutService(new UpiPayment("Mukul@upi"));
checkout.setPaymentStrategy(new WalletPayment("123456789012", 10000));
try { checkout.checkout(1e8); }
catch (IllegalStateException e) { checkout.setPaymentStrategy(creditCard); checkout.checkout(1e8); }
```

---

## 4. Revision Takeaways

> *General Java & Machine Coding habits learned here live in [`Java & Machine Coding Handbook`](../00-prerequisites/java-lld-handbook/README.md).*

1. **Core Trigger:** Use Strategy whenever a `Context` must swap interchangeable behaviors at runtime without `if/else` or `switch` sprawl.
2. **ISP & Tell-Don't-Ask:** Never put `getBalance()` on `PaymentStrategy` (UPI/Card don't expose raw balances — ISP); `CheckoutService` simply tells `strategy.pay(amount)` and lets `WalletPayment` validate & deduct internally (Tell, Don't Ask).
3. **Strategy vs. State:** In **Strategy**, the *client* chooses/swaps behavior from outside (`setPaymentStrategy`); in **State**, the object transitions its own state internally based on lifecycle events.
4. **OCP Follow-Up (`CryptoPayment`):** Adding `CryptoPayment` (wallet address + 2% network fee) requires **0 edits** to `CheckoutService`, `PaymentStrategy`, or existing classes — just add one new `implements PaymentStrategy` class.
