# P15 — State Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — State *(Object-Oriented Finite State Machine)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(lets an object change its behavior dynamically whenever its internal state changes, appearing as if the object changed its class)*

**Definition:** Allow an object to alter its behavior when its internal state changes by delegating state-specific logic and transitions to separate objects representing each state, so the context appears to change its class at runtime.

> **Mental Model (How to Think):** Think of an **object-oriented Finite State Machine (FSM)**. Instead of one giant class checking `if (status == A) ... else if (status == B) ...` inside every action method, the `Context` holds one current `State` specialist and forwards every action to it — each `ConcreteState` knows only its own allowed actions, illegal-action guards, and which `State` to transition the `Context` into next.

| Transition Style | Who Picks Next State? | Pros & Cons | Best When |
| :--- | :--- | :--- | :--- |
| **State-Driven Transitions** *(Classic GoF)* | Concrete `State` calls `ctx.changeState(next)` | Decentralized & OCP-friendly; states couple lightly to sibling state classes | Transition rules naturally belong to each stage (e.g., workflows, machines) |
| **Context-Driven Transitions** | `Context` reads return value or transition table | Zero coupling between concrete state classes; easy to share stateless state instances | Transitions are uniform or shared across multiple workflows |

*Note:* If concrete state classes hold **no per-instance mutable fields**, they can be shared safely as stateless singletons/constants (or instantiated freshly per transition when clarity matters).

**Core Participants:**
- **`Context`:** Maintains a reference to the current `State` (`Aggregation — Weak HAS-A`), delegates incoming client requests to it, and exposes a controlled transition method (`changeState(State)`) so states can swap the active stage.
- **`State` (`<<interface>>`):** Declares the common action contract shared by all concrete lifecycle stages (`handle(Context)` or domain action methods).
- **`ConcreteStateA` / `ConcreteStateB`:** Implement `State` to encode stage-specific behavior, reject invalid actions for that stage, and trigger valid transitions on the `Context`.

**When to use:**
- **When:** An entity moves through distinct lifecycle stages where **the same action behaves differently (or becomes illegal)** depending on the current stage, and `if/else` or `switch` statements over a status enum are duplicated across multiple methods.
  - **Example:** Vending machines (`Idle -> HasMoney -> Dispensing`), e-commerce order lifecycles, document review pipelines (`Draft -> Moderation -> Published`), ATM card/PIN sessions, and network connection states.
- **When NOT to use:** An entity has only 2–3 simple status flags with trivial behavior, or transitions rarely carry distinct logic — a plain `enum` is cleaner and avoids extra classes.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility Principle — *One class, one reason to change*):** Each `ConcreteState` owns the rules and transitions of one lifecycle stage instead of stuffing every stage's logic into `Context`.
- **OCP (Open/Closed Principle — *Open for extension, closed for modification*):** Adding a new stage means creating a new `ConcreteState` implementation rather than editing `switch` blocks across every method in `Context`.
- **DIP (Dependency Inversion Principle — *Depend on abstractions, not concretions*):** `Context` talks only to the `State` interface, never hardcoding concrete stage logic inside its action methods.

### Standard GoF State UML

```mermaid
classDiagram
    class Context {
        -currentState State
        +request() void
        +changeState(s State) void
    }
    class State {
        <<interface>>
        +handle(ctx Context) void
    }
    class ConcreteStateA {
        +handle(ctx Context) void
    }
    class ConcreteStateB {
        +handle(ctx Context) void
    }

    Context o-- State : Aggregation (Weak HAS-A)
    State <|.. ConcreteStateA : Realization (implements)
    State <|.. ConcreteStateB : Realization (implements)
    ConcreteStateA ..> Context : Dependency (USES-A)
    ConcreteStateB ..> Context : Dependency (USES-A)
```

**Arrows in Standard State UML:**
- **`Context ◇── State` (Aggregation — Weak HAS-A):** `Context` holds a swappable `currentState` reference and delegates client requests to it.
- **`State ◁╌╌ ConcreteStateA / ConcreteStateB` (Realization — IS-A / implements):** Each concrete stage implements the shared `State` contract so `Context` can swap them polymorphically.
- **`ConcreteStateA / ConcreteStateB ╌╌> Context` (Dependency — USES-A):** Each state receives `Context` in `handle(ctx)` so it can read context data or call `ctx.changeState(nextState)` to advance the lifecycle.

```java
interface PlayerState { void pressPlay(AudioPlayer p); }           // [State]

class AudioPlayer {                                                 // [Context]
    private PlayerState state = new PausedState();                  // Aggregation (Weak HAS-A) to [State]
    void setState(PlayerState next) { this.state = next; }
    void pressPlay()                { state.pressPlay(this); }      // delegates to current [State]
}
class PausedState implements PlayerState {                          // [ConcreteStateA] implements [State]
    public void pressPlay(AudioPlayer p) {                          // Dependency (USES-A) to transition [Context]
        System.out.println("Resuming music...");
        p.setState(new PlayingState());
    }
}
class PlayingState implements PlayerState {                         // [ConcreteStateB] implements [State]
    public void pressPlay(AudioPlayer p) {
        System.out.println("Pausing music...");
        p.setState(new PausedState());
    }
}

// Client usage (what happens behind the scenes):
AudioPlayer player = new AudioPlayer(); // starts with state = PausedState
player.pressPlay();                     // -> PausedState.pressPlay(player)  -> "Resuming music..." & swaps to PlayingState
player.pressPlay();                     // SAME call -> PlayingState.pressPlay(player) -> "Pausing music..." & swaps to PausedState
```

---

## 1. Live Example — Problem Statement & Requirements

**Design an E-Commerce Order Lifecycle Manager.**

An online shopping platform tracks every customer order from initial placement through payment, shipping, delivery, or cancellation. Callers can trigger order operations at any moment, and the system must strictly enforce which operations are valid in each stage while transitioning cleanly to the next stage without scattered conditionals.

### Functional Requirements (FR)
1. **Five Lifecycle Stages:**
   - Every new order starts in **Placed (Unpaid)** and can move through **Paid**, **Shipped**, **Delivered**, and **Cancelled**.
2. **Supported Operations:**
   - A caller can attempt four lifecycle actions on an order at any time: **Pay**, **Ship**, **Deliver**, and **Cancel**.
   - A caller can also inspect the order's **current stage label** (for receipts, tracking, and logging).
3. **Stage-Specific Transition Rules:**
   - **Placed (Unpaid):** **Pay** succeeds and moves to *Paid*; **Cancel** succeeds and moves to *Cancelled*; **Ship** and **Deliver** must be rejected (cannot ship or deliver an unpaid order).
   - **Paid:** **Ship** succeeds and moves to *Shipped*; **Cancel** succeeds, records/prints a refund notice, and moves to *Cancelled*; **Pay** again or **Deliver** before shipping must be rejected.
   - **Shipped:** **Deliver** succeeds and moves to *Delivered*; **Pay**, **Ship** again, or **Cancel** (already in transit) must be rejected.
   - **Delivered** & **Cancelled:** Terminal stages — **all four actions** (**Pay**, **Ship**, **Deliver**, **Cancel**) must be rejected.
4. **Extensibility:**
   - Adding a new intermediate stage in the future (such as *Packed* between *Paid* and *Shipped*, or *Returned* after *Delivered*) should fit cleanly without maintaining giant conditional branches inside every order operation.

### Non-Functional Requirements (NFR)
1. **No Conditional Soup:**
   - Avoid scattering `if/else` or `switch` blocks over a status flag/enum inside every action method of the order.
2. **Fail-Fast Illegal Transitions & Encapsulation:**
   - Invalid actions must fail loudly with a clear runtime exception (e.g., `IllegalStateException` naming the current stage and attempted action) rather than silently doing nothing.
   - External callers must **not** be able to force an arbitrary stage jump (e.g., skipping directly from *Placed* to *Delivered*).
3. **Pure OOP (Single-Threaded Focus):**
   - Focus cleanly on state abstraction, delegation, controlled transitions, and clean encapsulation — no database, UI, payment gateway, or multithreading needed.
4. **Scope:**
   - *In scope:* Order lifecycle abstraction, 5 stages, fail-fast illegal-transition guards, and a `main` driver verifying the full happy path (`Placed -> Paid -> Shipped -> Delivered`), both valid cancellation paths (before and after payment), and illegal transitions (shipping unpaid, cancelling after shipping, acting on terminal stages).
   - *Out of scope:* Payment gateway SDKs, inventory reservation, order item line-items, persistence, or concurrency.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class Order {
        -id String
        -state OrderState
        +Order(id String)
        ~setState(next OrderState) void
        +pay() void
        +ship() void
        +deliver() void
        +cancel() void
        +getId() String
        +getStatus() String
    }
    class OrderState {
        <<interface>>
        +getName() String
        +pay(order Order) void
        +ship(order Order) void
        +deliver(order Order) void
        +cancel(order Order) void
    }
    class PlacedState {
        +getName() String
        +pay(order Order) void
        +cancel(order Order) void
    }
    class PaidState {
        +getName() String
        +ship(order Order) void
        +cancel(order Order) void
    }
    class ShippedState {
        +getName() String
        +deliver(order Order) void
    }
    class DeliveredState {
        +getName() String
    }
    class CancelledState {
        +getName() String
    }

    Order o-- OrderState : Aggregation (Weak HAS-A)
    OrderState ..> Order : Dependency (USES-A)
    OrderState <|.. PlacedState : Realization (implements)
    OrderState <|.. PaidState : Realization (implements)
    OrderState <|.. ShippedState : Realization (implements)
    OrderState <|.. DeliveredState : Realization (implements)
    OrderState <|.. CancelledState : Realization (implements)
```

### Locked Design Notes
- **Domain Actions on Both `Order` & `OrderState`:** `pay()`, `ship()`, `deliver()`, and `cancel()` live on both `Order` and `OrderState` so each concrete stage allows only valid transitions and rejects illegal actions without `if/else` or `switch`.
- **Fail-Fast Default Methods (Zero Boilerplate):** `OrderState` provides `default` implementations for all 4 actions throwing `IllegalStateException("Cannot <action> order in " + getName() + " state")`, so each concrete state overrides only its 1–2 legal actions (and terminal states `DeliveredState` / `CancelledState` override only `getName()`).
- **Encapsulated Lifecycle:** `Order(String id)` always initializes in `PlacedState` (validating a non-null/blank `id`), and `~ setState(OrderState next)` is package-private with a `null` guard so external callers cannot force arbitrary stage jumps.
- **Clean Dependency Direction:** `Order ◇──> OrderState` (Aggregation — field) and `OrderState ╌╌> Order` (Dependency — method parameter).

---

## 3. Live Example — Sample Java Code

- **Verified Source:** [StateDemo.java](./StateDemo.java) *(compiles cleanly with `javac -d runs StateDemo.java` and passes `java -ea -cp runs StateDemo`)*

### Core Wiring Snapshot
```java
class Order {
    private OrderState state = new PlacedState();          // Aggregation (Weak HAS-A)
    void setState(OrderState next) {
        if (next == null) throw new IllegalArgumentException("State cannot be null");
        this.state = next;
    }
    public void pay() { this.state.pay(this); }            // delegates to active state
}
interface OrderState {
    String getName();
    default void pay(Order s)  { throw new IllegalStateException("Cannot pay in " + getName()); }
    default void ship(Order s) { throw new IllegalStateException("Cannot ship in " + getName()); }
}
class PlacedState implements OrderState {
    public String getName() { return OrderStages.PLACED.toString(); }
    public void pay(Order s) { s.setState(new PaidState()); } // Dependency (USES-A) transition
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** An entity moves across lifecycle stages (`PLACED -> PAID -> SHIPPED -> DELIVERED`) where the same action (`pay()`, `cancel()`) behaves differently or becomes illegal per stage, eliminating duplicated `if/else` or `switch` blocks.
- **Pattern-Specific Design Trap:** Exposing a `public setState(State)` or accepting an initial `State` in a `public` constructor lets callers jump straight to `DeliveredState`; keep `setState` package-private and use `default` fail-fast `IllegalStateException` methods on `State` instead of silently printing errors.
- **Vs. Confused Pattern:** **Strategy** and **State** share the exact same **Shape A** UML (`Context ◇── Interface ◁╌╌ Concrete`), but in **Strategy** the *client* swaps interchangeable algorithms externally (`setStrategy`), whereas in **State** the *states themselves* drive valid lifecycle transitions (`order.setState(next)`).
- **OCP Follow-Up:** Adding a new intermediate stage (`PackedState` between `PaidState` and `ShippedState`) or a `ReturnedState` requires adding one new `OrderState` class and wiring only its immediate neighbor — zero edits to `Order`'s action methods.
