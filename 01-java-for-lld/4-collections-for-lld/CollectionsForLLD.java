// 4. Collections for LLD — List, Map, Set, Deque, PriorityQueue + Comparator
// Compile: javac -d out 01-java-for-lld/4-collections-for-lld/CollectionsForLLD.java
// Run:     java -cp out CollectionsForLLD

import java.util.*;

public class CollectionsForLLD {
    record Task(String name, int priority) {}

    public static void main(String[] args) {
        // 1. Map + computeIfAbsent (essential for grouping: user -> expenses, topic -> subscribers)
        Map<String, List<String>> topicSubscribers = new HashMap<>();
        topicSubscribers.computeIfAbsent("orders", k -> new ArrayList<>()).add("EmailSvc");
        topicSubscribers.computeIfAbsent("orders", k -> new ArrayList<>()).add("AnalyticsSvc");
        System.out.println("Subscribers: " + topicSubscribers);

        // 2. Set (O(1) membership / preventing duplicates like booked seats)
        Set<String> bookedSeats = new HashSet<>();
        System.out.println("Book A1 first time: " + bookedSeats.add("A1"));
        System.out.println("Book A1 second time: " + bookedSeats.add("A1"));

        // 3. Deque as FIFO Queue (Snake & Ladder turn order, Rate Limiter sliding window)
        Deque<String> turnQueue = new ArrayDeque<>(List.of("Alice", "Bob", "Charlie"));
        String current = turnQueue.pollFirst();
        turnQueue.offerLast(current);
        System.out.println("Moved " + current + " to back -> " + turnQueue);

        // 4. PriorityQueue with Comparator (Elevator requests, Splitwise settlement, Nearest Spot)
        PriorityQueue<Task> minHeap = new PriorityQueue<>(Comparator.comparingInt(Task::priority));
        minHeap.offer(new Task("Low-Log", 5));
        minHeap.offer(new Task("Urgent-Alert", 1));
        minHeap.offer(new Task("Medium-Email", 3));
        while (!minHeap.isEmpty()) {
            System.out.println("Popped: " + minHeap.poll());
        }
    }
}
