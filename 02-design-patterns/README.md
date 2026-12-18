# 02 — 16 Design Patterns

> **Mode: Learning Style** — Brainstorm requirements & draw UML first, code from scratch with helpful hints when stuck, and fill in any skipped edge cases or design takeaways afterward for complete understanding.

| # | Pattern | Category | Practice Prompt |
| :- | :--- | :--- | :--- |
| 00 | [**Prerequisites**](./00-prerequisites/uml-basics/UML.md) | Reference | [UML Basics](./00-prerequisites/uml-basics/UML.md), [Java & Machine Coding Handbook](./00-prerequisites/java-lld-handbook/README.md) & [Java LLD Interview Q&A](./00-prerequisites/java-lld-interview-qa/README.md) |
| 01 | [**Strategy**](./01-strategy/UML.md) | Behavioral | E-Commerce Checkout (UPI / Card / Wallet + Runtime Switching) |
| 02 | [**Factory**](./02-factory/UML.md) | Creational | Multi-Channel Notification Sender (Simple Factory + Factory Method) |
| 03 | [**Singleton**](./03-singleton/UML.md) | Creational | Thread-Safe `AppConfig` / `ConnectionPool` (DCL + Enum) |
| 04 | [**Builder**](./04-builder/UML.md) | Creational | Immutable `HttpRequest` / Meal Builder with Validation |
| 05 | [**Observer**](./05-observer/UML.md) | Behavioral | Stock Alert / "Notify Me" Restock System |
| 06 | [**Decorator**](./06-decorator/UML.md) | Structural | Coffee / Pizza Billing with Stackable Add-ons |
| 07 | [**Adapter**](./07-adapter/UML.md) | Structural | Wrapping 3rd-Party Payment SDK behind clean interface |
| 08 | [**Facade**](./08-facade/UML.md) | Structural | 1-Click `OrderCheckoutFacade` Orchestrator |
| 09 | [**Command**](./09-command/UML.md) | Behavioral | Smart Remote / Editor with `execute()` & `undo()` |
| 10 | [**Template Method**](./10-template-method/UML.md) | Behavioral | Standardized Settlement / Data Export Pipeline |
| 11 | [**Iterator**](./11-iterator/UML.md) | Behavioral | Custom Playlist / Paginated Feed Traversal |
| 12 | [**Composite**](./12-composite/UML.md) | Structural | Recursive File & Folder System (`getSize()`, `ls()`) |
| 13 | **Proxy** | Structural | Role-Checked & Cached Service Proxy |
| 14 | [**Chain of Responsibility**](./14-chain-of-responsibility/UML.md) | Behavioral | API Request Security & Validation Pipeline |
| 15 | [**State**](./15-state/UML.md) | Behavioral | E-Commerce Order Lifecycle State Machine |
| 16 | **Bridge** | Structural | Notification Type × Delivery Channel |

## UML Arrow Cheat Sheet (Mermaid `classDiagram`)

| Relationship | Meaning | Java Equivalent | Mermaid Syntax |
| :--- | :--- | :--- | :--- |
| **Realization** | Implements interface | `class A implements B` | `B <\|.. A` |
| **Inheritance** | Extends class | `class A extends B` | `B <\|-- A` |
| **Composition** | Strong `has-a` (owns lifecycle) | `private final List<B> items` | `A *-- B` |
| **Aggregation** | Weak `has-a` (passed in) | Injected via constructor/setter | `A o-- B` |
| **Association** | Field reference | `private B ref;` | `A --> B` |
| **Dependency** | Method param / local var | `void f(B b)` | `A ..> B` |
