// 4d. Deque (Queue/Stack) & PriorityQueue (Min/Max Heap) vs C++ STL
// Compile: javac -d runs QueueAndHeapDemo.java
// Run:     java -cp runs QueueAndHeapDemo

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.PriorityQueue;

public class QueueAndHeapDemo {
    record Job(String name, int priority) {}

    private static void section(String title) {
        System.out.println("\n========== " + title + " ==========");
    }

    private static void row(String label, Object value) {
        System.out.printf("  %-34s : %s%n", label, value);
    }

    public static void main(String[] args) {
        section("1. Deque as FIFO Queue [C++: std::queue]");
        Deque<String> queue = new ArrayDeque<>();
        queue.offerLast("Alice"); // C++: q.push("Alice")
        queue.offerLast("Bob");
        row("peekFirst() [C++: q.front()]", queue.peekFirst());
        row("pollFirst() [C++: q.pop()]", queue.pollFirst());
        row("remaining queue", queue);

        section("2. Deque as LIFO Stack [C++: std::stack]");
        Deque<String> stack = new ArrayDeque<>();
        stack.push("Page1"); // C++: st.push(...)
        stack.push("Page2");
        row("peek() [C++: st.top()]", stack.peek());
        row("pop()  [C++: st.pop()]", stack.pop());
        row("remaining stack", stack);

        section("3. PriorityQueue: Min-Heap (default) vs Max-Heap");
        // Watch out! C++ priority_queue is MAX-heap; Java PriorityQueue is MIN-heap!
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        minHeap.offer(30);
        minHeap.offer(10);
        minHeap.offer(20);
        row("Min-Heap poll() order", minHeap.poll() + ", " + minHeap.poll() + ", " + minHeap.poll());

        // C++ default: priority_queue<int>
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
        maxHeap.offer(30);
        maxHeap.offer(10);
        maxHeap.offer(20);
        row("Max-Heap poll() order", maxHeap.poll() + ", " + maxHeap.poll() + ", " + maxHeap.poll());

        section("4. Custom Object Heap (Comparator)");
        PriorityQueue<Job> jobs = new PriorityQueue<>(Comparator.comparingInt(Job::priority));
        jobs.offer(new Job("Low-Log", 5));
        jobs.offer(new Job("Urgent-Alert", 1));
        jobs.offer(new Job("Medium-Email", 3));
        while (!jobs.isEmpty()) {
            row("jobs.poll()", jobs.poll());
        }
    }
}
