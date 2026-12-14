# P12 — Composite Pattern: Lesson & UML

> **Topic:** Structural Design Pattern — Composite *(Recursive Part-Whole Trees)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Structural Design Pattern *(composes objects into tree structures to represent part-whole hierarchies so clients treat individual items and nested containers uniformly)*

**Definition:** Compose objects into tree structures to represent part-whole hierarchies, allowing clients to treat individual leaf objects and nested composite containers uniformly through a single shared interface.

> **Mental Model (How to Think):** Think of **delivery boxes containing products and smaller boxes** (or a company org chart). Both a single item (`Leaf`) and a box (`Composite`) answer the same question (`IS-A` `Component`): a `Leaf` returns its own value directly, while a `Composite` loops over its `List<Component>` children (`HAS-A` — **Shape B**) and recursively combines their answers.

| Variant | Where `add`/`remove` Live | Trade-off & Interview Choice |
| :--- | :--- | :--- |
| **1. Safety (Recommended in Java)** | Declared **only on `Composite`**; `Component` holds only shared operations (`operation()`) | Compile-time safe (`Leaf` cannot accidentally call `add()`), preserves ISP/LSP |
| **2. Transparency (Classic GoF)** | Declared on **`Component`**; `Leaf` throws `UnsupportedOperationException` | Uniform tree-building API, but pushes bugs to runtime and violates ISP/LSP |

**Core Participants:**
- **`Component` (`<<interface>>`):** Declares the common operation(s) shared by both individual leaves and nested containers.
- **`Leaf`:** Represents end objects in the tree with no children; executes `operation()` directly.
- **`Composite`:** Implements `Component` (`IS-A`), holds `- children : List<Component>` (`Aggregation — Weak HAS-A`), manages child `add`/`remove`, and implements `operation()` by delegating recursively to every child.

**When to use:**
- **When:** Your domain forms a **recursive tree (part-whole hierarchy)** and callers should run the same operation (`getSize()`, `getPrice()`, `render()`, `evaluate()`) on a single item or an entire nested subtree without `instanceof` checks.
  - **Example:** Order packaging boxes (products inside nested boxes), company org charts (employees under nested departments), UI widget trees (buttons inside nested panels), arithmetic expression trees, and file/folder hierarchies.
- **When NOT to use:** Your structure is a flat 1-level list (no nesting), or leaves and containers share almost no meaningful common operations.

**SOLID Principles Enforced:**
- **SRP (Single Responsibility Principle — *One class, one reason to change*):** `Leaf` owns atomic item behavior while `Composite` owns child management and recursive aggregation.
- **OCP (Open/Closed Principle — *Open for extension, closed for modification*):** Adding a new `Leaf` or `Composite` type requires zero edits to existing containers or client traversal code.
- **LSP (Liskov Substitution Principle — *Subtypes must be substitutable for their base type*):** In the Safety variant, any `Leaf` or `Composite` can replace `Component` cleanly without surprise `UnsupportedOperationException` traps.
- **ISP (Interface Segregation Principle — *No client should depend on methods it does not use*):** Keeping `add`/`remove` off `Component` avoids forcing `Leaf` to implement child-mutation methods.
- **DIP (Dependency Inversion Principle — *Depend on abstractions, not concretions*):** `Composite` holds `List<Component>` (not concrete classes), enabling arbitrary nesting depth.

### Standard GoF Composite UML (Safety Variant)

```mermaid
classDiagram
    class Component {
        <<interface>>
        +operation() void
    }
    class Leaf {
        +operation() void
    }
    class Composite {
        -children List~Component~
        +add(c Component) void
        +remove(c Component) void
        +operation() void
    }

    Component <|.. Leaf : Realization (implements)
    Component <|.. Composite : Realization (implements)
    Composite o-- Component : Aggregation (Weak HAS-A, 0..*)
```

**Arrows in Standard Composite UML:**
- **`Component ◁╌╌ Leaf` (Realization — IS-A / implements):** A leaf implements the shared `Component` contract directly.
- **`Component ◁╌╌ Composite` (Realization — IS-A / implements):** A container also implements `Component`, so it can live inside another `Composite` or be passed to any client expecting `Component`.
- **`Composite ◇──> Component` (Aggregation — Weak HAS-A, `0..*`):** `Composite` holds a list of child `Component` references (each child may be either a `Leaf` or another nested `Composite`). Having **both** `IS-A` and `HAS-A` toward `Component` enables arbitrary recursive trees.

```java
interface CartItem { double getPrice(); }                              // [Component]

class Product implements CartItem {                                  // [Leaf] implements [Component]
    private final double price;
    Product(double price) { this.price = price; }
    public double getPrice() { return price; }
}
class GiftBox implements CartItem {                                  // [Composite] implements [Component]
    private final java.util.List<CartItem> items = new java.util.ArrayList<>(); // Aggregation (Weak HAS-A) to [Component]
    public void add(CartItem item) { items.add(item); }
    public void remove(CartItem item) { items.remove(item); }
    public double getPrice() { return items.stream().mapToDouble(CartItem::getPrice).sum(); }
}

// Client usage (what happens behind the scenes):
GiftBox innerBox = new GiftBox();
innerBox.add(new Product(150.0));
GiftBox rootBox = new GiftBox();
rootBox.add(new Product(50.0));
rootBox.add(innerBox);                 // nests Composite inside Composite!
rootBox.getPrice();                    // recursively sums 50.0 + innerBox (150.0) -> 200.0
```

---

## 1. Live Example — Problem Statement & Requirements

**Design an In-Memory Recursive File & Folder System.**

You need to model an in-memory storage hierarchy made of individual files and nested folders. A folder can contain both files and other folders to any depth, and callers must be able to query total storage size and print an indented tree view uniformly on any entry without checking its concrete type.

### Functional Requirements (FR)
1. **Individual File Entries:**
   - Every file has a non-blank name and a non-negative size in bytes.
   - Querying its size returns its own byte size; listing it prints its name (and size) at the requested indentation level.
2. **Container Folders:**
   - Every folder has a non-blank name and can hold zero or more child entries (individual files or nested folders to arbitrary depth).
   - Folders support dynamically adding a child entry and removing an existing child entry.
3. **Uniform Recursive Operations (Zero Type-Casting):**
   - **Total Size Calculation:** Calling the size operation on any entry returns its byte size — for a folder, this is the recursive sum of all direct and nested descendants (an empty folder returns `0`).
   - **Indented Tree Listing:** Calling the listing operation on any entry displays the hierarchy cleanly with consistent indentation per nesting level (for example, 2 spaces per depth level).
   - Client code must call both operations through one shared abstraction with zero `instanceof` checks.
4. **Zero-Edit Extensibility:**
   - Adding a new entry type later (such as a shortcut/symlink or compressed archive) must require **zero edits** to existing container logic or client traversal code.

### Non-Functional Requirements (NFR)
1. **Compile-Time Safety:**
   - Follow the **Safety** Composite variant: adding or removing children must only be exposed on containers, preventing callers from trying to add children to an individual file at compile time.
2. **Defensive Validation & Edge Cases:**
   - Reject `null`/blank names, negative file sizes, `null` child additions, and direct self-containment (adding a folder into itself) with clear exceptions (`IllegalArgumentException`).
   - Handle empty folders gracefully (total size `0`, listing prints the folder line without crashing).
3. **Pure OOP (Single-Threaded Focus):**
   - Focus cleanly on `IS-A` + `HAS-A` recursive composition and tree traversal — no real disk I/O (`java.io.File`), path-string parsing, or multithreading needed.
4. **Scope:**
   - *In scope:* Common entry abstraction, individual file leaf, container folder, and a `main` driver verifying: a 3-level nested tree (including an empty folder), total recursive size calculation, indented tree display, dynamic child removal + updated size check, and invalid-input guards.
   - *Out of scope:* OS file I/O, Unix shell command parsing, permissions, or persistence.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class Client {
        +main(args String[]) void
    }
    class FileSystemNode {
        <<interface>>
        +getName() String
        +getSize() long
        +listDown(depth int) void
    }
    class File {
        -name String
        -size long
        +File(name String, size long)
        +getName() String
        +getSize() long
        +listDown(depth int) void
    }
    class Folder {
        -name String
        -children List~FileSystemNode~
        +Folder(name String)
        +add(node FileSystemNode) void
        +remove(node FileSystemNode) void
        +getName() String
        +getSize() long
        +listDown(depth int) void
    }

    Client ..> FileSystemNode : Dependency (USES-A)
    FileSystemNode <|.. File : Realization (implements)
    FileSystemNode <|.. Folder : Realization (implements)
    Folder o-- FileSystemNode : Aggregation (Weak HAS-A, 0..*)
```

**Design Notes:**
- **Safety Variant (`add`/`remove` only on `Folder`):** Keeping child-management methods off `FileSystemNode` makes adding a child to a `File` a compile-time error and keeps `File` clean (ISP/LSP).
- **Recursive `getSize()` returning `long`:** `File.getSize()` returns its own byte count directly; `Folder.getSize()` sums `child.getSize()` across `children` (empty folder cleanly returns `0`).
- **Indented Tree Listing (`listDown(int depth)`):** Each node prints `"  ".repeat(depth)` + its name/details, and `Folder` recursively calls `child.listDown(depth + 1)` — zero `instanceof` checks anywhere.
- **Defensive Guards:** Reject `null`/blank names, negative file sizes (`size < 0`), `null` children, and direct/ancestor cycle insertion (at minimum `node == this`; bonus: checking if `node` is an ancestor or contains `this`) with `IllegalArgumentException`.
- **Zero-Edit OCP Extensibility:** Adding a new node type (e.g., `Shortcut` or `ZipArchive`) means implementing `FileSystemNode` — zero edits to `Folder` or `Client`.

---

## 3. Live Example — Sample Java Code

**Verified Source:** [CompositeDemo.java](./CompositeDemo.java) *(compiled with `javac` & verified all assertions + cycle guards with `java -ea`)*

**Core Wiring Snapshot:**
```java
class Folder implements FileSystemNode {
    private final List<FileSystemNode> children = new ArrayList<>();
    private final String name;

    public long getSize() {
        long total = 0L;
        for (FileSystemNode child : children) total += child.getSize(); // recursive sum (0 if empty)
        return total;
    }

    public void listDown(int depth) {
        System.out.println("%s+ %s/ (%d B)".formatted("  ".repeat(depth), name, getSize()));
        for (FileSystemNode child : children) child.listDown(depth + 1);
    }

    public void add(FileSystemNode node) {
        if (node == null) throw new IllegalArgumentException("Child node cannot be null");
        if (node == this || (node instanceof Folder && ((Folder) node).containsNode(this)))
            throw new IllegalArgumentException("Cycle detected"); // DFS checks all descendants (root1->root2->root3->root1)
        children.add(node);
    }
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Use Composite (`Shape B`: `IS-A` + `HAS-A` `List<Component>`) when a domain forms a **recursive part-whole tree** (files/folders, order boxes, org charts, UI trees) and callers must invoke uniform operations (`getSize()`, `listDown()`) with zero `instanceof` checks.
- **Design Trap:** Storing a manual `size` field on `Folder` instead of computing recursively from `children`, or omitting **cycle guards** — `node == this || (node instanceof Folder && ((Folder) node).containsNode(this))` runs a recursive DFS across all descendants so direct (`docs -> docs`) and multi-level loops (`root1 -> root2 -> root3 -> root1`) are rejected before causing `StackOverflowError`.
- **Vs. Confused Pattern:** **Decorator (P06)** wraps **one** inner object (`1` reference) to stack extra behavior; **Composite (P12)** holds **many** children (`0..*` `List<Component>`) to aggregate or traverse a recursive tree.
- **OCP Follow-Up:** Adding a new node type (e.g., `Shortcut` or `ZipArchive`) means implementing `FileSystemNode` — zero edits to `Folder` or client traversal code.
