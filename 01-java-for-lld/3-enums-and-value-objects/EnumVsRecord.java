// 3b. Enum vs Record — Built-in Functions, Capabilities & How to Access Them
// Compile: javac -d out 01-java-for-lld/3-enums-and-value-objects/EnumVsRecord.java
// Run:     java -cp out EnumVsRecord

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/*
 * ENUM vs RECORD (When to use which):
 * - enum:   Fixed, finite set of compile-time constants (no `new`, compare with `==`).
 *           Constants are `public static final` singleton objects; constructor is implicitly `private`.
 *           LLD examples: VehicleType, OrderStatus, Direction, Currency.
 * - record: Unlimited runtime combinations of immutable data (created with `new`, compare with `.equals()`).
 *           Auto-generates `private final` fields, constructor, no-`get` accessors, equals(), hashCode(), toString().
 *           No setters exist; cannot `extends` another class or add extra non-static fields (can `implements` interfaces).
 *           LLD examples: Price(amount, currency), SeatKey(row, col), Location(lat, lng).
 */

// Fixed, finite set of options -> enum (can also hold fields + custom methods)
enum Currency {
    INR("Rs."),
    USD("$"),
    EUR("EUR");

    private final String symbol;

    Currency(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}

// Unlimited runtime combinations -> record (can `implements` interfaces, add methods & static factories)
record Price(double amount, Currency currency) {
    // Compact constructor for validation
    Price {
        if (amount < 0) throw new IllegalArgumentException("Negative price");
    }

    // Custom instance method
    public String display() {
        return "%s %.2f".formatted(currency.getSymbol(), amount);
    }

    // Immutable update ("wither" pattern — returns a new Price instead of mutating)
    public Price withAmount(double newAmount) {
        return new Price(newAmount, currency);
    }

    // Static factory helper
    public static Price zero(Currency currency) {
        return new Price(0.0, currency);
    }
}

public class EnumVsRecord {
    private static void section(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }

    private static void row(String label, Object value) {
        System.out.printf("  %-28s : %s%n", label, value);
    }

    public static void main(String[] args) {
        // === 1. BUILT-IN ENUM METHODS & TOOLS ===
        section("1. ENUM (Currency)");
        Currency c = Currency.INR;

        // name(), ordinal() (0-based position), compareTo() (compares ordinals), ==
        row("c.name()", c.name());
        row("c.ordinal()", c.ordinal());
        row("INR.compareTo(EUR)", c.compareTo(Currency.EUR));
        row("c == Currency.INR", c == Currency.INR);
        row("c.getSymbol()", c.getSymbol());

        // Static compiler-generated methods: valueOf(String) & values()
        Currency parsed = Currency.valueOf("USD");
        row("Currency.valueOf(\"USD\")", parsed);
        row("Currency.values()", Arrays.toString(Currency.values()));

        // Modern switch expression (compiler checks all enum cases are covered)
        String region = switch (parsed) {
            case INR -> "India";
            case USD -> "US";
            case EUR -> "Europe";
        };
        row("switch (USD) -> region", region);

        // EnumSet & EnumMap (fast bitset/array-backed collections specifically for enums)
        EnumSet<Currency> supported = EnumSet.of(Currency.INR, Currency.USD);
        EnumMap<Currency, Double> inrRate = new EnumMap<>(Currency.class);
        inrRate.put(Currency.INR, 1.0);
        inrRate.put(Currency.USD, 84.0);
        row("EnumSet.of(INR, USD)", supported);
        row("EnumMap (USD -> INR)", inrRate.get(Currency.USD));

        // === 2. BUILT-IN RECORD METHODS & PATTERNS ===
        section("2. RECORD (Price)");
        Price p = new Price(250.0, c);
        Price same = new Price(250.0, Currency.INR);

        // Auto-generated no-`get` accessors (p.amount is a compile error; no setters)
        row("p.amount()", p.amount());
        row("p.currency()", p.currency());

        // Auto-generated toString(), equals(), hashCode()
        row("p.toString()", p);
        row("p.equals(same)", p.equals(same));
        row("same hashCode()", p.hashCode() == same.hashCode());

        // Works directly in HashSet / HashMap keys without manual equals/hashCode
        Set<Price> uniquePrices = new HashSet<>();
        uniquePrices.add(p);
        uniquePrices.add(same);
        row("HashSet dedup size", uniquePrices.size());

        // Custom method, immutable wither, and static factory
        Price updated = p.withAmount(500.0);
        Price freeUsd = Price.zero(Currency.USD);
        row("p.display()", p.display());
        row("p.withAmount(500.0)", updated.display());
        row("Price.zero(USD)", freeUsd.display());
    }
}
