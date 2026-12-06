# P01 — Strategy Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Strategy  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` (Active) → `4. Revision PDF`

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(controls how objects delegate behavior/algorithms at runtime)*

**Definition:** Encapsulate a family of interchangeable algorithms behind a common interface and compose them into a `Context`, so the algorithm can vary and swap at runtime independently of the client that uses it.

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
- **`o--` Aggregation (Weak `has-a`):** `Context` holds a `Strategy` passed in via constructor/setter; the strategy object can exist independently (unlike Composition `*--` / strong `has-a`, where the child dies with the parent).
- **`<|..` Realization (`implements`):** Dashed line + hollow triangle means a class **implements an interface** (unlike Inheritance `<|--` / `extends`, which uses a **solid** line + hollow triangle).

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

_Pending — awaiting your Java implementation in `02-design-patterns/01-strategy/`._

---

## 4. Revision Takeaways

_Pending — key LLD takeaways & trade-offs added after code review._
