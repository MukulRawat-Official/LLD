// 6. SDE-2 Concurrency — AtomicInteger, ConcurrentHashMap, volatile & ReentrantLock
// Compile: javac -d out 01-java-for-lld/6-concurrency-for-lld/ConcurrencyForLLD.java
// Run:     java -cp out ConcurrencyForLLD

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

class SeatBookingManager {
    // Thread-safe map + lock per seat (fine-grained locking: Seat A1 never blocks Seat A2!)
    private final ConcurrentHashMap<String, Boolean> booked = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ReentrantLock> seatLocks = new ConcurrentHashMap<>();
    private final AtomicInteger totalBookings = new AtomicInteger(0);
    private volatile boolean theaterOpen = true; // visible across threads immediately

    public boolean tryBookSeat(String seatId, String user) {
        if (!theaterOpen) return false;
        ReentrantLock lock = seatLocks.computeIfAbsent(seatId, k -> new ReentrantLock());
        if (!lock.tryLock()) {
            System.out.println(user + " could not acquire lock for " + seatId);
            return false;
        }
        try {
            if (Boolean.TRUE.equals(booked.get(seatId))) {
                System.out.println(user + " failed: " + seatId + " already booked");
                return false;
            }
            booked.put(seatId, true);
            totalBookings.incrementAndGet();
            System.out.println(user + " SUCCESSFULLY booked " + seatId);
            return true;
        } finally {
            lock.unlock(); // ALWAYS unlock in finally!
        }
    }

    public int getTotalBookings() { return totalBookings.get(); }
}

public class ConcurrencyForLLD {
    public static void main(String[] args) throws InterruptedException {
        SeatBookingManager mgr = new SeatBookingManager();

        // Simulate 2 users racing for Seat A1 at the exact same instant
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);

        Runnable user1 = () -> { await(startGate); mgr.tryBookSeat("A1", "User-1"); };
        Runnable user2 = () -> { await(startGate); mgr.tryBookSeat("A1", "User-2"); };

        pool.submit(user1);
        pool.submit(user2);
        startGate.countDown(); // release both threads simultaneously

        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("Total confirmed bookings (must be 1): " + mgr.getTotalBookings());
    }

    private static void await(CountDownLatch latch) {
        try { latch.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
