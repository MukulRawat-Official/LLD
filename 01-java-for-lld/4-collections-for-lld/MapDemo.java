// 4b. Map (HashMap, LinkedHashMap, TreeMap) — C++ unordered_map / std::map equivalent
// Compile: javac -d runs MapDemo.java
// Run:     java -cp runs MapDemo

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class MapDemo {
    private static void section(String title) {
        System.out.println("\n========== " + title + " ==========");
    }

    private static void row(String label, Object value) {
        System.out.printf("  %-34s : %s%n", label, value);
    }

    public static void main(String[] args) {
        section("1. HashMap [C++: unordered_map]");
        Map<String, Integer> stock = new HashMap<>();

        // C++: stock["apple"] = 5;
        stock.put("apple", 5);
        stock.put("banana", 2);
        row("put() -> map", stock);

        // C++: stock.count("mango") ? stock["mango"] : 0
        row("get(\"mango\") [missing -> null]", stock.get("mango"));
        row("getOrDefault(\"mango\", 0)", stock.getOrDefault("mango", 0));
        row("containsKey(\"apple\")", stock.containsKey("apple"));

        // Iterate: C++ for (auto& [k, v] : stock)
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            row("entrySet() item", entry.getKey() + " -> " + entry.getValue());
        }

        // Grouping: C++ groups["orders"].push_back("Email")
        Map<String, List<String>> groups = new HashMap<>();
        groups.computeIfAbsent("orders", k -> new ArrayList<>()).add("Email");
        groups.computeIfAbsent("orders", k -> new ArrayList<>()).add("SMS");
        row("computeIfAbsent() grouping", groups);

        stock.remove("banana");
        row("remove(\"banana\")", stock);

        section("2. LinkedHashMap (insertion order) vs TreeMap [C++: std::map]");
        Map<String, Integer> insertionOrder = new LinkedHashMap<>();
        insertionOrder.put("c", 3);
        insertionOrder.put("a", 1);
        insertionOrder.put("b", 2);
        row("LinkedHashMap keys", insertionOrder.keySet());

        Map<String, Integer> sorted = new TreeMap<>(insertionOrder);
        row("TreeMap keys [C++: std::map]", sorted.keySet());
    }
}
