// 4a. List (ArrayList) — C++ std::vector<T> equivalent
// Compile: javac -d runs ListDemo.java
// Run:     java -cp runs ListDemo

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ListDemo {
    private static void section(String title) {
        System.out.println("\n========== " + title + " ==========");
    }

    private static void row(String call, String tc, Object value) {
        System.out.printf("  %-38s | %-12s | %s%n", call, tc, value);
    }

    public static void main(String[] args) {
        section("LIST (ArrayList) vs C++ vector");
        row("Operation", "Time", "Result");
        System.out.println("  " + "-".repeat(72));

        // C++: vector<String> items;
        List<String> items = new ArrayList<>();

        // C++: items.push_back(...)
        items.add("Book");
        items.add("Pen");
        items.add("Bag");
        row("items.add(...)", "O(1) amort", items);

        // C++: items[1]  and  items[1] = "Marker"
        row("items.get(1)", "O(1)", items.get(1));
        items.set(1, "Marker");
        row("items.set(1, \"Marker\")", "O(1)", items);

        // Edit using current value — C++: items[0] += " Open"
        // (Java Strings are immutable & List has no [] operator, so use get() + set())
        items.set(0, items.get(0) + " Open");
        row("items.set(0, items.get(0) + \" Open\")", "O(1)", items);

        // C++: swap(items[0], items[2])
        Collections.swap(items, 0, 2);
        row("Collections.swap(items, 0, 2)", "O(1)", items);

        // C++: items.insert(items.begin() + 1, "Notebook")
        items.add(1, "Notebook");
        row("items.add(1, \"Notebook\")", "O(n)", items);
        items.addAll(2, List.of("Eraser", "Ruler"));
        row("items.addAll(2, List.of(...))", "O(n + k)", items);

        // C++: items.size(), items.empty(), find(...) != end()
        row("items.size() / items.isEmpty()", "O(1)", items.size() + " / " + items.isEmpty());
        row("items.contains(\"Bag\")", "O(n)", items.contains("Bag"));

        // C++: sort(v.begin(), v.end())
        Collections.sort(items);
        row("Collections.sort(items)", "O(n log n)", items);

        // C++: sort(v.rbegin(), v.rend())
        items.sort(Comparator.reverseOrder());
        row("items.sort(Comparator.reverseOrder())", "O(n log n)", items);

        // C++: items.erase(items.begin() + 0)
        items.remove(0);
        row("items.remove(0)", "O(n)", items);

        items.removeLast();
        row("items.removeLast()", "O(1)", items);
        
    }
}
