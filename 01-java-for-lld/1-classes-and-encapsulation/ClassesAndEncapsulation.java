// 1. Classes, Encapsulation, Constructors, `this`, `static` & `final`
// Compile: javac -d out 01-java-for-lld/1-classes-and-encapsulation/ClassesAndEncapsulation.java
// Run:     java -cp out ClassesAndEncapsulation

class ParkingTicket {
    // static = shared across all ParkingTicket instances (class-level)
    private static int nextId = 1;

    // final = cannot be reassigned after constructor completes (immutability!)
    private final int ticketId;
    private final String plateNumber;
    private final long entryTimeMs;
    private boolean paid; // mutable state guarded by methods

    public ParkingTicket(String plateNumber) {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Plate number cannot be empty");
        }
        this.ticketId = nextId++; // `this` disambiguates field vs parameter
        this.plateNumber = plateNumber;
        this.entryTimeMs = System.currentTimeMillis();
        this.paid = false;
    }

    public int getTicketId() { return ticketId; }
    public String getPlateNumber() { return plateNumber; }
    public boolean isPaid() { return paid; }

    public void markPaid() {
        if (this.paid) {
            throw new IllegalStateException("Ticket #" + ticketId + " is already paid");
        }
        this.paid = true;
    }

    @Override
    public String toString() {
        return "Ticket#%d [%s, paid=%b]".formatted(ticketId, plateNumber, paid);
    }
}

public class ClassesAndEncapsulation {
    public static void main(String[] args) {
        ParkingTicket t1 = new ParkingTicket("KA-01-AB-1234");
        ParkingTicket t2 = new ParkingTicket("MH-12-XY-9999");

        t1.markPaid();
        System.out.println(t1);
        System.out.println(t2);

        try {
            new ParkingTicket("   "); // triggers validation
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }
    }
}
