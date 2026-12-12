# P06 — Decorator Pattern: Lesson & UML

> **Topic:** Structural Design Pattern — Decorator *(Dynamic Recursive Wrapping)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Structural Design Pattern *(attaches new responsibilities to objects dynamically at runtime by wrapping them inside interchangeable wrapper objects)*

**Definition:** Attach additional responsibilities to an object dynamically by placing it inside wrapper objects (**Decorators**) that implement the same interface as the wrapped object, providing a flexible alternative to subclassing for extending functionality.

> **Mental Model (How to Think):** Think of **layering winter clothes** (t-shirt → sweater → raincoat) or **Russian nesting dolls**. At every layer you are still a `Person` (`IS-A`), and each outer layer wraps the layer inside it (`HAS-A`), delegating the core action inward while adding its own extra behavior before or after — with zero subclass explosion.

**Core Participants:**
- **`Component` (`<<interface>>`):** Declares the common contract shared by both plain objects and wrapped objects, so callers treat them identically.
- **`ConcreteComponent`:** The core base object that implements default behavior before any wrappers are stacked on top.
- **`BaseDecorator` (`<<abstract>>`):** Both **implements `Component`** (`IS-A`) and **holds a reference to a wrapped `Component`** (`Aggregation — Weak HAS-A`), forwarding calls to `wrappee` by default so subclasses stay focused on their own enhancement.
- **`ConcreteDecoratorA` / `ConcreteDecoratorB`:** Extend `BaseDecorator` and override `execute()` to add extra behavior before or after delegating to the wrapped `Component`.

**When to use:**
- **When:** You need to add **optional, mix-and-match, or stackable behaviors** to individual objects at runtime, and creating subclasses for every combination would cause a **class explosion** ($2^N$ subclasses for $N$ optional features).
  - **Example:** Java I/O streams (`new BufferedInputStream(new GZIPInputStream(new FileInputStream(...)))`), HTTP request/response wrappers (logging + auth + compression), UI border/scrollbar wrappers, and customizable billing add-ons.
- **When NOT to use:** You need to remove a specific layer from the *middle* of a wrapper chain at runtime, or there are only 1–2 fixed variations where a simple constructor parameter is cleaner.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility Principle — *One class, one reason to change*):** Each `ConcreteDecorator` owns one small enhancement instead of cramming every feature flag into one bloated class.
- **OCP (Open/Closed Principle — *Open for extension, closed for modification*):** Adding a new capability means adding a new `ConcreteDecorator` subclass — zero edits to `ConcreteComponent` or existing decorators.
- **LSP (Liskov Substitution Principle — *Subtypes must be substitutable for their base type*):** Because every decorator implements `Component`, a 4-layer wrapped object can be passed anywhere a plain `Component` is expected.
- **DIP (Dependency Inversion Principle — *Depend on abstractions, not concretions*):** `BaseDecorator` wraps the `Component` interface (not `ConcreteComponent`), which is what lets decorators wrap *other* decorators recursively.

### Standard GoF Decorator UML

```mermaid
classDiagram
    class Component {
        <<interface>>
        +execute() Result
    }
    class ConcreteComponent {
        +execute() Result
    }
    class BaseDecorator {
        <<abstract>>
        #wrappee Component
        +execute() Result
    }
    class ConcreteDecoratorA {
        +execute() Result
        -extraBehaviorA() void
    }
    class ConcreteDecoratorB {
        +execute() Result
        -extraBehaviorB() void
    }

    Component <|.. ConcreteComponent : Realization (implements)
    Component <|.. BaseDecorator : Realization (implements)
    BaseDecorator o-- Component : Aggregation (Weak HAS-A)
    BaseDecorator <|-- ConcreteDecoratorA : Inheritance (extends)
    BaseDecorator <|-- ConcreteDecoratorB : Inheritance (extends)
```

**Arrows in Standard Decorator UML:**
- **`Component ◁╌╌ ConcreteComponent` (Realization — IS-A / implements):** The base object implements the shared `Component` contract.
- **`Component ◁╌╌ BaseDecorator` (Realization — IS-A / implements):** The wrapper *also* implements `Component`, so callers and outer decorators can treat it just like a base object.
- **`BaseDecorator ◇── Component` (Aggregation — Weak HAS-A):** `BaseDecorator` wraps an externally passed `Component` reference (which can be a `ConcreteComponent` or another `BaseDecorator`). Having **both** `IS-A` and `HAS-A` toward `Component` is the signature of Decorator.
- **`BaseDecorator ◁── ConcreteDecoratorA / ConcreteDecoratorB` (Inheritance — IS-A / extends):** Each concrete wrapper inherits the `wrappee` field and adds its own behavior around delegation.

```java
interface DataSource { void write(String data); String read(); }      // [Component]

class FileDataSource implements DataSource {                          // [ConcreteComponent] implements [Component]
    private String content = "";
    public void write(String data) { this.content = data; }
    public String read()           { return content; }
}
abstract class DataSourceDecorator implements DataSource {            // [BaseDecorator] implements [Component]
    private final DataSource wrappee;                                 // Aggregation (Weak HAS-A) to [Component]
    protected DataSourceDecorator(DataSource s) { this.wrappee = s; }
    public void write(String data) { wrappee.write(data); }           // default delegation
    public String read()           { return wrappee.read(); }
}
class EncryptionDecorator extends DataSourceDecorator {               // [ConcreteDecorator] extends [BaseDecorator]
    EncryptionDecorator(DataSource s) { super(s); }
    public void write(String data) { super.write("ENC(" + data + ")"); }
}
class LoggingDecorator extends DataSourceDecorator {                  // inherits read() automatically
    LoggingDecorator(DataSource s) { super(s); }
    public void write(String data) { System.out.println("[LOG] " + data); super.write(data); }
}

// Client usage:
DataSource ds = new FileDataSource();
ds = new EncryptionDecorator(ds);
ds = new LoggingDecorator(ds);
ds.write("secret");             // [LOG] secret -> stores "ENC(secret)"
System.out.println(ds.read());  // prints "ENC(secret)" (forwarded through both layers!)
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Coffee Shop Billing System with Stackable Add-ons.**

A specialty coffee shop sells multiple base drinks and lets customers customize any drink with optional add-ons (toppings, syrups, extra shots). Customers can stack multiple different add-ons—or even repeat the same add-on multiple times—on a single drink, and the point-of-sale billing system must compute the final itemized description and total price cleanly.

### Functional Requirements (FR)
1. **Base Drinks:**
   - Support at least **3 distinct base drinks** (for example: *Espresso*, *House Blend / Latte*, and *Decaf*), each having its own base price and human-readable description.
2. **Stackable Add-ons (Mix, Match & Repeat):**
   - Support at least **4 optional add-ons** (for example: *Steamed Milk*, *Whipped Cream*, *Caramel Syrup*, and *Extra Espresso Shot*), each contributing its own extra price and appending itself to the drink's description.
   - Add-ons must be **dynamically combinable in any order** at runtime and **repeatable/stackable** on the same drink (e.g., *Espresso + Double Caramel Syrup + Whipped Cream*).
3. **Uniform Billing Contract:**
   - Any billing or receipt printer must be able to query **any** drink—whether plain or customized with 1 to $N$ add-ons—for its **full description** and **total cost** through the exact same interface, without knowing how many add-ons were wrapped around it.
4. **Zero-Edit Extensibility:**
   - Adding a new base drink (e.g., *Cold Brew*) or a new add-on (e.g., *Oat Milk* or *Hazelnut Syrup*) in the future must require **zero edits** to existing drink or add-on classes.

### Non-Functional Requirements (NFR)
1. **No Subclass Explosion or Conditional Soup:**
   - Never create combination subclasses (e.g., one class per drink + topping combo) and never hardcode `if/else` or `switch` pricing branches for add-ons inside a single monolithic drink class.
2. **Defensive Checks & Clean Money Handling:**
   - Reject invalid wrapping (such as wrapping a `null` drink).
   - Keep money calculations clean and free of binary floating-point rounding drift (choose an appropriate numeric representation or precision strategy for currency).
3. **Pure OOP (Single-Threaded Focus):**
   - Focus cleanly on interfaces, recursive `IS-A` + `HAS-A` wrapping, delegation, and clean separation of responsibilities — no database, UI, or multithreading needed.
4. **Scope:**
   - *In scope:* Common drink contract, 3 base drinks, shared wrapper abstraction, 4 stackable add-ons, and a `main` driver verifying plain drinks, single add-ons, multi-layered & repeated add-ons (e.g., double shot + caramel + whipped cream), and invalid `null` wrapping.
   - *Out of scope:* Inventory management, payment gateways, tax/discount engines, or menu persistence.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class Coffee {
        <<interface>>
        +getDescription() String
        +getCost() BigDecimal
    }
    class Espresso {
        +getDescription() String
        +getCost() BigDecimal
    }
    class Decaf {
        +getDescription() String
        +getCost() BigDecimal
    }
    class CoffeeDecorator {
        <<abstract>>
        -decoratee Coffee
        #CoffeeDecorator(coffee Coffee)
        +getDescription() String
        +getCost() BigDecimal
    }
    class SteamedMilk {
        +SteamedMilk(coffee Coffee)
        +getDescription() String
        +getCost() BigDecimal
    }
    class CaramelSyrup {
        +CaramelSyrup(coffee Coffee)
        +getDescription() String
        +getCost() BigDecimal
    }

    Coffee <|.. Espresso : Realization (implements)
    Coffee <|.. Decaf : Realization (implements)
    Coffee <|.. CoffeeDecorator : Realization (implements)
    CoffeeDecorator o-- Coffee : Aggregation (Weak HAS-A)
    CoffeeDecorator <|-- SteamedMilk : Inheritance (extends)
    CoffeeDecorator <|-- CaramelSyrup : Inheritance (extends)
```

### Locked Design Notes
- **Dual `IS-A` + `HAS-A` Signature:** `CoffeeDecorator` both **implements `Coffee`** (`Realization`) and **wraps a `Coffee`** (`Aggregation — Weak HAS-A`), allowing arbitrary stacking (`new CaramelSyrup(new CaramelSyrup(new SteamedMilk(new Espresso())))`).
- **Exact Money Precision:** Use `BigDecimal` (or integer paise/cents) instead of `double` so repeated add-on summation never suffers floating-point rounding drift (`0.1 + 0.2 != 0.3`).
- **Encapsulated Forwarding + Fail-Fast Null Check:** Keep `decoratee` `private final` inside `CoffeeDecorator`, validate `Objects.requireNonNull(coffee, "Coffee cannot be null")` in `# CoffeeDecorator(Coffee)`, and expose default `getDescription()` / `getCost()` forwarding so concrete add-ons delegate cleanly via `super.*`.
- **Full Receipt Contract:** Both `getDescription()` and `getCost()` live on `Coffee` so billing/receipt code treats plain drinks and $N$-layer wrapped drinks identically.

---

## 3. Live Example — Sample Java Code

- **Verified Source:** [DecoratorDemo.java](./DecoratorDemo.java) *(compiles cleanly with `javac -d runs DecoratorDemo.java` and passes `java -ea -cp runs DecoratorDemo`)*

### Core Wiring Snapshot
```java
abstract class CoffeeDecorator implements Coffee {
    private final Coffee decoratee; // Aggregation (Weak HAS-A) to Coffee
    protected CoffeeDecorator(Coffee coffee) {
        if (coffee == null) throw new IllegalArgumentException("Coffee cannot be null");
        this.decoratee = coffee;
    }
    @Override public String getDescription() { return decoratee.getDescription(); }
    @Override public BigDecimal getCost()    { return decoratee.getCost(); }
}
class CaramelSyrup extends CoffeeDecorator {
    private static final BigDecimal COST = new BigDecimal("1.00");
    CaramelSyrup(Coffee coffee)              { super(coffee); }
    @Override public BigDecimal getCost()    { return super.getCost().add(COST); }
    @Override public String getDescription() { return super.getDescription() + " + Caramel Syrup"; }
}
// Usage: new CaramelSyrup(new CaramelSyrup(new SteamedMilk(new Espresso()))) -> $7.50
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Runtime mix-and-match or repeatable add-ons stacked around a base item without $2^N$ subclass explosion.
- **Pattern-Specific Design Trap:** Missing a `null` guard in `BaseDecorator`'s constructor (allows broken base-less wrappers); also avoid Decorator when items are pure static data (name + flat price) with zero behavioral variation — an `enum` or `List` is simpler there.
- **Vs. Confused Patterns:** **Factory** picks and creates *one* object; **Decorator** wraps *N* layers recursively (`IS-A` + `HAS-A` same interface). **Proxy** shares the same shape (`IS-A` + `HAS-A`) but guards, caches, or lazy-loads access rather than stacking additive behavior.
- **OCP Follow-Up:** Adding a new base drink (`ColdBrew`) or a behavioral wrapper (`HappyHourDiscountDecorator` taking 10% off `super.getCost()`) requires **zero edits** to existing classes.
