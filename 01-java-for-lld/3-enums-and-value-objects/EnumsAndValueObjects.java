// 3. Rich Java Enums, Records (Immutable Value Objects), equals/hashCode & UUID
// Compile: javac -d out 01-java-for-lld/3-enums-and-value-objects/EnumsAndValueObjects.java
// Run:     java -cp out EnumsAndValueObjects

import java.util.Objects;
import java.util.UUID;

// Rich enum: constants carry data + behavior (eliminates switch/if-else chains!)
enum VehicleType {
    BIKE(10.0),
    CAR(25.0),
    TRUCK(50.0);

    private final double hourlyRate;

    VehicleType(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public double calculateFee(int hours) {
        return hourlyRate * hours;
    }
}

// Java 21 `record`: concise immutable class with auto constructor, getters, equals, hashCode, toString
record Money(double amount, String currency) {
    Money {
        if (amount < 0) throw new IllegalArgumentException("Negative money");
    }
}

// Classic class with manual equals() & hashCode() (required when used as HashMap keys / Set items)
class SeatKey {
    private final String showId;
    private final String seatNo;

    public SeatKey(String showId, String seatNo) {
        this.showId = showId;
        this.seatNo = seatNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SeatKey other)) return false;
        return Objects.equals(showId, other.showId) && Objects.equals(seatNo, other.seatNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(showId, seatNo);
    }
}

public class EnumsAndValueObjects {
    public static void main(String[] args) {
        // enum declaration
        VehicleType type = VehicleType.CAR;

        // record declaration
        Money mn = new Money(type.calculateFee(3), "INR");
        System.out.println(type + " 3h fee = " + mn);

        String txnId = UUID.randomUUID().toString();
        System.out.println("Generated UUID: " + txnId);

        SeatKey s1 = new SeatKey("SHOW-1", "A1");
        SeatKey s2 = new SeatKey("SHOW-1", "A1");
        System.out.println("s1.equals(s2)? " + s1.equals(s2));
    }
}
