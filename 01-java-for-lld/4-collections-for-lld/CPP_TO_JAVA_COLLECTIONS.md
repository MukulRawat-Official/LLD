# C++ STL → Java Collections Cheat Sheet (LLD Quick-Ref)

> **Golden Rule:** Put the **interface** on the left and the **implementation** on the right (e.g., `List<String> list = new ArrayList<>();`). Never put primitives inside `<>` — use `Integer`, `Double`, `Long`, `Boolean`.

---

## 1. `std::vector<T>` → `List<T>` (`new ArrayList<>()`)
| Operation | C++ (`vector<int> v`) | Java (`List<Integer> v = new ArrayList<>()`) |
|---|---|---|
| Append | `v.push_back(x)` | `v.add(x)` |
| Read at index `i` | `v[i]` | `v.get(i)` |
| Update at index `i` | `v[i] = val` | `v.set(i, val)` |
| Remove last / at `i` | `v.pop_back()` / `v.erase(v.begin() + i)` | `v.remove(v.size() - 1)` / `v.remove(i)` |
| Size / Empty | `v.size()` / `v.empty()` | `v.size()` / `v.isEmpty()` |
| Contains (`O(N)`) | `find(v.begin(), v.end(), x) != v.end()` | `v.contains(x)` |
| Sort ascending | `sort(v.begin(), v.end())` | `Collections.sort(v)` |
| Sort descending | `sort(v.rbegin(), v.rend())` | `v.sort(Comparator.reverseOrder())` |

---

## 2. `std::unordered_map<K,V>` / `std::map<K,V>` → `Map<K, V>`
- `HashMap` = C++ `unordered_map` (`O(1)` average, unordered)
- `LinkedHashMap` = insertion-ordered `HashMap` (great for **LRU Cache**)
- `TreeMap` = C++ `std::map` (`O(log N)`, sorted keys)

| Operation | C++ (`unordered_map<string, int> m`) | Java (`Map<String, Integer> m = new HashMap<>()`) |
|---|---|---|
| Insert / Update | `m[k] = val` | `m.put(k, val)` |
| Read (unsafe vs safe) | `m[k]` *(creates 0!)* / `m.at(k)` | `m.get(k)` *(returns `null`)* / `m.getOrDefault(k, 0)` |
| Check key exists | `m.count(k)` / `m.contains(k)` | `m.containsKey(k)` |
| Grouping (`map<K, vector<V>>`) | `m[k].push_back(v)` | `m.computeIfAbsent(k, x -> new ArrayList<>()).add(v)` |
| Remove | `m.erase(k)` | `m.remove(k)` |
| Iterate entries | `for (auto& [k, v] : m)` | `for (var e : m.entrySet()) { e.getKey(); e.getValue(); }` |

---

## 3. `std::unordered_set<T>` / `std::set<T>` → `Set<T>`
- `HashSet` = C++ `unordered_set` (`O(1)` average)
- `TreeSet` = C++ `std::set` (`O(log N)`, sorted)

| Operation | C++ (`set<int> s`) | Java (`Set<Integer> s` / `TreeSet<Integer> ts`) |
|---|---|---|
| Insert | `s.insert(x)` | `s.add(x)` *(returns `false` if duplicate)* |
| Exists | `s.count(x)` | `s.contains(x)` |
| Remove | `s.erase(x)` | `s.remove(x)` |
| Min / Max (`TreeSet`) | `*s.begin()` / `*s.rbegin()` | `ts.first()` / `ts.last()` |
| `lower_bound(x)` (`>= x`) | `s.lower_bound(x)` | `ts.ceiling(x)` *(returns `null` if none)* |
| `upper_bound(x)` (`> x`) | `s.upper_bound(x)` | `ts.higher(x)` *(returns `null` if none)* |

---

## 4. `std::queue<T>` / `std::stack<T>` / `std::deque<T>` → `Deque<T>` (`new ArrayDeque<>()`)
| Role | C++ | Java (`Deque<Integer> dq = new ArrayDeque<>()`) |
|---|---|---|
| Queue push / pop / front | `q.push(x)` / `q.pop()` / `q.front()` | `dq.offerLast(x)` / `dq.pollFirst()` / `dq.peekFirst()` |
| Stack push / pop / top | `st.push(x)` / `st.pop()` / `st.top()` | `dq.push(x)` / `dq.pop()` / `dq.peek()` |

---

## 5. `std::priority_queue<T>` → `PriorityQueue<T>`
> **Watch out!** C++ `priority_queue` is a **MAX-heap** by default. Java `PriorityQueue` is a **MIN-heap** by default!

| Operation | C++ | Java |
|---|---|---|
| Min-heap | `priority_queue<int, vector<int>, greater<int>> pq` | `new PriorityQueue<Integer>()` |
| Max-heap | `priority_queue<int> pq` | `new PriorityQueue<Integer>(Comparator.reverseOrder())` |
| Custom comparator | Custom struct `operator()` | `new PriorityQueue<>(Comparator.comparingInt(Job::priority))` |
| Push / Pop / Peek | `pq.push(x)` / `pq.pop()` / `pq.top()` | `pq.offer(x)` / `pq.poll()` / `pq.peek()` |
