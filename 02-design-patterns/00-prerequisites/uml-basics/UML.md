# 00 — UML Class Diagram Notation & Arrows Cheat Sheet

Quick reference for reading and drawing every UML Class Diagram in this repository.

---

## 1. Class Box Notation

| Symbol / Stereotype | Meaning | Java Equivalent |
| :--- | :--- | :--- |
| `+` | Public | `public` |
| `-` | Private | `private` |
| `#` | Protected | `protected` |
| `~` | Package-private | *(no modifier)* |
| `underline` / `$` | Static member (`-instance$`, `+getInstance()$`) | `static` |
| `<<interface>>` | Interface (contract only) | `interface PaymentStrategy` |
| `<<abstract>>` | Abstract class (partial state/code) | `abstract class Vehicle` |
| `<<enum>>` | Fixed set of constants | `enum OrderStatus` |
| `List~T~` | Generic type in Mermaid | `List<T>` |

---

## 2. All 6 UML Relationship Arrows

| Relationship | Visual Arrow | Mermaid | Meaning | Java Equivalent | Example |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Realization** *(IS-A / implements)* | `◁╌╌` Dashed line + hollow triangle | `A <\|.. B` | `B` fulfills contract `A` | `class B implements A` | `PaymentStrategy <\|.. UpiPayment` |
| **Inheritance** *(IS-A / extends)* | `◁──` Solid line + hollow triangle | `A <\|-- B` | `B` is-a specialized `A` | `class B extends A` | `Vehicle <\|-- Car` |
| **Composition** *(Strong HAS-A)* | `◆──` Solid line + **filled** diamond | `A *-- B` | Strong `has-a` (`A` owns `B`'s lifecycle) | `private final List<B> items = new ArrayList<>();` | `House *-- Room` |
| **Aggregation** *(Weak HAS-A)* | `◇──` Solid line + **hollow** diamond | `A o-- B` | Weak `has-a` (`B` can exist without `A`) | Passed via constructor / setter | `Team o-- Player` |
| **Association** *(HAS-A / knows-a)* | `──>` Solid line + open arrow | `A --> B` | `A` knows/holds a reference to `B` | `private B ref;` | `Order --> User` |
| **Dependency** *(USES-A)* | `╌╌>` Dashed line + open arrow | `A ..> B` | `A` uses `B` temporarily | Method parameter or local var `void f(B b)` | `ReportService ..> PdfExporter` |

---

## 3. Visual Reference Diagram

```mermaid
classDiagram
    class House
    class Room
    class Team
    class Player
    class Vehicle
    class Car
    class Flyable {
        <<interface>>
        +fly() void
    }
    class Bird {
        +fly() void
    }
    class Order
    class User
    class ReportService {
        +export(PdfExporter exporter) void
    }
    class PdfExporter

    House *-- Room : Composition (◆ strong has-a)
    Team o-- Player : Aggregation (◇ weak has-a)
    Vehicle <|-- Car : Inheritance (extends)
    Flyable <|.. Bird : Realization (implements)
    Order --> User : Association (HAS-A / field ref)
    ReportService ..> PdfExporter : Dependency (USES-A / method param)
```

---

## 4. Java Code for Each Arrow

```java
// 1. Realization (<|..) — class implements interface
interface Flyable { void fly(); }
class Bird implements Flyable {
    public void fly() { System.out.println("Flap wings"); }
}

// 2. Inheritance (<|--) — subclass extends parent class
class Vehicle { int speed; }
class Car extends Vehicle { int doors; }

// 3. Composition (*--) — parent creates & owns child lifecycle (strong has-a)
class House {
    private final List<Room> rooms = List.of(new Room("Kitchen"), new Room("Bedroom"));
}

// 4. Aggregation (o--) — child passed in from outside, lives independently (weak has-a)
class Team {
    private final List<Player> players;
    Team(List<Player> players) { this.players = players; }
}

// 5. Association (-->) — holds a reference to another object as a field
class Order {
    private final User user;
    Order(User user) { this.user = user; }
}

// 6. Dependency (..>) — uses another class temporarily via method parameter (not a field)
class ReportService {
    void export(PdfExporter exporter) { exporter.write(); }
}
```

---

## 5. Common Confusions (1-Line Rule)

- **Realization (`<|..`) vs Inheritance (`<|--`):** `implements` an interface (contract only, dashed) vs `extends` a class (inherits fields/code, solid).
- **Composition (`*--`) vs Aggregation (`o--`):** If the parent dies, does the child die too? **Yes** = Composition (`House` → `Room`); **No** = Aggregation (`Team` → `Player`).
- **Association (`-->`) / Aggregation (`o--`) vs Dependency (`..>`):** **The Field Test:**
  - **Field** *(class / instance variable declared inside the class, outside any method — e.g. `private B b;`)* = **HAS-A** (Association / Aggregation / Composition).
  - **Local variable / parameter / return type** *(declared inside a method, e.g. `void f(B b)` or `B b = Singleton.getInstance();` inside `main()`)* = **USES-A** (Dependency `..>`).
- **Plain Association (`-->`) vs Diamond (`o--` / `*--`):** Diamonds are **only for Whole–Part** relationships (`House` ◆── `Room`, `Team` ◇── `Player`). When a class simply holds a reference to another object or **itself** (e.g., `Order ──> User` or `Singleton ──> Singleton` holding its own `static instance`), use a plain **Association (`──>`)** with **no diamond**.
