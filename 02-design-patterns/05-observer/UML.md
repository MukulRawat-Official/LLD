# P05 — Observer Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Observer *(Push & Pull Models)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(defines a one-to-many subscription mechanism so dependent objects react automatically to state changes)*

**Definition:** Define a one-to-many dependency between objects so that when one object (the **Subject / Publisher**) changes state, all registered dependents (**Observers / Subscribers**) are notified automatically without the Subject knowing their concrete classes.

> **Mental Model (How to Think):** Think of a **YouTube channel or newsletter**. Instead of subscribers constantly polling *"Anything new yet?"*, the channel (`Subject`) keeps a list of subscriber contracts (`Observer`) and broadcasts an update whenever a meaningful event happens — subscribers can join or leave at runtime, and the channel never cares *how* each subscriber reacts.

### Push vs. Pull Variants

| Variant | How It Works | Trade-off & Interview Use Case |
| :--- | :--- | :--- |
| **1. Push Model** *(Most Common in Java)* | `Subject` pushes the changed data / immutable event snapshot directly in `update(EventData data)` | **Best decoupling** — Observers don't hold a reference back to `ConcreteSubject`; ideal when every subscriber needs the same event payload (alerts, stock ticks, order events). |
| **2. Pull Model** | `Subject` calls `update(Subject s)` (or `update()`), and each `ConcreteObserver` pulls only the specific getters it cares about | Useful when Observers need different slices of a large state object, but couples Observers to the `Subject`'s getter API. |

**Core Participants:**
- **`Subject` (`<<interface>>`):** Declares subscription lifecycle methods (`attach(Observer)`, `detach(Observer)`) and broadcast (`notifyObservers()`). *(Interview naming tip: GoF calls it "Subject" = the thing being watched, like a subject under a microscope; modern Java synonyms **`Observable`** or **`Publisher`** are equally accepted — paired with **`Observer`**, **`Subscriber`**, or **`Listener`**.)*
- **`ConcreteSubject`:** Owns the domain state, holds the registered `Observer` collection (`Aggregation — Weak HAS-A`), and calls `notifyObservers()` whenever a relevant state change occurs.
- **`Observer` (`<<interface>>`):** Declares the single callback contract (`update(...)`) that every subscriber must implement. *(Also called `Subscriber` or `Listener`.)*
- **`ConcreteObserverA` / `ConcreteObserverB`:** Implement `Observer` with independent reaction logic (sending alerts, updating a UI, logging) without knowing about each other.

**When to use:**
- **When:** A state change in one object must trigger updates in an **unknown or dynamic number of other objects**, and you want listeners to subscribe/unsubscribe at runtime without hardcoding calls inside the state owner.
  - **Example:** Stock price tickers, weather station displays, UI click listeners, YouTube channel notifications, e-commerce "Notify Me" restock alerts.
- **When NOT to use:** Only one fixed consumer exists that will never vary (a direct call is simpler), or when subscribers strictly depend on running in a specific order relative to one another.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility Principle — *One class, one reason to change*):** `ConcreteSubject` owns its state and subscriber list; each `ConcreteObserver` owns only its own reaction logic.
- **OCP (Open/Closed Principle — *Open for extension, closed for modification*):** Adding a new subscriber type means writing a new `Observer` implementation and calling `attach()` — zero edits to `ConcreteSubject`.
- **DIP (Dependency Inversion Principle — *Depend on abstractions, not concretions*):** `ConcreteSubject` depends only on the `Observer` interface, never on concrete subscriber classes.

### Standard GoF Observer UML

```mermaid
classDiagram
    class Subject {
        <<interface>>
        +attach(o Observer) void
        +detach(o Observer) void
        +notifyObservers() void
    }
    class ConcreteSubject {
        -observers List~Observer~
        -state State
        +attach(o Observer) void
        +detach(o Observer) void
        +notifyObservers() void
        +setState(s State) void
    }
    class Observer {
        <<interface>>
        +update(data EventData) void
    }
    class ConcreteObserverA {
        +update(data EventData) void
    }
    class ConcreteObserverB {
        +update(data EventData) void
    }

    Subject <|.. ConcreteSubject : Realization (implements)
    ConcreteSubject o-- Observer : Aggregation (Weak HAS-A)
    Observer <|.. ConcreteObserverA : Realization (implements)
    Observer <|.. ConcreteObserverB : Realization (implements)
```

**Arrows in Standard Observer UML:**
- **`Subject ◁╌╌ ConcreteSubject` (Realization — IS-A / implements):** `ConcreteSubject` implements the subscription and notification contract defined by `Subject`.
- **`ConcreteSubject ◇── Observer` (Aggregation — Weak HAS-A):** `ConcreteSubject` holds a collection (`0..*`) of externally created `Observer` references — observers can be attached/detached independently and outlive the subject.
- **`Observer ◁╌╌ ConcreteObserverA / ConcreteObserverB` (Realization — IS-A / implements):** Each concrete subscriber implements `update(...)` with its own reaction logic.

```java
interface WeatherDisplay { void update(double tempC); }               // [Observer]
interface WeatherSource { void attach(WeatherDisplay d); void detach(WeatherDisplay d); void notifyDisplays(); } // [Subject]

class WeatherStation implements WeatherSource {                       // [ConcreteSubject] implements [Subject]
    private final List<WeatherDisplay> displays = new ArrayList<>();  // Aggregation (Weak HAS-A) to [Observer]
    private double temp;
    public void attach(WeatherDisplay d) { displays.add(d); }
    public void detach(WeatherDisplay d) { displays.remove(d); }
    public void setTemp(double t)        { this.temp = t; notifyDisplays(); }
    public void notifyDisplays()         { for (WeatherDisplay d : displays) d.update(temp); } // Push model
}
class PhoneDisplay implements WeatherDisplay {                        // [ConcreteObserver] implements [Observer]
    public void update(double tempC) { System.out.println("Phone: " + tempC + "C"); }
}

// Client usage (what happens behind the scenes):
WeatherStation station = new WeatherStation();     // [ConcreteSubject]
WeatherDisplay phone = new PhoneDisplay();         // [ConcreteObserver]
station.attach(phone);                             // subscribes phone
station.setTemp(28.5);                             // updates temp -> auto-calls phone.update(28.5) -> "Phone: 28.5C"
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Stock Alert / "Notify Me" Restock System.**

An e-commerce store lets customers sign up for "Notify Me" alerts on out-of-stock products. When a product is restocked, all subscribed customers for that product should automatically receive an alert through their preferred channel.

### Functional Requirements (FR)
1. **Product Inventory Tracking:**
   - Support tracking multiple independent products (each with a product ID/name and a current available stock count).
   - Support **adding stock** (restocking) and **reducing stock** (e.g., purchases / selling out back to `0`).
2. **Dynamic Subscription Management ("Notify Me"):**
   - Customers can subscribe to restock alerts for a specific product and unsubscribe at any time at runtime.
   - **No duplicate alerts:** Subscribing the exact same listener more than once to the same product must not send duplicate notifications.
3. **Smart Restock Trigger (State Transition Rule):**
   - Alerts must fire **only when a product transitions from out-of-stock (`0`) to in-stock (`> 0`)**.
   - If a product is *already* in stock (e.g., stock increases from `5` → `15`), do **not** spam subscribers again.
   - If the product later sells out (`> 0` → `0`) and is restocked again (`0` → `> 0`), active subscribers should be notified again.
4. **Multiple Notification Channels:**
   - Support at least **3 distinct alert channels** — **Email**, **SMS**, and **Mobile App Push** — each delivering/formatting the restock alert in its own way (simulated via console output).
   - Adding a new channel later (e.g., WhatsApp or Webhook) must require **zero edits** to the product inventory tracker.
5. **Notification Payload:**
   - Each alert must receive the relevant restock details (such as which product was restocked and its new available stock count) cleanly without poking into internal inventory structures.

### Non-Functional Requirements (NFR)
1. **Loose Coupling & OCP:** The inventory tracker must never depend on concrete channel types (no `if/else` or `switch` on channel names).
2. **Defensive Checks & Safe Notification:**
   - Reject invalid inputs (null listeners, negative restock quantities, or reducing stock below `0`).
   - Consider **safe iteration** (what if a listener unsubscribes itself during notification, e.g., a one-time alert?) and **fault isolation** (what if one channel fails while notifying others?).
3. **Pure OOP (Single-Threaded Focus):** Focus cleanly on interfaces, loose coupling, state-transition gating, and extensibility — no real network/SMTP calls or multithreading needed for this pattern lab.
4. **Scope:**
   - *In scope:* Subscription contract, product inventory tracker, 3 concrete alert channels, and a `main` driver verifying `0 → >0` notification, `>0 → >0` no-spam, unsubscribe, sell-out + re-restock, duplicate subscribe protection, and invalid input handling.
   - *Out of scope:* Real email/SMS gateways, databases, or distributed pub-sub brokers (Kafka/SNS).

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class StockSubject {
        <<interface>>
        +subscribe(o StockObserver) void
        +unsubscribe(o StockObserver) void
        +notifyObservers() void
    }
    class ProductStock {
        -productId String
        -productName String
        -stockCount int
        -subscribers Set~StockObserver~
        +ProductStock(id String, name String, initStock int)
        +subscribe(o StockObserver) void
        +unsubscribe(o StockObserver) void
        +addStock(qty int) void
        +reduceStock(qty int) void
        +notifyObservers() void
    }
    class RestockEvent {
        <<immutable>>
        -productId String
        -productName String
        -newStockCount int
        +getProductId() String
        +getProductName() String
        +getNewStockCount() int
    }
    class StockObserver {
        <<interface>>
        +update(e RestockEvent) void
    }
    class EmailAlert {
        -email String
        +EmailAlert(email String)
        +update(e RestockEvent) void
        +equals(o Object) boolean
        +hashCode() int
    }
    class SmsAlert {
        -phoneNumber String
        +SmsAlert(phoneNumber String)
        +update(e RestockEvent) void
        +equals(o Object) boolean
        +hashCode() int
    }
    class PushAlert {
        -deviceId String
        +PushAlert(deviceId String)
        +update(e RestockEvent) void
        +equals(o Object) boolean
        +hashCode() int
    }

    StockSubject <|.. ProductStock : Realization (implements)
    ProductStock o-- StockObserver : Aggregation (Weak HAS-A)
    ProductStock ..> RestockEvent : Dependency (USES-A / creates)
    StockObserver ..> RestockEvent : Dependency (USES-A)
    StockObserver <|.. EmailAlert : Realization (implements)
    StockObserver <|.. SmsAlert : Realization (implements)
    StockObserver <|.. PushAlert : Realization (implements)
```

**Key Design Decisions Locked:**
- **ISP on `StockSubject`:** Only `subscribe(StockObserver)`, `unsubscribe(StockObserver)`, and `notifyObservers()` live on the interface — `addStock(qty)` / `reduceStock(qty)` stay on `ProductStock` so other future subjects (e.g., `PriceDropTracker`) aren't forced to implement stock methods.
- **1 Class, Many Product Instances:** Each product (`iphone`, `ps5`) is a separate `ProductStock` instance with its own `stockCount` and independent `subscribers: Set<StockObserver>` (`LinkedHashSet` preserves subscription order + blocks duplicates).
- **Smart State Transition (`0 → >0`):** Inside `addStock(qty)`, capture `int previous = stockCount; stockCount += qty; if (previous == 0 && stockCount > 0) notifyObservers();` — avoids spamming when restocking an already in-stock item.
- **Push Model via Immutable `RestockEvent`:** `ProductStock` builds a `RestockEvent(productId, productName, stockCount)` and pushes it to `observer.update(event)`.
- **Safe Iteration & Fault Isolation:** Iterate over a snapshot copy (`new ArrayList<>(subscribers)`) so a listener unsubscribing inside `update(...)` won't throw `ConcurrentModificationException`, and wrap each `observer.update(event)` call in `try/catch` so one failing channel never blocks the rest.
- **Value Equality (`equals` / `hashCode`):** Each concrete observer (`EmailAlert`, `SmsAlert`, `PushAlert`) defines equality by its target address (`email` / `phoneNumber` / `deviceId`) so duplicate subscriptions are ignored and `unsubscribe(new EmailAlert(...))` works cleanly by value.

---

## 3. Live Example — Sample Java Code

Full verified implementation (`RestockEvent` + `ProductStock` + `StockObserver` + `EmailAlert`/`SmsAlert`/`PushAlert` + 6 test scenarios): [`./ObserverDemo.java`](./ObserverDemo.java)

**Core Wiring Snapshot (Push Model + Safe Iteration + Fault Isolation):**
```java
record RestockEvent(String productName, String productId, int stockCount) {}      // [Immutable Event]

interface StockObserver {                                                         // [Observer]
    void update(RestockEvent event);
    String channelTag();                                                          // OCP: each channel owns its tag
    default String giveMessage(RestockEvent e) { /* shared DRY formatting */ }
}

class ProductStock implements stockSubject {                                      // [ConcreteSubject]
    private final Set<StockObserver> subscribers = new LinkedHashSet<>();         // FIFO order + no duplicates
    public void addStock(int value) {
        int prev = this.stockCount;
        this.stockCount += value;
        if (prev == 0 && this.stockCount > 0) notifyUsers();                      // fires ONLY on 0 -> >0!
    }
    public void notifyUsers() {
        RestockEvent event = new RestockEvent(productName, productId, stockCount);
        for (StockObserver obs : new ArrayList<>(subscribers)) {                  // snapshot avoids CME
            try { obs.update(event); } catch (Exception e) { /* fault isolation */ }
        }
    }
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** One state change (`0 → >0` restock, price tick, order status update) must automatically notify an **unknown or dynamic set of listeners** that can subscribe/unsubscribe at runtime without hardcoding calls inside the producer.
- **Classic Design Trap:** Iterating directly over `subscribers` while an observer calls `unsubscribe(this)` inside `update()` throws `ConcurrentModificationException` (fix: iterate over `new ArrayList<>(subscribers)`), and forgetting `try/catch` around `obs.update(event)` lets one broken channel block all remaining subscribers.
- **Observer vs. Pub-Sub (Event Bus):** In **Observer**, the `Subject` holds direct references to `Observer`s in memory (synchronous, 1-to-many). In **Pub-Sub** (Kafka/EventBus), publishers and subscribers are completely decoupled through an intermediary broker/topic (often asynchronous).
- **Interview / OCP Follow-Up:** Keep `RestockEvent` immutable (`record`) so adding new fields (`price`, `timestamp`) never breaks `StockObserver.update(...)` signatures, and implement `equals()`/`hashCode()` on concrete observers so `LinkedHashSet` blocks duplicates and supports `unsubscribe` by value.
