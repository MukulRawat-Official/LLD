# 🏗️ Java Low-Level Design (LLD) — SDE-2 Mastery Repository

Welcome to your scratch-to-SDE-2 Java LLD workspace. Every pattern and interview problem in this repository is **typed from scratch in Java**, paired with **GitHub-native Mermaid UML Class Diagrams**, and exportable to **PDF revision sheets**.

👉 **Start by checking [AIM.md](./AIM.md) for your progress tracker and timeline.**

---

## 📂 Repository Structure

```text
LLD/
├── AIM.md                      # North Star, realistic timeline & master checklist
├── README.md                   # Complete syllabus, Java guide, UML syntax & commands
├── AGENTS.md                   # Compact AI tutor rules (saves tokens & enforces review-only mode)
├── .agents/skills/             # On-demand Antigravity skills (Tutor, UML->PDF, Mock Interviewer)
├── learning-md/                # Compact session logs & Java/LLD micro-notes (low-token continuity)
├── 01-java-for-lld/            # Phase 1: 6 hands-on Java & Concurrency mini-labs
├── 02-design-patterns/         # Phase 2: 16 Design Patterns solved via interview prompts + UML.md
├── 03-lld-problems/            # Phase 3: 18 full SDE-2 LLD problems + concurrency + UML.md
├── uml-pdfs/                   # Exported PDF UML revision sheets (viewable offline & on GitHub)
└── scripts/
    └── export_uml_pdf.py       # 1-command Markdown Mermaid -> PDF exporter
```

---

## ☕ What You Need to Learn in Java (Strictly for LLD)

You do **not** need Spring Boot, Hibernate, Maven internals, or JVM garbage-collector tuning to crack SDE-2 LLD rounds. You only need **clean core Java + concurrency**:

| Module | Exact Java Concepts Covered | Where It Shows Up in LLD |
| :--- | :--- | :--- |
| **J1. Core Classes** | `package`, `class`, fields (`private`), constructors, `this`, getters, `static`, `final` | Every entity (`User`, `Ticket`, `ParkingSpot`) |
| **J2. Contracts & OOP** | `interface`, `abstract class`, `implements` vs `extends`, `@Override`, Composition (`has-a`) | Strategy, Decorator, Factory, Dependency Inversion |
| **J3. Enums & Value Types** | `enum` (with constructors/methods!), `equals()`, `hashCode()`, `toString()`, `UUID` | `VehicleType`, `OrderStatus`, `SpotType`, Map keys |
| **J4. Collections** | `List`/`ArrayList`, `Map`/`HashMap`/`LinkedHashMap`, `Set`/`HashSet`, `Deque`/`ArrayDeque`, `PriorityQueue` + `Comparator` | In-memory repositories, LRU Cache, Splitwise heaps, Snake & Ladder turns |
| **J5. Exceptions & Generics** | `RuntimeException` subclasses, `<T>`, `<K, V>`, `Optional<T>`, basic lambdas (`k -> new ArrayList<>()`) | Generic `Cache<K,V>`, clean fail-fast domain errors |
| **J6. SDE-2 Concurrency** | `synchronized`, `volatile`, `ConcurrentHashMap` (`compute`, `putIfAbsent`), `AtomicInteger`, `ReentrantLock` (`tryLock`) | Thread-safe Singleton, BookMyShow seat lock, Rate Limiter, Parking gates |

### ⚡ Java Prerequisites Quick-Ref (C++ / Python → Java)

- **String Formatting (No `f"..."` in Java):** Use `"...".formatted(...)` (Java 15+) or `System.out.printf(...)` with specifiers:
  - `%s` string/object, `%d` integer, `%.2f` decimal, `%b` boolean, `%n` newline
  - Example: `"Ticket#%d [%s, paid=%b]".formatted(ticketId, plateNumber, paid)`
- **Access Modifiers (No `public:` / `private:` blocks like C++):** Put `private`, `protected`, or `public` on **every** field and method. Omitting it defaults to *package-private* (not `private`), so always write `private` explicitly on fields.
- **File Naming Rule:** A `public class Foo` **must** live in `Foo.java`, and Java class names cannot start with a digit or contain spaces/hyphens—so numbered topics use numbered folders like `1-classes-and-encapsulation/ClassesAndEncapsulation.java`.

---

## 🧩 All 16 Design Patterns (Coder Army List → Java Implementation Map)

Instead of memorizing toy `Foo`/`Bar` classes, you will implement each pattern by solving a mini interview prompt:

| # | Pattern | Category | Interview Prompt You Will Code | Key SDE-2 Takeaway |
| :- | :--- | :--- | :--- | :--- |
| 01 | **Strategy** | Behavioral | Checkout with UPI / Card / Crypto + Dynamic Surge Pricing | Swap algorithms at runtime without `if-else` |
| 02 | **Factory** *(Simple, Method, Abstract)* | Creational | Notification Sender & Cross-Platform Payment/UI Family | Decouple object creation from business logic |
| 03 | **Singleton** | Creational | Thread-Safe `AppConfig` & `ConnectionPool` | `volatile` + Double-Checked Locking vs `enum` Singleton |
| 04 | **Builder** | Creational | Immutable `HttpRequest` / Custom `PizzaOrder` | Step-by-step construction + validation before `.build()` |
| 05 | **Observer** | Behavioral | Amazon "Notify Me" Restock Alert / Stock Ticker | One-to-many event push without tight coupling |
| 06 | **Decorator** | Structural | Coffee / Burger Billing with Stackable Extra Cheese/Shot | Wrap objects dynamically (`has-a` + `is-a` same interface) |
| 07 | **Adapter** | Structural | Plugging 3rd-Party `RazorpaySDK` into `PaymentGateway` | Make incompatible interfaces work together |
| 08 | **Facade** | Structural | `OrderCheckoutFacade` hiding Inventory, Payment & Invoice | Simple entry point over a complex subsystem |
| 09 | **Command** | Behavioral | Smart Remote / Text Editor with `execute()` & `undo()` | Encapsulate requests as objects + undo history stack |
| 10 | **Template Method** | Behavioral | `DataExporter` / `PaymentFlow` (`validate -> debit -> notify`) | Lock algorithm skeleton in `abstract` base class |
| 11 | **Iterator** | Behavioral | Custom Playlist / Tree / Paginated Feed Iterator | Traverse collections without exposing internal structure |
| 12 | **Composite** | Structural | Unix File & Directory `getSize()` / `ls()` | Treat leaf (`File`) and group (`Directory`) uniformly |
| 13 | **Proxy** | Structural | Role-Checked & Cached `DocumentServiceProxy` | Control access, lazy-load, or cache transparently |
| 14 | **Chain of Responsibility** | Behavioral | ATM `₹500 -> ₹200 -> ₹100` Dispenser / HTTP Auth Filter | Pass request along handlers until processed |
| 15 | **State** | Behavioral | Vending Machine / Order State (`CREATED -> PAID -> SHIPPED`) | Each state class owns its allowed transitions |
| 16 | **Bridge** | Structural | `AlertNotification` / `PromoNotification` × `Email` / `SMS` / `Push` | Split 2 orthogonal hierarchies ($M + N$ classes instead of $M \times N$) |

---

## 🏛️ 18 SDE-2 LLD Case Studies (What Interviewers Actually Evaluate)

In an SDE-2 45–60 minute round, interviewers grade you on **5 pillars**:
1. **Requirement Clarification (5 mins):** Scope boundaries, scale assumptions, concurrency hotspots.
2. **Core Entities & UML Relationships (10 mins):** Clean separation of *Entities*, *Strategies*, *Repositories/Managers*, and *States*.
3. **Working, Extensible Java Code (25 mins):** Interfaces where variation happens, no God classes, SOLID adherence.
4. **Concurrency & Edge Cases (5–10 mins):** Race conditions (two users booking Seat A1 simultaneously!) solved with fine-grained locks rather than locking the entire system.
5. **Follow-Up Extensibility (5 mins):** *"Now add coupon codes / electric vehicle charging spots"* — requires adding 1 class, modifying 0 core logic.

*(See [AIM.md](./AIM.md#phase-3-18-sde-2-lld-interview-systems-03-lld-problems) for the full 18-problem list across Tiers 1–4.)*

---

## 📐 UML Class Diagrams (GitHub Native + PDF Export)

We use **Mermaid `classDiagram`** inside `.md` files because:
1. **GitHub renders them automatically** in the browser — zero images to go stale!
2. **Version-controlled plain text** right next to your `.java` files.
3. **1-Command PDF Export** into `uml-pdfs/` for quick pre-interview revision.

### Essential UML Arrow Cheat Sheet (Memorize These 6!)

| Relationship | Meaning | Java Equivalent | Mermaid Syntax |
| :--- | :--- | :--- | :--- |
| **Realization (Implements)** | `CardPayment` implements `PaymentStrategy` | `class A implements B` | `B <\|.. A` |
| **Inheritance (Extends)** | `Car` is-a `Vehicle` | `class A extends B` | `B <\|-- A` |
| **Composition (Strong Has-A)** | `Building` owns `Floor` (Floor dies with Building) | `private final List<Floor> floors = ...` | `Building *-- Floor` |
| **Aggregation (Weak Has-A)** | `Team` has `Player` (Player exists independently) | Passed via constructor/setter | `Team o-- Player` |
| **Association (Uses/Knows)** | `Order` references `User` | Field reference `private User user;` | `Order --> User` |
| **Dependency (Transient)** | `OrderService` uses `PdfGenerator` in a method param | Method parameter / local variable | `OrderService ..> PdfGenerator` |

### Example Mermaid UML Block

```mermaid
classDiagram
    class PaymentStrategy {
        <<interface>>
        +pay(double amount) boolean
    }
    class UpiPayment {
        -String vpa
        +pay(double amount) boolean
    }
    class CardPayment {
        -String cardNumber
        +pay(double amount) boolean
    }
    class CheckoutService {
        -PaymentStrategy strategy
        +setStrategy(PaymentStrategy s) void
        +checkout(double amount) boolean
    }

    PaymentStrategy <|.. UpiPayment
    PaymentStrategy <|.. CardPayment
    CheckoutService o-- PaymentStrategy : uses
```

### Export Any `UML.md` (or All UMLs) to PDF

From `d:\Learning\LLD`:

```powershell
# Export a single Markdown file with Mermaid diagrams to uml-pdfs/<name>.pdf
python scripts/export_uml_pdf.py README.md --out uml-pdfs/00-uml-cheatsheet.pdf

# Export ALL pattern & problem UML.md files into one master PDF handbook
python scripts/export_uml_pdf.py --all
```

---

## 🛠️ Daily Commands Cheat Sheet (PowerShell in `d:\Learning\LLD`)

### Compile & Run a Java Package
```powershell
# Compile a specific module/problem into out/
javac -d out 02-design-patterns/01-strategy/*.java

# Run (with Java assertions enabled via -ea)
java -ea -cp out Main
```

### Push Progress & PDFs to GitHub
```powershell
# One-time link to your empty GitHub repository:
git remote add origin https://github.com/<your-username>/<your-repo>.git

# After any study session:
git add .
git commit -m "Complete P01 Strategy pattern + UML PDF"
git push -u origin main
```
