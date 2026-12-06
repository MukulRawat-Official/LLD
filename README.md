# Java Low-Level Design (LLD)

Hands-on Java LLD repository where every design pattern and system problem is **typed from scratch**, backed by **GitHub-native Mermaid UML Class Diagrams**, and exported into **revision PDFs**.

---

## Coaching & Implementation Modes

| Track | Folder | Mode | How It Works |
| :--- | :--- | :--- | :--- |
| **Phase 1: Java Kit** | [`01-java-for-lld/`](./01-java-for-lld/README.md) | Reference | Runnable syntax & concurrency crash labs (`0`–`6`) |
| **Phase 2: Design Patterns** | [`02-design-patterns/`](./02-design-patterns/README.md) | **Learning Style** | Interview-style brainstorming + helpful hints when stuck; skipped edge cases & points are filled in afterward |
| **Phase 3: LLD Systems** | [`03-lld-problems/`](./03-lld-problems/README.md) | **Interview Style** | Real LLD simulation — very subtle hints only while designing & coding major systems |

---

## Lesson Workflow (Canvas → PDF)

Every lesson follows 4 stages so each topic becomes a standalone revision sheet:
1. **Problem Statement** — Functional & non-functional requirements locked first.
2. **UML Class Diagram** — Drafted & reviewed first, then saved as Mermaid `classDiagram`.
3. **Verified Java Code** — Typed from scratch, compiled (`javac`), and reviewed.
4. **Revision PDF** — Exported to [`uml-pdfs/`](./uml-pdfs/) for quick long-term revision.

---

## Repository Index

| Folder | Contents |
| :--- | :--- |
| [`01-java-for-lld/`](./01-java-for-lld/README.md) | Core Java, OOP, Enums/Records, Collections, Generics & Concurrency labs |
| [`02-design-patterns/`](./02-design-patterns/README.md) | 16 Design Patterns (**Learning Style**) + UML Arrow Cheat Sheet |
| [`03-lld-problems/`](./03-lld-problems/README.md) | Major LLD Case Studies (**Interview Style**) + Evaluation Rubric |
| [`uml-pdfs/`](./uml-pdfs/) | Exported lesson & UML revision PDFs |

---

## Quick Run Command (PowerShell)

```powershell
javac -d out <module-folder>/*.java
java -ea -cp out Main
```
