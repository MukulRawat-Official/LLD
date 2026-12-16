# P09 — Command Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Command *(Action as an Object with Undo/Redo)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(turns a request or action into a standalone object so callers can execute, queue, log, batch, and undo operations without knowing receiver details)*

**Definition:** Wrap every individual state action as its own `Command` object (`execute()` / `undo()`) so one controller (`Invoker`) can hold and run any `Command` interface without knowing which concrete object (`Receiver`) actually performs the work.

> **Mental Model (How to Think):** There are **3 clear layers**: one controller (`Invoker`) holds only the `Command` interface (**Shape A**); every single state action (like *Turn ON* vs. *Turn OFF*, or *Type* vs. *Delete*) is its own separate `ConcreteCommand` class implementing `Command`; and each single command holds a reference to the concrete target object (`Receiver`) that it uses to enforce or undo that exact action.

**When to use:**
- **When:** You need multi-level **undo/redo**, action **history logs**, **macro/batch commands**, **queued/scheduled jobs**, or to decouple UI buttons/triggers from domain receivers.
  - **Example:** Text-editor typing/delete actions with `Ctrl+Z` / `Ctrl+Y`, database transaction logs, restaurant/order job queues, or macro scripts.
- **When NOT to use:** Simple one-off method calls that never need queuing, batching, or undo — wrapping every method in a `Command` class adds unnecessary boilerplate.

### Standard GoF Command UML

```mermaid
classDiagram
    class Invoker {
        -history Deque~Command~
        +run(cmd Command) void
        +undoLast() void
    }
    class Command {
        <<interface>>
        +execute() void
        +undo() void
    }
    class ConcreteCommand {
        -receiver Receiver
        +execute() void
        +undo() void
    }
    class Receiver {
        +action() void
        +revertAction() void
    }

    Invoker o-- Command : Aggregation (Weak HAS-A)
    Command <|.. ConcreteCommand : Realization (implements)
    ConcreteCommand o-- Receiver : Aggregation (Weak HAS-A)
```

**Arrows in Standard Command UML:**
- **`Invoker ◇──> Command` (Aggregation — Weak HAS-A):** `Invoker` holds `Command` instances in slots or undo/redo `Deque<Command>` stacks and triggers them polymorphically.
- **`Command ◁╌╌ ConcreteCommand` (Realization — IS-A / implements):** Each concrete action fulfills `execute()` and `undo()`.
- **`ConcreteCommand ◇──> Receiver` (Aggregation — Weak HAS-A):** Each command binds to a target `Receiver` and delegates execution/rollback to it.

**Core Participants:**
- **`Invoker`:** Holds only the `Command` interface (history stacks `Deque<Command>`) and triggers `execute()` / `undo()` without knowing any concrete target object.
- **`Command` (`<<interface>>`):** Declares the uniform `execute()` and `undo()` contract.
- **`ConcreteCommand`:** One class per individual state action; implements `Command` (`IS-A`), holds a reference to its concrete `Receiver` (`Aggregation — Weak HAS-A`), and saves prior state for `undo()`.
- **`Receiver`:** The concrete target object (`Document`, `Light`, `Account`) whose state actually changes when a command runs.
- **`Client`:** Creates each `ConcreteCommand` wired to its `Receiver` and passes it to the `Invoker`.

```java
interface Action { void execute(); void undo(); }                        // [Command]

class Document {                                                         // [Receiver]
    String text = "";
    void append(String s) { text += s; }
    void trimLast(int n) { text = text.substring(0, text.length() - n); }
}
class TypeAction implements Action {                                     // [ConcreteCommand] implements [Command]
    private final Document doc;                                          // Aggregation (Weak HAS-A) to [Receiver]
    private final String added;
    TypeAction(Document d, String s) { this.doc = d; this.added = s; }
    public void execute() { doc.append(added); }
    public void undo() { doc.trimLast(added.length()); }
}

// Client usage (what happens behind the scenes):
Document doc = new Document();
Action cmd = new TypeAction(doc, "Hi");  // [Invoker] runs cmd.execute() -> doc.text="Hi"; cmd.undo() -> ""
cmd.execute(); cmd.undo();
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Programmable Smart Home Remote Control with Multi-Level Undo & Redo.**

You are building a programmable remote controller that operates smart home devices without hard-coding device types into the remote. Users can trigger individual device actions or one-tap "scene" macros, undo multiple actions step-by-step, and redo undone actions.

### Functional Requirements (FR)
1. **Two Stateful Smart Devices:**
   - **Smart Light:** Tracks ON/OFF power state (starts OFF), with operations to turn on and turn off.
   - **Smart Thermostat:** Tracks target temperature in °C (starts at a default such as `22°C`, valid range `16..30°C`), with an operation to update target temperature.
2. **Executable & Undoable Action Objects:**
   - Every action supports running (`execute`) and reversing (`undo`).
   - State-changing actions must capture the **previous device state** at execution time so `undo()` restores the exact prior state (for example, changing thermostat `22 -> 26 -> 20` and undoing twice restores `26`, then `22`).
3. **Multi-Level Undo & Redo Controller:**
   - The remote controller executes any action and pushes it onto an **undo history stack**.
   - `undo()` pops the latest executed action, reverses it, and pushes it onto a **redo stack**.
   - `redo()` pops the latest undone action, re-executes it, and pushes it back onto the undo stack.
   - Executing any **new** action clears the redo stack (standard editor/remote timeline behavior).
   - Calling `undo()` or `redo()` when the respective stack is empty must be a safe no-op (no crash).
4. **Batch / Macro Action:**
   - Support grouping a list of actions into one composite batch action ("Movie Mode" / "Goodnight"): `execute()` runs all inner actions in order, and `undo()` reverts all inner actions in **reverse (LIFO) order**.

### Non-Functional Requirements (NFR)
1. **Zero Device Coupling in Remote Controller:**
   - The remote controller must never reference smart light or thermostat classes or use `instanceof` / `if-else` branching by device type.
2. **Defensive Validation & Edge Cases:**
   - Reject `null` devices, `null` action objects, `null`/empty macro action lists (or `null` elements inside a macro), and out-of-range thermostat temperatures (`< 16` or `> 30`) with `IllegalArgumentException`.
   - Ensure calling `undo()` before `execute()` is either guarded cleanly or safely handled without corrupting device state.
3. **Pure OOP (Single-Threaded Focus):**
   - Plain in-memory device objects and `ArrayDeque` history stacks — no hardware I/O, timers, or multithreading needed.
4. **Scope:**
   - *In scope:* Action abstraction, light & thermostat receivers, concrete actions, batch/macro action, remote controller with undo/redo stacks, and a `main` driver verifying: single actions, multi-level undo & redo, redo-stack clearing on a new action, macro forward execute + reverse-order undo, empty-stack no-ops, and invalid-input guards.
   - *Out of scope:* Persistent command logs, remote slots UI, or concurrent button presses.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class RemoteControl {
        -undoStack Deque~Command~
        -redoStack Deque~Command~
        +execute(cmd Command) void
        +undo() void
        +redo() void
    }
    class Command {
        <<interface>>
        +execute() void
        +undo() void
    }
    class LightOnCommand {
        -light SmartLight
        -prevOn boolean
        +execute() void
        +undo() void
    }
    class LightOffCommand {
        -light SmartLight
        -prevOn boolean
        +execute() void
        +undo() void
    }
    class SetTempCommand {
        -thermostat SmartThermostat
        -targetTemp int
        -prevTemp int
        +execute() void
        +undo() void
    }
    class MacroCommand {
        -commands List~Command~
        +execute() void
        +undo() void
    }
    class SmartLight {
        -on boolean
        +turnOn() void
        +turnOff() void
        +isOn() boolean
    }
    class SmartThermostat {
        -temperature int
        +setTemperature(temp int) void
        +getTemperature() int
    }

    RemoteControl o-- Command : Aggregation (Weak HAS-A)
    Command <|.. LightOnCommand : Realization (implements)
    Command <|.. LightOffCommand : Realization (implements)
    Command <|.. SetTempCommand : Realization (implements)
    Command <|.. MacroCommand : Realization (implements)
    MacroCommand o-- Command : Aggregation (Weak HAS-A, 1..*)
    LightOnCommand o-- SmartLight : Aggregation (Weak HAS-A)
    LightOffCommand o-- SmartLight : Aggregation (Weak HAS-A)
    SetTempCommand o-- SmartThermostat : Aggregation (Weak HAS-A)
```

**Design Notes:**
- **Invoker Decoupling (`RemoteControl`):** Holds only `undoStack` and `redoStack` (`Deque<Command>`), with zero knowledge of `SmartLight` or `SmartThermostat` — adding a `SmartAC` later requires zero edits to `RemoteControl`.
- **Previous-State Snapshots:** Concrete commands capture prior receiver state (`prevOn`, `prevTemp`) during `execute()` so `undo()` restores the exact earlier state (`22 -> 26 -> 20` undoes to `26`, then `22`) rather than guessing.
- **Macro Composite (`MacroCommand`):** Implements `Command` (`IS-A`) and holds `List<Command>` (`HAS-A`): `execute()` runs `0..n-1` in order, while `undo()` reverts `n-1..0` in reverse (LIFO) order.
- **Timeline Invariant:** Executing any new `Command` pushes it onto `undoStack` and clears `redoStack`; calling `undo()` or `redo()` on an empty stack is a safe no-op.

---

## 3. Live Example — Sample Java Code

**Verified Source:** [CommandDemo.java](./CommandDemo.java) *(compiled with `javac` & verified all assertions with `java -ea`)*

**Core Wiring Snapshot:**
```java
class RemoteControl {
    private final Deque<Command> undoStack = new ArrayDeque<>(), redoStack = new ArrayDeque<>();

    public void execute(Command cmd) {
        if (cmd.execute()) { undoStack.push(cmd); redoStack.clear(); } // skip no-ops; clear redo branch
    }
    public void undo() {
        if (!undoStack.isEmpty()) { Command cmd = undoStack.pop(); cmd.undo(); redoStack.push(cmd); }
    }
    public void redo() {
        if (!redoStack.isEmpty()) { Command cmd = redoStack.pop(); if (cmd.execute()) undoStack.push(cmd); }
    }
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Use Command (`Shape A`: `Invoker ◇──> Command ◁╌╌ ConcreteCommand ◇──> Receiver`) when actions need multi-level undo/redo, macros, queues, or decoupling controllers from devices.
- **Design Trap:** Snapshotting `prevTemp` in the constructor instead of `execute()`, reusing the same command instance twice on `undoStack` (overwrites `prevTemp`), calling `undo()` out of LIFO order instead of via `RemoteControl`, or forgetting `redoStack.clear()` on a new command.
- **Vs. Confused Pattern:** **Strategy** swaps *how* one algorithm runs (`pay()`), whereas **Command** turns each *action + target + undo snapshot* into a stateful object stored in history stacks or queues.
- **OCP Follow-Up:** Adding `SmartAC` + `AcModeCommand` (or a new `MacroCommand` scene) requires zero edits to `RemoteControl` or existing commands.
