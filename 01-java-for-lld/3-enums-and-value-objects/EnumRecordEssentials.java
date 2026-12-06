// 3c. Enum & Record — ONLY the 20% You Actually Need for LLD Interviews
// Compile: javac -d runs EnumRecordEssentials.java
// Run:     java -cp runs EnumRecordEssentials

// 1. enum = fixed set of states/types (compare with ==)
enum OrderStatus {
    PENDING,
    PAID,
    CANCELLED
}

// 2. record = quick immutable data object (read with field(), compare with .equals())
record ItemPrice(double amount, String currency) {}

public class EnumRecordEssentials {
    public static void main(String[] args) {
        OrderStatus status = OrderStatus.PENDING;
        status = OrderStatus.PAID;
        System.out.println("Paid? " + (status == OrderStatus.PAID));

        ItemPrice p1 = new ItemPrice(499.0, "INR");
        ItemPrice p2 = new ItemPrice(499.0, "INR");
        System.out.println("Amount: " + p1.amount() + " " + p1.currency());
        System.out.println("Same price? " + p1.equals(p2));
    }
}
