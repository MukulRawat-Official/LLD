# P10 — Template Method Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Template Method *(Fixed Algorithm Skeleton with Pluggable Steps & Hooks)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(locks the fixed sequence of an algorithm in an abstract parent class while delegating variable steps to subclasses)*

**Definition:** Define a `final` template method in an `abstract` base class that orchestrates an invariant step order, delegating mandatory variable steps to `protected abstract` methods and optional customization points to `protected` hook methods.

> **Mental Model (How to Think):** **Hollywood Principle ("Don't call us, we'll call you")** — the `abstract` base class owns the assembly-line sequence (`final` template method) and shared guardrails, while each subclass only fills in the specific stations where it varies without ever reordering or skipping steps (**Shape D — Clean Flow**).

### Step Types Inside `AbstractClass`

| Method Type | Java Signature | Who Owns It | Purpose |
| :--- | :--- | :--- | :--- |
| **Template Method** | `public final void run()` | Base class (locked) | Orchestrates the exact fixed step sequence |
| **Concrete Fixed Step** | `private` / `protected final` | Base class (locked) | Shared validation, setup, or cleanup invariants |
| **Primitive Operation** | `protected abstract` | Subclass (mandatory) | Core variable step every child must implement |
| **Hook Method** | `protected void hook()` | Base default + optional override | Safe default (no-op or `false`); child overrides only if needed |

**When to use:**
- **When:** Multiple workflows follow the **same fixed step sequence** (`validate -> prepare -> transform -> cleanup/audit`), where only 1–3 inner steps differ per variant and you want shared invariants in one place.
  - **Example:** Data/report exporters (`CSV`, `JSON`, `XML`), payment settlement pipelines, `HttpServlet.service()` calling `doGet()` / `doPost()`, or unit test lifecycles (`setUp -> runTest -> tearDown`).
- **When NOT to use:** When algorithms do not share a fixed step skeleton or must be swapped dynamically on the same object at runtime — prefer **Strategy** (`HAS-A` composition) over inheritance.

**Key Design Nuances to Watch:**
- **Lock the skeleton with `final`:** Mark the template method `final` so no subclass can override it and accidentally reorder or skip validation/cleanup steps.
- **Keep inner steps `protected` (not `public`):** External callers should only see and call the single `final` template method; exposing inner steps lets callers invoke steps out of order.
- **Keep shared invariants and small hooks in the base:** Put common guardrails and cleanup (`try / finally` if needed) in the parent, and avoid forcing subclasses to implement bloated lists of `abstract` methods when an optional `protected` hook with a safe default works better.

### Standard GoF Template Method UML

```mermaid
classDiagram
    class Client {
        +run(template AbstractClass) void
    }
    class AbstractClass {
        <<abstract>>
        +final templateMethod() void
        #commonStep() void
        #abstract stepOne() void
        #abstract stepTwo() void
        #hook() void
    }
    class ConcreteClassA {
        #stepOne() void
        #stepTwo() void
        #hook() void
    }
    class ConcreteClassB {
        #stepOne() void
        #stepTwo() void
    }

    Client ..> AbstractClass : Dependency (USES-A)
    AbstractClass <|-- ConcreteClassA : Inheritance (extends)
    AbstractClass <|-- ConcreteClassB : Inheritance (extends)
```

**Arrows in Standard Template Method UML:**
- **`Client ╌╌> AbstractClass` (Dependency — USES-A):** `Client` invokes only the `public final templateMethod()` on the abstract base reference without calling individual steps.
- **`AbstractClass ◁── ConcreteClassA / ConcreteClassB` (Inheritance — IS-A / extends):** Subclasses inherit the locked `templateMethod()` and `commonStep()`, implement every `protected abstract` step, and optionally override `hook()`.

**Core Participants:**
- **`Client`:** Holds or receives an `AbstractClass` reference and triggers only the `final templateMethod()`.
- **`AbstractClass` (`<<abstract>>`):** Defines the `public final` template method, shared `commonStep()` invariants, mandatory `protected abstract` primitive operations, and optional `protected` hooks.
- **`ConcreteClassA` / `ConcreteClassB`:** Extend `AbstractClass` (`IS-A`), supply concrete implementations for all abstract steps, and either override a hook (`ConcreteClassA`) or rely on the parent's default (`ConcreteClassB`).

```java
abstract class CaffeineBeverage {                                        // [AbstractClass]
    public final void prepareRecipe() {                                  // locked Template Method
        boilWater(); brew(); pourInCup();                                // fixed sequence
        if (wantsCondiments()) addCondiments();                          // optional Hook check
    }
    private void boilWater() { System.out.println("Boil water"); }       // shared fixed step
    private void pourInCup() { System.out.println("Pour in cup"); }      // shared fixed step
    protected abstract void brew();                                      // Primitive Operation
    protected abstract void addCondiments();                             // Primitive Operation
    protected boolean wantsCondiments() { return true; }                 // Hook (default true)
}
class Tea extends CaffeineBeverage {                                     // Inheritance (extends) [AbstractClass]
    protected void brew() { System.out.println("Steep tea"); }
    protected void addCondiments() { System.out.println("Add lemon"); }
    protected boolean wantsCondiments() { return false; }                // overrides Hook
}

// Client usage (what happens behind the scenes):
CaffeineBeverage drink = new Tea();
drink.prepareRecipe();  // runs boilWater() -> Tea.brew() -> pourInCup(); skips addCondiments() via hook
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Standardized Data Export Pipeline.**

You are building an in-memory data export engine that converts tabular records into multiple output formats. Every export format must follow the exact same processing lifecycle so validation, formatting phases, optional customization, and audit tracking never drift across formats.

### Functional Requirements (FR)
1. **Fixed 5-Step Export Lifecycle:**
   - Every export request must always execute these 5 phases in exact order:
     1. **Shared Input Validation:** Verify the incoming dataset and column schema are valid before formatting starts.
     2. **Format Header / Opening Wrapper:** Produce the format-specific opening section or header line.
     3. **Format Record Body Serialization:** Convert each data row into the target format's body representation.
     4. **Optional Footer / Closing Wrapper:** Produce a closing wrapper or footer (defaults to empty when a format needs none).
     5. **Optional Post-Processing Hook & Shared Audit Summary:** Allow an optional post-processing adjustment hook on the assembled output, followed by a shared audit/summary step (such as recording format name and exported row count).
2. **At Least Two Concrete Export Formats:**
   - **CSV Export:** Produces a comma-separated column header line followed by one comma-separated line per record; needs no closing footer.
   - **JSON Export:** Produces an opening wrapper, comma-separated record representations without a trailing comma on the last record, and a closing wrapper.
3. **Optional Hook Behavior:**
   - Support at least one optional hook where one concrete format overrides the default behavior (for example, providing a closing wrapper or enabling an opt-in post-processing transformation such as header casing or whitespace trimming) while the other format relies on the base default.
4. **Export Output:**
   - Running the pipeline returns the final formatted export text (or a structured result containing the formatted text along with the exported row count and format summary).

### Non-Functional Requirements (NFR)
1. **Sequence & Step Protection:**
   - Subclasses must not be able to override or reorder the top-level 5-step pipeline, and external callers must not be able to invoke individual inner formatting steps directly.
2. **Zero Copy-Paste Invariants:**
   - Shared input validation and shared audit/summary logic must live in one place in the base workflow, never duplicated across concrete formats.
3. **Defensive Validation & Edge Cases:**
   - Reject `null` or empty record lists, `null` rows, and `null`/empty/blank column schemas with `IllegalArgumentException`.
   - Handle both single-record and multi-record datasets cleanly (no stray trailing commas or broken delimiters).
4. **Pure OOP (Single-Threaded Focus):**
   - Plain in-memory Java (`List<Map<String, String>>` or a simple row value object, `StringBuilder`) — no file I/O, external JSON libraries, or multithreading needed.
5. **Scope:**
   - *In scope:* Base export workflow, CSV & JSON concrete formats, optional hook override vs. default behavior, shared validation & audit summary, and a `main` driver verifying both formats, single-record and multi-record outputs, hook behavior, and invalid-input guards.
   - *Out of scope:* Disk file streaming, full RFC-4180 quote escaping, external Jackson/Gson dependencies, or async export queues.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class DataExporter {
        <<abstract>>
        +final export(columns List~String~, rows List~Map~String, String~~) ExportResult
        -validate(columns List~String~, rows List~Map~String, String~~) void
        -buildAuditSummary(rowCount int) String
        #abstract formatName() String
        #abstract formatHeader(columns List~String~) String
        #abstract formatBody(columns List~String~, rows List~Map~String, String~~) String
        #formatFooter() String
        #postProcess(raw String) String
    }
    class ExportResult {
        <<record>>
        +format String
        +rowCount int
        +content String
        +auditSummary String
    }
    class CsvExporter {
        -uppercaseHeader boolean
        #formatName() String
        #formatHeader(columns List~String~) String
        #formatBody(columns List~String~, rows List~Map~String, String~~) String
        #postProcess(raw String) String
    }
    class JsonExporter {
        #formatName() String
        #formatHeader(columns List~String~) String
        #formatBody(columns List~String~, rows List~Map~String, String~~) String
        #formatFooter() String
    }

    DataExporter ..> ExportResult : Dependency (USES-A)
    DataExporter <|-- CsvExporter : Inheritance (extends)
    DataExporter <|-- JsonExporter : Inheritance (extends)
```

**Design Notes:**
- **Locked Pipeline (`public final export()`):** Guarantees every format always runs `validate -> formatHeader -> formatBody -> formatFooter -> postProcess -> buildAuditSummary` in exact order; subclasses cannot reorder or bypass invariants.
- **Private Fixed Invariants:** `validate(columns, rows)` and `buildAuditSummary(rowCount)` stay `private` in `DataExporter` so zero validation or audit logic is duplicated across formats.
- **Mandatory Primitive Operations (`protected abstract`):** `formatName()`, `formatHeader(columns)`, and `formatBody(columns, rows)` are `protected` (hidden from external callers) and forced on every concrete subclass.
- **Optional Hooks (`protected`):** `formatFooter()` defaults to `""` (`JsonExporter` overrides to `"]"`, `CsvExporter` inherits empty), while `postProcess(raw)` defaults to identity (`CsvExporter` overrides with `stripTrailing()`, `JsonExporter` inherits default).

---

## 3. Live Example — Sample Java Code

**Verified Source:** [TemplateMethodDemo.java](./TemplateMethodDemo.java) *(compiled with `javac` & verified all assertions with `java -ea`)*

**Core Wiring Snapshot:**
```java
abstract class DataExporter {
    public final ExportResult export(List<String> columns, List<Map<String, String>> rows) {
        validate(columns, rows);
        List<String> parts = new ArrayList<>();
        for (String s : List.of(formatHeader(columns), formatBody(columns, rows), formatFooter())) {
            if (s != null && !s.isEmpty()) parts.add(s);
        }
        String content = postProcess(String.join("\n", parts));
        return new ExportResult(formatName(), rows.size(), content, buildAuditSummary(rows.size()));
    }
    protected abstract String formatName();
    protected abstract String formatHeader(List<String> columns);
    protected abstract String formatBody(List<String> columns, List<Map<String, String>> rows);
    protected String formatFooter() { return ""; }          // Hook
    protected String postProcess(String raw) { return raw; }  // Hook
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Use Template Method (**Shape D — Clean Flow**) when multiple workflows share a fixed multi-step sequence (`validate -> header -> body -> footer -> audit`) and only 1–3 inner steps differ per variant.
- **Design Trap:** Forgetting `final` on the template method (allows subclasses to skip validation/audit) or making primitive steps/hooks `public` (allows callers to invoke steps out of order).
- **Vs. Confused Pattern:** **Strategy** uses *composition (`HAS-A`)* to swap an entire algorithm dynamically at runtime; **Template Method** uses *inheritance (`IS-A`)* to lock a fixed skeleton while subclasses fill in individual steps.
- **OCP Follow-Up:** Adding `XmlExporter` or `MarkdownExporter` requires only one new subclass extending `DataExporter`, with zero edits to `DataExporter` or existing exporters.
