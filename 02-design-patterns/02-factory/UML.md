# P02 — Factory Pattern: Lesson & UML

> **Topic:** Creational Design Pattern — Factory *(Simple Factory, Factory Method & Abstract Factory)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision PDF (Ready for Sign-Off)`

---

## 0. Pattern Definition & Standard UML

**Category:** Creational Design Pattern *(decouples object creation from client business logic)*

**Definition:** Define an interface or method for creating an object, letting subclasses or a dedicated factory decide which concrete class to instantiate — so client code depends only on the abstract `Product` interface and never calls `new ConcreteClass()` directly.

> **Mental Model (How to Think):** In Factory, we focus on **creating objects only**. We use an `interface` (and its concrete classes) for the actual functionality. In **Factory Method**, the main base Factory is an **`abstract` class** that implements all the shared main workflow (wrapping around that functionality), while **object creation is done only by its child concrete factory classes** (`USES-A`, never storing the object).

### The 3 Factory Variants (Know the Difference!)

| Variant | How Creation Works | Interview Trade-off |
| :--- | :--- | :--- |
| **1. Simple Factory** *(Idiom)* | One static factory method (`create(Type)`) with a `switch` | Quick & pragmatic for small fixed types, **but** violates OCP when adding new types |
| **2. Factory Method** *(GoF)* | Abstract `Factory` *(also called `Creator` in textbooks)* declares `createProduct()`; each `ConcreteFactory` overrides it | **True OCP** — adding a new product means adding a new factory subclass, zero edits to existing code |
| **3. Abstract Factory** *(GoF)* | An interface creates a **family** of related products (`Button` + `Checkbox` for Win/Mac) | Ensures compatible product families are swapped together |

**Core Participants (Factory Method):**
- **`Product` (`interface`):** Common contract shared by all objects the factory creates.
- **`ConcreteProductA / B`:** Specific product implementations.
- **`Factory` (`abstract class`, *also called `Creator` in textbooks*):** Declares the `createProduct()` factory method and contains core workflow logic (`execute()`) that uses `Product`.
- **`ConcreteFactoryA / B`:** Overrides `createProduct()` to instantiate and return a specific `ConcreteProduct`.

**When to use (By Variant):**
- **Simple Factory** *(single concrete factory class using a `switch` / `if-else`)*
  - **When:** You have a small, fixed list of object types and want one helper class to decide which concrete class to create (using an `if-else` / `switch` that calls `new Car()`, `new Bike()`, etc.), so the rest of your code doesn't repeat that object-creation logic.
  - **Example:** `VehicleFactory.create(VehicleType.CAR)` returning `Car`, `Bike`, or `Truck`.
- **Factory Method** *(Factory hierarchy + Product hierarchy)*
  - **When:** New product types will be added over time (true **OCP**) or a shared workflow (`validate -> create -> send`) lets subclasses decide what to instantiate.
  - **Example:** `EmailNotifier`, `SmsNotifier` — adding `WhatsAppNotifier` requires zero edits to existing code.
- **Abstract Factory** *(Factory interface for product families)*
  - **When:** You must create **families of related products that belong together** so mismatched variants can never be mixed.
  - **Example:** `WindowsUIFactory` creates `WindowsButton + WindowsCheckbox` vs `MacUIFactory` creates `MacButton + MacCheckbox`.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility):** *One class, one reason to change* — object creation logic is isolated from business workflow logic.
- **OCP (Open/Closed):** *Open for extension, closed for modification* — with Factory Method, adding a new product requires adding a subclass, not modifying `Factory`.
- **DIP (Dependency Inversion):** *Depend on abstractions, not concretions* — `Factory` and clients depend only on the `Product` interface.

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

    SimpleFactory ..> Product : creates (Dependency / USES-A)
    Product <|.. ConcreteProductA : Realization (implements)
    Product <|.. ConcreteProductB : Realization (implements)
```

**Arrows in Simple Factory:**
- **`SimpleFactory ╌╌> Product` (Dependency — USES-A):** `createProduct(type)` creates and **returns** a `Product` (not stored as a field, so Dependency rather than Aggregation).
- **`Product ◁╌╌ ConcreteProductA / B` (Realization — IS-A / implements):** Concrete products `implements` the `Product` interface.

```java
enum VehicleType { CAR, BIKE }                                 // input key for the switch
interface Vehicle { void drive(); }                            // [Product]
class Car  implements Vehicle { public void drive() { System.out.println("Driving 4-wheeler"); } }  // [ConcreteProductA]
class Bike implements Vehicle { public void drive() { System.out.println("Riding 2-wheeler"); } }   // [ConcreteProductB]

class VehicleFactory {                                         // [SimpleFactory]
    static Vehicle create(VehicleType type) {                  // creates [Product] (Dependency — USES-A)
        return switch (type) {
            case CAR  -> new Car();                            // [ConcreteProductA]
            case BIKE -> new Bike();                           // [ConcreteProductB]
        };
    }
}
// Client: Vehicle v = VehicleFactory.create(VehicleType.CAR); v.drive();
```

### Standard UML 2 — Factory Method *(1 Factory Subclass per Product)*
> **Visual cue:** 2 parallel trees — `Factory` hierarchy on the left, `Product` hierarchy on the right, each `ConcreteFactory` creates 1 matching `ConcreteProduct`.

```mermaid
classDiagram
    class Factory {
        <<abstract>>
        +createProduct() Product
        +execute() void
    }
    class ConcreteFactoryA {
        +createProduct() Product
    }
    class ConcreteFactoryB {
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

    Factory <|-- ConcreteFactoryA : Inheritance (extends)
    Factory <|-- ConcreteFactoryB : Inheritance (extends)
    Product <|.. ConcreteProductA : Realization (implements)
    Product <|.. ConcreteProductB : Realization (implements)
    Factory ..> Product : uses (Dependency / USES-A)
    ConcreteFactoryA ..> ConcreteProductA : creates (Dependency / USES-A)
    ConcreteFactoryB ..> ConcreteProductB : creates (Dependency / USES-A)
```

**Arrows in Factory Method:**
- **`Factory ◁── ConcreteFactoryA / B` (Inheritance — IS-A / extends):** Subclasses `extends` the `abstract` `Factory` to inherit shared workflow (`execute()`) and override `createProduct()`.
- **`Product ◁╌╌ ConcreteProductA / B` (Realization — IS-A / implements):** Concrete products `implements` `Product`.
- **`Factory ╌╌> Product` & `ConcreteFactoryA/B ╌╌> ConcreteProductA/B` (Dependency — USES-A):** `Factory` calls `Product` inside `execute()`, and each concrete factory returns its matching concrete product.

```java
abstract class DeliveryFactory {                               // [Factory] (abstract)
    abstract Vehicle createVehicle();                          // factory method -> [Product]
    void deliver() { createVehicle().drive(); }                // uses [Product] (Dependency — USES-A)
}
class CarFactory extends DeliveryFactory {                     // [ConcreteFactoryA] - extends Factory (Inheritance — IS-A)
    Vehicle createVehicle() { return new Car(); }              // creates [ConcreteProductA] (Dependency — USES-A)
}
// Client: DeliveryFactory f = new CarFactory(); f.deliver();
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
    AbstractFactory ..> ProductA : creates (USES-A)
    AbstractFactory ..> ProductB : creates (USES-A)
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
- **`AbstractFactory ◁╌╌ ConcreteFactory1 / 2` (Realization — IS-A / implements):** Concrete factories `implements` the `AbstractFactory` interface (unlike Factory Method's `abstract class Factory` which used Inheritance `◁──`).
- **`ProductA ◁╌╌ ProductA1 / A2` & `ProductB ◁╌╌ ProductB1 / B2` (Realization — IS-A / implements):** Each product type has its own interface implemented per family.
- **`AbstractFactory ╌╌> ProductA / ProductB` (Dependency — USES-A):** Factory methods create and return matching family pairs (`Family 1: A1 + B1`, `Family 2: A2 + B2`).

```java
interface UIFactory {                                          // [AbstractFactory]
    Button createButton();                                     // creates [ProductA] (Dependency — USES-A)
    Checkbox createCheckbox();                                 // creates [ProductB] (Dependency — USES-A)
}
class WindowsUIFactory implements UIFactory {                  // [ConcreteFactory1] - implements AbstractFactory (Family 1)
    public Button createButton()     { return new WindowsButton(); }     // [ProductA1]
    public Checkbox createCheckbox() { return new WindowsCheckbox(); }   // [ProductB1]
}
// Client: UIFactory ui = new WindowsUIFactory(); ui.createButton().render(); ui.createCheckbox().interact();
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
   - Refactor/structure the design so each channel has its own factory with shared pre-send validation/logging in a base factory.
   - Demonstrate adding a new channel (**WhatsApp**) with **zero edits** to existing factories or existing channel classes.

### Non-Functional Requirements (NFR)
1. **Open/Closed Principle (OCP in Part B):** Adding a new channel must require zero `switch` edits in the core sending workflow.
2. **Fail-Fast Validation:** Reject blank messages, blank recipients, or `null` types with clear `IllegalArgumentException`s.
3. **Scope:**
   - *In scope:* Clean OOP modeling, `enum` usage, console simulation of sending notifications.
   - *Out of scope:* Real SMTP/Twilio/FCM network calls, retries, async queues.

---

## 2. Live Example — UML Class Diagram

### Part A — Simple Factory *(Warm-Up)*

```mermaid
classDiagram
    class ChannelType {
        <<enum>>
        EMAIL
        SMS
        PUSH
    }
    class SimpleNotificationFactory {
        +create(ChannelType type)$ Notification
    }
    class Notification {
        <<interface>>
        +send(String recipient, String message) void
    }
    class EmailNotification {
        +send(String recipient, String message) void
    }
    class SmsNotification {
        +send(String recipient, String message) void
    }
    class PushNotification {
        +send(String recipient, String message) void
    }

    SimpleNotificationFactory ..> ChannelType : uses (USES-A)
    SimpleNotificationFactory ..> Notification : creates (Dependency / USES-A)
    Notification <|.. EmailNotification : Realization (implements)
    Notification <|.. SmsNotification : Realization (implements)
    Notification <|.. PushNotification : Realization (implements)
```

### Part B — Factory Method *(True OCP + WhatsApp)*

```mermaid
classDiagram
    class NotificationFactory {
        <<abstract>>
        #createNotification()* Notification
        +sendNotification(String recipient, String message) void
    }
    class EmailNotificationFactory {
        #createNotification() Notification
    }
    class SmsNotificationFactory {
        #createNotification() Notification
    }
    class PushNotificationFactory {
        #createNotification() Notification
    }
    class WhatsAppNotificationFactory {
        #createNotification() Notification
    }
    class Notification {
        <<interface>>
        +send(String recipient, String message) void
    }
    class EmailNotification {
        +send(String recipient, String message) void
    }
    class SmsNotification {
        +send(String recipient, String message) void
    }
    class PushNotification {
        +send(String recipient, String message) void
    }
    class WhatsAppNotification {
        +send(String recipient, String message) void
    }

    NotificationFactory <|-- EmailNotificationFactory : Inheritance (extends)
    NotificationFactory <|-- SmsNotificationFactory : Inheritance (extends)
    NotificationFactory <|-- PushNotificationFactory : Inheritance (extends)
    NotificationFactory <|-- WhatsAppNotificationFactory : Inheritance (extends)
    Notification <|.. EmailNotification : Realization (implements)
    Notification <|.. SmsNotification : Realization (implements)
    Notification <|.. PushNotification : Realization (implements)
    Notification <|.. WhatsAppNotification : Realization (implements)
    NotificationFactory ..> Notification : uses (Dependency / USES-A)
    EmailNotificationFactory ..> EmailNotification : creates (USES-A)
    SmsNotificationFactory ..> SmsNotification : creates (USES-A)
    PushNotificationFactory ..> PushNotification : creates (USES-A)
    WhatsAppNotificationFactory ..> WhatsAppNotification : creates (USES-A)
```

**Design Choices Locked In:**
- **Uniform Factory Override:** Base `abstract NotificationFactory` declares `# createNotification(): Notification` and every concrete factory overrides that exact same method name (polymorphism works without knowing the channel).
- **Shared Workflow in Base Factory:** `NotificationFactory.sendNotification(recipient, message)` owns the common pre-send validation + logging, then delegates `createNotification().send(recipient, message)` to subclasses.
- **Stateless Products & Fail-Fast Validation:** Concrete `Notification` classes stay stateless (`send(recipient, message)`), and `null` types, blank inputs, or missing `@` fail immediately with `IllegalArgumentException`.

---

## 3. Live Example — Sample Java Code

- **Simple Factory (Part A):** [SimpleFactory.java](./simple-factory/SimpleFactory.java) *(compiled & tested with `javac` + `java -ea SimpleFactory`)*
- **Factory Method (Part B):** [FactoryMethod.java](./factory-method/FactoryMethod.java) *(compiled & tested with `javac` + `java -ea FactoryMethod`)*

**Core Wiring Snapshot (Quick Revision):**
```java
// Part A: Simple Factory (static switch + null guard)
static Notification create(ChannelType type) {
    if (type == null) throw new IllegalArgumentException("Channel type cannot be null");
    return switch (type) {
        case EMAIL -> new EmailNotification();
        case SMS   -> new SmsNotification();
        case PUSH  -> new PushNotification();
    };
}

// Part B: Factory Method (shared workflow in base; subclasses only instantiate)
abstract class NotificationFactory {
    protected abstract Notification createNotification();
    public void sendNotification(String toUser, String msg) {
        Notification.checkIsNull(toUser, "Recipient");
        Notification.checkIsNull(msg, "Message");
        createNotification().sendMessage(toUser, msg);     // USES-A (local var only)
    }
}
class EmailNotificationFactory extends NotificationFactory {
    private final String fromUser;
    protected Notification createNotification() { return new EmailNotification(fromUser); }
}
```

---

## 4. Revision Takeaways

1. **When to Spot Factory:** Whenever your code repeats `if-else` / `switch` blocks doing `new Email...()` or `new Sms...()` — move object creation into a Factory so callers never write `new ConcreteClass()`.
2. **Factory vs. Strategy *(Classic Interview Q)*:** Both use an `interface` + concrete classes, **but** Factory is about **creating objects** (`USES-A` — no field stored), while Strategy is about **swapping behavior at runtime** (`HAS-A` — stored as a field + setter). Real apps often use both together.
3. **Simple Factory vs. Factory Method *(+ OCP)*:** Use **Simple Factory** (1 `switch`) for a small fixed list; use **Factory Method** when channels need different constructor configs (like `fromEmail` vs Push's zero-arg) or when new channels like **WhatsApp** must plug in with **zero edits** to existing classes.
4. **Is the Base Wrapper Optional?** Yes — put a shared workflow (`sendNotification` for validation/logging) in an `abstract` base Factory when all channels share those steps; if there is **no** shared workflow, use a plain `interface` with just `createNotification()` (or a Simple Factory if types are fixed).
