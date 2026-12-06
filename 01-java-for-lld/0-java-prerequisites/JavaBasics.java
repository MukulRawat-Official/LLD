// 0. Java Prerequisites: Print, Formatting, Strings, Loops, Switch & Built-ins
// Compile: javac -d out 01-java-for-lld/0-java-prerequisites/JavaBasics.java
// Run:     java -cp out JavaBasics

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class JavaBasics {
    public static void main(String[] args) {
        // 1. Printing & String Formatting (%s, %d, %.2f, %b, %n)
        System.out.println("--- 1. Print & Format ---");
        String user = "Mukul";
        int level = 2;
        double price = 199.5;
        boolean active = true;

        System.out.printf("User: %s | SDE-%d | Price: Rs. %.2f | Active: %b%n", user, level, price, active);
        String msg = "Ticket#%d [%s, paid=%b]".formatted(101, "KA-01", false);
        System.out.println(msg);

        // 2. String comparison (ALWAYS .equals, NEVER ==) & common String methods
        System.out.println("\n--- 2. Strings ---");
        String s1 = new String("UPI");
        String s2 = "UPI";
        System.out.println("s1 == s2 (WRONG): " + (s1 == s2));
        System.out.println("s1.equals(s2) (RIGHT): " + Objects.equals(s1, s2));
        System.out.println("isBlank('   '): " + "   ".isBlank());
        System.out.println("split: " + Arrays.toString("A1,A2,A3".split(",")));

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 3; i++) {
            sb.append("S").append(i).append(" ");
        }
        System.out.println("StringBuilder: " + sb.toString().trim());

        // 3. Primitives, Wrappers & Enhanced For-Each Loop
        System.out.println("\n--- 3. Loops & Lists ---");
        List<Integer> scores = List.of(10, 20, 30); // Integer wrapper inside generics
        int sum = 0;                                // int primitive for math
        for (int sc : scores) {
            sum += sc;
        }
        System.out.println("Sum = " + sum + ", Max(10, 25) = " + Math.max(10, 25));

        // 4. Modern Java switch expression (no break needed)
        System.out.println("\n--- 4. Switch Expression ---");
        String vehicle = "CAR";
        int rate = switch (vehicle) {
            case "BIKE" -> 10;
            case "CAR" -> 25;
            default -> 50;
        };
        System.out.println(vehicle + " hourly rate = " + rate);

        // 5. Built-ins frequently used in LLD (null guard, timestamp, UUID)
        System.out.println("\n--- 5. LLD Built-ins ---");
        String safeName = Objects.requireNonNull(user, "user cannot be null");
        long nowMs = System.currentTimeMillis();
        String id = UUID.randomUUID().toString().substring(0, 8);
        System.out.println("User=%s | ID=%s | ts=%d".formatted(safeName, id, nowMs));
    }
}
