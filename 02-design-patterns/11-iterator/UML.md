# P11 — Iterator Pattern: Lesson & UML

> **Topic:** Behavioral Design Pattern — Iterator *(Uniform Sequential Traversal Without Exposing Internal Storage)*  
> **Status:** `0. Definition & Standard UML` → `1. Problem Statement` → `2. Live Example UML` → `3. Verified Sample Code` → `4. Revision Takeaways` (Complete)

---

## 0. Pattern Definition & Standard UML

**Category:** Behavioral Design Pattern *(extracts traversal logic out of a collection into a separate cursor object so callers walk elements uniformly without knowing the underlying data structure)*

**Definition:** Provide a way to access the elements of an aggregate object sequentially (`hasNext()` / `next()`) without exposing its underlying representation (`array`, `List`, `Tree`, or paginated remote feed).

> **Mental Model (How to Think):** Separate **storage** (`Collection`) from the **traversal cursor** (`Iterator`) (**Shape D — Clean Flow**). The collection owns *what* items exist; each iterator owns *where we currently are* and *which rule picks the next item* — so multiple independent cursors and traversal modes (forward, reverse, filtered) can walk the same collection without polluting it or leaking its internal list.

### External vs. Internal Iterator

| Variant | Who Drives the Loop? | Java Signature | When to Pick |
| :--- | :--- | :--- | :--- |
| **External (Pull) Iterator** | **Caller** calls `hasNext()` / `next()` | `boolean hasNext()`, `T next()` | Caller controls pace, pauses early, or zips two streams |
| **Internal (Push) Iterator** | **Collection** pushes items to callback | `forEach(Consumer<T> action)` | Simple full-pass consumption (less flexible for early exit/interleaving) |

**When to use:**
- **When:** You want a uniform way to traverse custom collections (trees, graphs, playlists, paginated API results) or support **multiple traversal orders/filters** on the same data without exposing raw internal arrays/lists.
  - **Example:** `java.util.Iterator<T>` over `List`/`Set`, paginated REST/DB cursor (`PageIterator` lazily fetching pages), or custom playlist modes (sequential, reverse, genre-filtered).
- **When NOT to use:** For simple `List<T>` data where Java's built-in enhanced `for-each` loop (`Iterable<T>`) already solves everything with zero custom classes.

**Key Design Nuances to Watch:**
- **`hasNext()` must be idempotent:** Calling `hasNext()` multiple times in a row without calling `next()` must **never** advance the cursor or skip items (critical when building a filtered iterator with lookahead!).
- **Throw `NoSuchElementException` when exhausted:** If a caller calls `next()` when `hasNext()` is `false`, fail fast with `java.util.NoSuchElementException` (matching Java's `Iterator` contract) instead of returning `null` or throwing `IndexOutOfBoundsException`.
- **Fresh independent cursor per `createIterator()`:** Never store the traversal index inside the collection itself — every `createIterator()` call returns a brand-new cursor instance so two active loops don't clobber each other.

### Standard GoF Iterator UML

```mermaid
classDiagram
    class IterableCollection~T~ {
        <<interface>>
        +createIterator() Iterator~T~
    }
    class Iterator~T~ {
        <<interface>>
        +hasNext() boolean
        +next() T
    }
    class ConcreteCollection~T~ {
        -items List~T~
        +createIterator() Iterator~T~
    }
    class ConcreteIterator~T~ {
        -collection ConcreteCollection~T~
        -index int
        +hasNext() boolean
        +next() T
    }

    IterableCollection~T~ ..> Iterator~T~ : Dependency (USES-A)
    IterableCollection~T~ <|.. ConcreteCollection~T~ : Realization (implements)
    Iterator~T~ <|.. ConcreteIterator~T~ : Realization (implements)
    ConcreteCollection~T~ ..> ConcreteIterator~T~ : Dependency (USES-A)
    ConcreteIterator~T~ --> ConcreteCollection~T~ : Association (HAS-A)
```

**Arrows in Standard Iterator UML:**
- **`IterableCollection<T> ╌╌> Iterator<T>` (Dependency — USES-A):** The aggregate contract declares `createIterator()` returning the abstract `Iterator<T>` contract.
- **`IterableCollection<T> ◁╌╌ ConcreteCollection<T>` (Realization — IS-A / implements):** Concrete collection implements `createIterator()` and hides its internal `-items`.
- **`Iterator<T> ◁╌╌ ConcreteIterator<T>` (Realization — IS-A / implements):** Concrete cursor implements `hasNext()` and `next()` for one traversal rule.
- **`ConcreteCollection<T> ╌╌> ConcreteIterator<T>` (Dependency — USES-A):** Instantiates and returns a fresh `ConcreteIterator<T>` bound to `this`.
- **`ConcreteIterator<T> ──> ConcreteCollection<T>` (Association — HAS-A):** Holds a reference to the target collection plus its own `-index` cursor state.

**Core Participants:**
- **`IterableCollection<T>` (`<<interface>>`):** Declares the factory method `createIterator()` returning `Iterator<T>`.
- **`Iterator<T>` (`<<interface>>`):** Declares uniform traversal operations (`hasNext()`, `next()`).
- **`ConcreteCollection<T>`:** Holds the internal storage (`-items`) and creates fresh concrete iterators on demand without exposing raw storage.
- **`ConcreteIterator<T>`:** Tracks current traversal state (`-index` or lookahead position) against one collection instance.

```java
interface MyIterator<T> { boolean hasNext(); T next(); }                 // [Iterator<T>]
class BookShelf {                                                        // [ConcreteCollection]
    private final String[] books;
    BookShelf(String... books) { this.books = books.clone(); }
    public MyIterator<String> createIterator() { return new BookIterator(this); } // Dependency (USES-A)
    int size() { return books.length; }
    String getAt(int i) { return books[i]; }
}
class BookIterator implements MyIterator<String> {                       // Realization (implements) [Iterator]
    private final BookShelf shelf;                                       // Association (HAS-A) to [ConcreteCollection]
    private int index = 0;
    BookIterator(BookShelf shelf) { this.shelf = shelf; }
    public boolean hasNext() { return index < shelf.size(); }
    public String next() {
        if (!hasNext()) throw new java.util.NoSuchElementException();
        return shelf.getAt(index++);
    }
}

// Client usage (what happens behind the scenes):
BookShelf shelf = new BookShelf("Clean Code", "DDIA");
MyIterator<String> it = shelf.createIterator();  // prints "Clean Code", then "DDIA"; a 2nd cursor starts at 0 independently
while (it.hasNext()) System.out.println(it.next());
```

---

## 1. Live Example — Problem Statement & Requirements

**Design a Custom Music Playlist with Multiple Traversal Modes.**

You are building an in-memory music playlist engine that stores an ordered collection of tracks and lets listeners traverse the playlist in multiple ways (normal order, reverse order, or filtered by genre) through one uniform cursor interface without ever exposing the playlist's internal storage.

### Functional Requirements (FR)
1. **Encapsulated Track Collection:**
   - Stores an ordered sequence of audio tracks (each track has a title, artist, genre, and duration in seconds).
   - Supports adding tracks and querying total track count, while keeping the internal collection private and unmodifiable from outside.
2. **Three Traversal Modes via One Uniform Cursor Contract (`hasNext()` / `next()`):**
   - **Sequential Traversal:** Walks tracks from first to last (`0 -> n-1`).
   - **Reverse Traversal:** Walks tracks from last to first (`n-1 -> 0`).
   - **Genre-Filtered Traversal:** Walks only tracks matching a target genre (case-insensitive) in playlist order, skipping non-matching tracks cleanly.
3. **Independent Simultaneous Cursors:**
   - Creating two cursors on the same playlist (for example, two sequential cursors or one sequential + one genre-filtered cursor) must advance completely independently without interfering with each other.

### Non-Functional Requirements (NFR)
1. **Strict Encapsulation:**
   - External callers must never receive direct mutable access to the underlying track list/array (`getTracks()` returning a mutable internal list violates the pattern).
2. **Idempotent `hasNext()` & Standard Exhaustion Guard:**
   - Calling `hasNext()` repeatedly without `next()` must always return the same boolean and never skip an element (especially critical in the filtered cursor).
   - Calling `next()` when no elements remain must throw `java.util.NoSuchElementException`.
3. **Defensive Validation & Edge Cases:**
   - Reject `null` tracks, `null`/blank title, artist, or genre, and non-positive duration (`<= 0`) with `IllegalArgumentException`.
   - Reject `null`/blank filter genre with `IllegalArgumentException`.
   - Handle empty playlists and zero-match genre filters cleanly (`hasNext()` returns `false` immediately; `next()` throws `NoSuchElementException`).
4. **Pure OOP (Single-Threaded Focus):**
   - Plain in-memory Java (`java.util.*`, `java.util.NoSuchElementException`) — no audio I/O, external libraries, or multithreading needed.
5. **Scope:**
   - *In scope:* Track value object, uniform cursor & collection contracts, ordered playlist collection, sequential/reverse/genre-filtered cursors, and a `main` driver verifying all 3 modes, idempotent `hasNext()`, independent simultaneous cursors, empty/zero-match cases, `NoSuchElementException`, and invalid-input guards.
   - *Out of scope:* Shuffle RNG persistence, fail-fast concurrent modification counters, or file/stream playback.

---

## 2. Live Example — UML Class Diagram

```mermaid
classDiagram
    class Track {
        <<record>>
        +title String
        +artist String
        +genre String
        +durationSeconds int
    }
    class Playlist {
        -tracks List~Track~
        +addTrack(track Track) void
        +size() int
        ~getTrackAt(index int) Track
        +sequentialIterator() MusicIterator~Track~
        +reverseIterator() MusicIterator~Track~
        +genreIterator(genre String) MusicIterator~Track~
    }
    class MusicIterator~T~ {
        <<interface>>
        +hasNext() boolean
        +next() T
    }
    class SequentialIterator {
        -playlist Playlist
        -index int
        +hasNext() boolean
        +next() Track
    }
    class ReverseIterator {
        -playlist Playlist
        -index int
        +hasNext() boolean
        +next() Track
    }
    class GenreIterator {
        -playlist Playlist
        -targetGenre String
        -index int
        +hasNext() boolean
        +next() Track
        -advanceToMatch() void
    }

    Playlist o-- Track : Aggregation (Weak HAS-A)
    Playlist ..> MusicIterator~T~ : Dependency (USES-A)
    MusicIterator~T~ <|.. SequentialIterator : Realization (implements)
    MusicIterator~T~ <|.. ReverseIterator : Realization (implements)
    MusicIterator~T~ <|.. GenreIterator : Realization (implements)
    SequentialIterator --> Playlist : Association (HAS-A)
    ReverseIterator --> Playlist : Association (HAS-A)
    GenreIterator --> Playlist : Association (HAS-A)
```

**Design Notes:**
- **`Track` vs. `Playlist` Split:** `Track` is an immutable `record` holding song metadata (`title`, `artist`, `genre`, `durationSeconds`), while `Playlist` is the aggregate holding `-tracks: List<Track>` (`Aggregation — Weak HAS-A`).
- **Fresh Independent Cursors (No `-iterator` Field):** `Playlist` never stores an iterator field; instead, `sequentialIterator()`, `reverseIterator()`, and `genreIterator(genre)` each return a brand-new `MusicIterator<Track>` instance (`Dependency — USES-A`) so simultaneous loops never clobber each other.
- **Strict Encapsulation:** `Playlist` keeps `-tracks` `private` and exposes `~getTrackAt(int)` only at package visibility (`~`) for iterators in the same package, never leaking a mutable `List<Track>` to callers.
- **Idempotent Lookahead in `GenreIterator`:** `advanceToMatch()` locates the next matching index once and stops, so calling `hasNext()` repeatedly never skips matching tracks; all three iterators throw `NoSuchElementException` when exhausted.

---

## 3. Live Example — Sample Java Code

**Verified Source:** [IteratorDemo.java](./IteratorDemo.java) *(compiled with `javac` & verified all assertions with `java -ea`)*

**Core Wiring Snapshot:**
```java
class GenreIterator implements MusicIterator<Track> {
    private final Playlist playlist;
    private final String targetGenre;
    private int index = 0, lastReturned = -1, expectedModCount;

    GenreIterator(Playlist playlist, String targetGenre) {
        this.playlist = playlist; this.targetGenre = targetGenre;
        this.expectedModCount = playlist.getModCount();
        advanceToMatch();
    }
    private void advanceToMatch() {
        while (index < playlist.size() && !playlist.getTrackAt(index).genre().equalsIgnoreCase(targetGenre)) index++;
    }
    public boolean hasNext() {
        if (playlist.getModCount() != expectedModCount) throw new ConcurrentModificationException();
        return index < playlist.size(); // idempotent: never advances index here
    }
    public Track next() {
        if (!hasNext()) throw new NoSuchElementException();
        lastReturned = index; Track match = playlist.getTrackAt(index++); advanceToMatch(); return match;
    }
}
```

---

## 4. Revision Takeaways

- **Recognition Trigger:** Need uniform `hasNext()` / `next()` traversal over a custom collection or multiple traversal modes (reverse, filtered, paginated) without exposing raw storage (**Shape D — Clean Flow**).
- **Design Trap:** Storing cursor state (`index` or `-iterator`) inside the collection (breaks simultaneous loops), advancing the cursor inside `hasNext()` (breaks idempotency on filtered iterators), or ignoring mid-loop mutations (`modCount` fail-fast vs. `List.copyOf` snapshot).
- **Vs. Confused Pattern:** **Composite** models a recursive *tree structure* (`File`/`Folder`); **Iterator** walks *any* structure sequentially without exposing its internals (often paired with Composite to traverse a tree).
- **OCP Follow-Up:** Adding `ShuffleIterator` or `DurationFilterIterator` only adds one new `MusicIterator<Track>` class + factory method, with zero edits to existing iterators or callers.
