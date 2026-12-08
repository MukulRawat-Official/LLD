# P02 — Factory Pattern: Lesson & UML

> **Topic:** Creational Design Pattern — Factory *(Simple Factory, Factory Method & Abstract Factory)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` (Active) → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision PDF`

---

## 0. Pattern Definition & Standard UML

**Category:** Creational Design Pattern *(decouples object creation from client business logic)*

**Definition:** Define an interface or method for creating an object, letting subclasses or a dedicated factory decide which concrete class to instantiate — so client code depends only on the abstract `Product` interface and never calls `new ConcreteClass()` directly.

### The 3 Factory Variants (Know the Difference!)

| Variant | How Creation Works | Interview Trade-off |
| :--- | :--- | :--- |
| **1. Simple Factory** *(Idiom)* | One static factory method (`create(Type)`) with a `switch` | Quick & pragmatic for small fixed types, **but** violates OCP when adding new types |
| **2. Factory Method** *(GoF)* | Abstract `Creator` declares `createProduct()`; each `ConcreteCreator` overrides it | **True OCP** — adding a new product means adding a new creator class, zero edits to existing code |
| **3. Abstract Factory** *(GoF)* | An interface creates a **family** of related products (`Button` + `Checkbox` for Win/Mac) | Ensures compatible product families are swapped together |

**Core Participants (Factory Method):**
- **`Product` (`interface`):** Common contract shared by all objects the factory creates.
- **`ConcreteProductA / B`:** Specific product implementations.
- **`Creator` (`abstract class`):** Declares the `createProduct()` factory method and contains core workflow logic (`execute()`) that uses `Product`.
- **`ConcreteCreatorA / B`:** Overrides `createProduct()` to instantiate and return a specific `ConcreteProduct`.

**When to use (By Variant):**
- **Simple Factory** *(single concrete factory class using a `switch` / `if-else`)*
  - **When:** You have a small, fixed list of object types and want one helper class to decide which concrete class to create (using an `if-else` / `switch` that calls `new Car()`, `new Bike()`, etc.), so the rest of your code doesn't repeat that object-creation logic.
  - **Example:** `VehicleFactory.create(VehicleType.CAR)` returning `Car`, `Bike`, or `Truck`.
- **Factory Method** *(Creator hierarchy + Product hierarchy)*
  - **When:** New product types will be added over time (true **OCP**) or a shared workflow (`validate -> create -> send`) lets subclasses decide what to instantiate.
  - **Example:** `EmailNotifier`, `SmsNotifier` — adding `WhatsAppNotifier` requires zero edits to existing code.
- **Abstract Factory** *(Factory interface for product families)*
  - **When:** You must create **families of related products that belong together** so mismatched variants can never be mixed.
  - **Example:** `WindowsUIFactory` creates `WindowsButton + WindowsCheckbox` vs `MacUIFactory` creates `MacButton + MacCheckbox`.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility):** *One class, one reason to change* — object creation logic is isolated from business workflow logic.
- **OCP (Open/Closed):** *Open for extension, closed for modification* — with Factory Method, adding a new product requires adding a subclass, not modifying `Creator`.
- **DIP (Dependency Inversion):** *Depend on abstractions, not concretions* — `Creator` and clients depend only on the `Product` interface.

### Standard UML 1 — Simple Factory *(Single Factory Class)*
> **Visual cue:** 1 concrete `SimpleFactory` class with a `static` method + `switch` pointing directly to 1 `Product` interface.

```mermaid
classDiagram
    class SimpleFactory {
        +createProduct(Type type)$ Product
    }
    class Product {
        <<interface>>
        +use() void
    }
    class ConcreteProductA {
        +use() void
    }
    class ConcreteProductB {
        +use() void
    }

    SimpleFactory ..> Product : creates (Dependency)
    Product <|.. ConcreteProductA : Realization (implements)
    Product <|.. ConcreteProductB : Realization (implements)
```

**Arrows in Simple Factory:**
- **`SimpleFactory ╌╌> Product` (Dependency):** `createProduct(type)` creates and **returns** a `Product` (not stored as a field, so Dependency rather than Aggregation).
- **`Product ◁╌╌ ConcreteProductA / B` (Realization):** Concrete products `implements` the `Product` interface.

```java
class VehicleFactory {                                         // [SimpleFactory]
    static Vehicle create(VehicleType type) {                  // creates [Product] (Dependency)
        return switch (type) {
            case CAR  -> new Car();                            // [ConcreteProductA] - implements Product
            case BIKE -> new Bike();                           // [ConcreteProductB] - implements Product
        };
    }
}
```

### Standard UML 2 — Factory Method *(1 Creator Subclass per Product)*
> **Visual cue:** 2 parallel trees — `Creator` hierarchy on the left, `Product` hierarchy on the right, each `ConcreteCreator` creates 1 matching `ConcreteProduct`.

```mermaid
classDiagram
    class Creator {
        <<abstract>>
        +createProduct() Product
        +execute() void
    }
    class ConcreteCreatorA {
        +createProduct() Product
    }
    class ConcreteCreatorB {
        +createProduct() Product
    }
    class Product {
        <<interface>>
        +use() void
    }
    class ConcreteProductA {
        +use() void
    }
    class ConcreteProductB {
        +use() void
    }

    Creator <|-- ConcreteCreatorA : Inheritance (extends)
    Creator <|-- ConcreteCreatorB : Inheritance (extends)
    Product <|.. ConcreteProductA : Realization (implements)
    Product <|.. ConcreteProductB : Realization (implements)
    Creator ..> Product : uses (Dependency)
    ConcreteCreatorA ..> ConcreteProductA : creates (Dependency)
    ConcreteCreatorB ..> ConcreteProductB : creates (Dependency)
```

**Arrows in Factory Method:**
- **`Creator ◁── ConcreteCreatorA / B` (Inheritance):** Subclasses `extends` the `abstract` `Creator` to inherit shared workflow (`execute()`) and override `createProduct()`.
- **`Product ◁╌╌ ConcreteProductA / B` (Realization):** Concrete products `implements` `Product`.
- **`Creator ╌╌> Product` & `ConcreteCreatorA/B ╌╌> ConcreteProductA/B` (Dependency):** `Creator` calls `Product` inside `execute()`, and each concrete creator returns its matching concrete product.

```java
abstract class VehicleCreator {                                // [Creator] (abstract)
    abstract Vehicle createVehicle();                          // factory method -> [Product]
    void deliver() { createVehicle().drive(); }                // uses [Product] (Dependency)
}
class CarCreator extends VehicleCreator {                      // [ConcreteCreatorA] - extends Creator (Inheritance)
    Vehicle createVehicle() { return new Car(); }              // creates [ConcreteProductA] (Dependency)
}
```

### Standard UML 3 — Abstract Factory *(Factory of Related Product Families)*
> **Visual cue:** 1 `AbstractFactory` interface with **multiple** `create...()` methods (`ProductA`, `ProductB`) so each `ConcreteFactory` produces a complete matching family.

```mermaid
classDiagram
    class AbstractFactory {
        <<interface>>
        +createProductA() ProductA
        +createProductB() ProductB
    }
    class ConcreteFactory1 {
        +createProductA() ProductA
        +createProductB() ProductB
    }
    class ConcreteFactory2 {
        +createProductA() ProductA
        +createProductB() ProductB
    }
    class ProductA {
        <<interface>>
        +render() void
    }
    class ProductA1
    class ProductA2
    class ProductB {
        <<interface>>
        +interact() void
    }
    class ProductB1
    class ProductB2

    AbstractFactory <|.. ConcreteFactory1 : Realization (implements)
    AbstractFactory <|.. ConcreteFactory2 : Realization (implements)
    AbstractFactory ..> ProductA : creates
    AbstractFactory ..> ProductB : creates
    ProductA <|.. ProductA1
    ProductA <|.. ProductA2
    ProductB <|.. ProductB1
    ProductB <|.. ProductB2
    ConcreteFactory1 ..> ProductA1 : Family 1
    ConcreteFactory1 ..> ProductB1 : Family 1
    ConcreteFactory2 ..> ProductA2 : Family 2
    ConcreteFactory2 ..> ProductB2 : Family 2
```

**Arrows in Abstract Factory:**
- **`AbstractFactory ◁╌╌ ConcreteFactory1 / 2` (Realization):** Concrete factories `implements` the `AbstractFactory` interface (unlike Factory Method's `abstract class Creator` which used Inheritance `◁──`).
- **`ProductA ◁╌╌ ProductA1 / A2` & `ProductB ◁╌╌ ProductB1 / B2` (Realization):** Each product type has its own interface implemented per family.
- **`AbstractFactory ╌╌> ProductA / ProductB` (Dependency):** Factory methods create and return matching family pairs (`Family 1: A1 + B1`, `Family 2: A2 + B2`).

```java
interface UIFactory {                                          // [AbstractFactory]
    Button createButton();                                     // creates [ProductA] (Dependency)
    Checkbox createCheckbox();                                 // creates [ProductB] (Dependency)
}
class WindowsUIFactory implements UIFactory {                  // [ConcreteFactory1] - implements AbstractFactory (Family 1)
    public Button createButton()     { return new WindowsButton(); }     // [ProductA1]
    public Checkbox createCheckbox() { return new WindowsCheckbox(); }   // [ProductB1]
}
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Multi-Channel Notification System.**

An application needs to send notifications (`recipient`, `message`) to users across multiple delivery channels, without client code tightly coupling itself to concrete sender classes.

### Functional Requirements (FR)
1. **Supported Channels (v1):**
   - **Email:** Sends an email to an email address (must reject blank/invalid recipients like missing `@`).
   - **SMS:** Sends an SMS to a phone number (validate non-blank phone number).
   - **Push:** Sends a mobile push alert using a device token.
2. **Part A — Simple Factory (Warm-Up):**
   - Provide a single factory entry point that takes a channel type (`enum`) and returns the right notification sender without exposing `new Email...()` / `new Sms...()` to callers.
   - Reject `null` or unsupported channel types cleanly.
3. **Part B — Factory Method (True Extensibility):**
   - Refactor/structure the design so each channel has its own creator with shared pre-send validation/logging in a base creator.
   - Demonstrate adding a new channel (**WhatsApp**) with **zero edits** to existing creators or existing channel classes.

### Non-Functional Requirements (NFR)
1. **Open/Closed Principle (OCP in Part B):** Adding a new channel must require zero `switch` edits in the core sending workflow.
2. **Fail-Fast Validation:** Reject blank messages, blank recipients, or `null` types with clear `IllegalArgumentException`s.
3. **Scope:**
   - *In scope:* Clean OOP modeling, `enum` usage, console simulation of sending notifications.
   - *Out of scope:* Real SMTP/Twilio/FCM network calls, retries, async queues.

---

## 2. Live Example — UML Class Diagram

_Pending — awaiting your diagram & design review._

---

## 3. Live Example — Sample Java Code

_Pending — awaiting your Java implementation in `02-design-patterns/02-factory/`._

---

## 4. Revision Takeaways

_Pending — key LLD takeaways & trade-offs added after code review._
