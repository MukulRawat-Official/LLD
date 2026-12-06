# 01 — Java for LLD (`J0`–`J6`)

Core Java & Concurrency crash labs mapped from C++/Python/JS to LLD interviews.

| Lab | Folder | Topics Covered |
| :--- | :--- | :--- |
| **J0** | `0-java-prerequisites/` | Setup, types, strings, I/O basics |
| **J1** | `1-classes-and-encapsulation/` | Classes, constructors, `this`, `private`, `static`, `final` |
| **J2** | `2-interface-vs-abstract/` | `interface` vs `abstract class`, `@Override`, polymorphism, composition |
| **J3** | `3-enums-and-value-objects/` | Rich `enum`s, `record`s, `equals()`, `hashCode()`, `toString()` |
| **J4** | `4-collections-for-lld/` | `List`, `Map`, `Set`, `Deque`, `PriorityQueue`, `Comparator` |
| **J5** | `5-generics-exceptions-lambdas/` | Custom `RuntimeException`, `<T>`, `Optional<T>`, lambdas |
| **J6** | `6-concurrency-for-lld/` | `synchronized`, `volatile`, `ConcurrentHashMap`, `AtomicInteger`, `ReentrantLock` |

## Key Java Rules for LLD

- **String formatting:** Use `"...".formatted(...)` or `System.out.printf(...)` (`%s`, `%d`, `%.2f`, `%b`, `%n`).
- **Explicit access modifiers:** Put `private`, `protected`, or `public` on every field and method (default is package-private).
- **File naming:** A `public class Foo` must live in `Foo.java` (folders can be numbered, class names cannot).
