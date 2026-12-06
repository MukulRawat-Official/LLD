// 4e. Custom Comparator Demo - Lambdas, Multi-field Tie-breakers, 2D Lists & Heaps
// Compile: javac -d runs ComparatorDemo.java
// Run:     java -cp runs ComparatorDemo

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ComparatorDemo {
    record Player(String name, int score) {}

    private static void section(String title) {
        System.out.println("\n========== " + title + " ==========");
        System.out.printf("  %-44s | %-10s | %s%n", "Operation", "Time", "Result");
        System.out.println("  " + "-".repeat(78));
    }

    private static void row(String op, String tc, Object value) {
        System.out.printf("  %-44s | %-10s | %s%n", op, tc, value);
    }

    public static void main(String[] args) {
        // --- 1. Strings / Custom Lambda ---
        section("1. STRINGS (Lambda vs Comparator.comparingInt)");
        List<String> words = new ArrayList<>(List.of("apple", "hi", "banana", "cat"));
        row("initial words", "-", words);

        // Return < 0 if a comes first, > 0 if b comes first (use Integer.compare to avoid overflow)
        words.sort((a, b) -> Integer.compare(a.length(), b.length()));
        row("lambda: sort by length ASC", "O(n log n)", words);

        words.sort(Comparator.comparingInt(String::length).reversed());
        row("comparingInt(length).reversed() DESC", "O(n log n)", words);

        // --- 2. Objects / Records with Tie-Breaker (LLD style) ---
        section("2. OBJECTS / RECORDS WITH TIE-BREAKER");
        List<Player> players = new ArrayList<>(List.of(
                new Player("Zara", 90),
                new Player("Amit", 90),
                new Player("Neha", 95)
        ));
        players.sort(Comparator.comparingInt(Player::score).reversed()
                               .thenComparing(Player::name));
        row("score DESC, then name ASC", "O(n log n)", players);

        // Same thing in lambda style (swap a & b for DESC)
        players.sort((a, b) -> {
            int cmp = Integer.compare(b.score(), a.score());
            return cmp != 0 ? cmp : a.name().compareTo(b.name());
        });
        row("lambda: score DESC, then name ASC", "O(n log n)", players);

        // --- 3. 2D List<List<Integer>> & int[][] ---
        section("3. 2D LIST (C++ vector<vector<int>>) & int[][]");
        List<List<Integer>> grid = new ArrayList<>(List.of(
                List.of(2, 5),
                List.of(1, 9),
                List.of(2, 1),
                List.of(1, 3)
        ));

        // Sort by index 0 ASC, tie-break by index 1 ASC
        grid.sort((a, b) -> {
            int cmp = Integer.compare(a.get(0), b.get(0));
            return cmp != 0 ? cmp : Integer.compare(a.get(1), b.get(1));
        });
        row("grid: idx 0 ASC, then idx 1 ASC", "O(n log n)", grid);

        // Full lexicographical sort across all indices (handles different inner list lengths)
        List<List<Integer>> ragged = new ArrayList<>(List.of(
                List.of(1, 2, 3),
                List.of(1, 2),
                List.of(1, 1, 9)
        ));
        ragged.sort((a, b) -> {
            int len = Math.min(a.size(), b.size());
            for (int i = 0; i < len; i++) {
                int cmp = Integer.compare(a.get(i), b.get(i));
                if (cmp != 0) return cmp;
            }
            return Integer.compare(a.size(), b.size());
        });
        row("ragged: full lexicographical sort", "O(n log n)", ragged);

        // Bonus 1-liner for primitive 2D arrays
        int[][] matrix = {{2, 5}, {1, 9}, {2, 1}, {1, 3}};
        Arrays.sort(matrix, Arrays::compare);
        row("Arrays.sort(matrix, Arrays::compare)", "O(n log n)", Arrays.deepToString(matrix));

        // --- 4. Same Comparator in PriorityQueue ---
        section("4. SAME COMPARATOR IN PRIORITYQUEUE");
        PriorityQueue<Player> leaderboard = new PriorityQueue<>(
                Comparator.comparingInt(Player::score).reversed()
                          .thenComparing(Player::name)
        );
        leaderboard.addAll(players);
        while (!leaderboard.isEmpty()) {
            row("leaderboard.poll() [top scorer first]", "O(log n)", leaderboard.poll());
        }
    }
}
