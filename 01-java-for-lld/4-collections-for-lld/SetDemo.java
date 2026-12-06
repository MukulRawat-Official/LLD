// 4c. Set (HashSet, TreeSet) — C++ unordered_set / std::set equivalent
// Compile: javac -d runs SetDemo.java
// Run:     java -cp runs SetDemo

import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

public class SetDemo {
    private static void section(String title) {
        System.out.println("\n========== " + title + " ==========");
    }

    private static void row(String label, Object value) {
        System.out.printf("  %-34s : %s%n", label, value);
    }

    public static void main(String[] args) {
        section("1. HashSet [C++: unordered_set]");
        Set<String> booked = new HashSet<>();

        // C++: booked.insert("A1").second
        row("add(\"A1\") 1st time", booked.add("A1"));
        row("add(\"A1\") 2nd time", booked.add("A1"));
        booked.add("B2");

        // C++: booked.count("A1"), booked.size(), booked.erase("B2")
        row("contains(\"A1\") / size()", booked.contains("A1") + " / " + booked.size());
        booked.remove("B2");
        row("after remove(\"B2\")", booked);

        section("2. TreeSet [C++: std::set - sorted]");
        TreeSet<Integer> floors = new TreeSet<>();
        floors.add(10);
        floors.add(3);
        floors.add(7);
        row("sorted set", floors);

        // C++: *s.begin(), *s.rbegin()
        row("first() / last()", floors.first() + " / " + floors.last());
        // C++: s.lower_bound(6) [>= 6], s.upper_bound(7) [> 7]
        row("ceiling(6) [C++: lower_bound]", floors.ceiling(6));
        row("higher(7)  [C++: upper_bound]", floors.higher(7));
    }
}
