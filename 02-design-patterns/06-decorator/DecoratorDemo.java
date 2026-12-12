// P06 Decorator: Coffee Shop Billing with Stackable Add-ons
// Run with: javac -d runs DecoratorDemo.java && java -ea -cp runs DecoratorDemo

import java.math.BigDecimal;

interface Coffee {
    BigDecimal getCost();
    String getDescription();
}

abstract class CoffeeDecorator implements Coffee {
    private final Coffee decoratee;

    protected CoffeeDecorator(Coffee coffee) {
        if (coffee == null) {
            throw new IllegalArgumentException("Coffee cannot be null");
        }
        this.decoratee = coffee;
    }

    @Override
    public String getDescription() {
        return decoratee.getDescription();
    }

    @Override
    public BigDecimal getCost() {
        return decoratee.getCost();
    }
}

class SteamedMilk extends CoffeeDecorator {
    private static final BigDecimal COST = new BigDecimal("0.50");

    SteamedMilk(Coffee coffee) {
        super(coffee);
    }

    @Override
    public BigDecimal getCost() {
        return super.getCost().add(COST);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Steamed Milk";
    }
}

class CaramelSyrup extends CoffeeDecorator {
    private static final BigDecimal COST = new BigDecimal("1.00");

    CaramelSyrup(Coffee coffee) {
        super(coffee);
    }

    @Override
    public BigDecimal getCost() {
        return super.getCost().add(COST);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Caramel Syrup";
    }
}

class Espresso implements Coffee {
    private static final BigDecimal COST = new BigDecimal("5.00");

    @Override
    public BigDecimal getCost() {
        return COST;
    }

    @Override
    public String getDescription() {
        return "Espresso";
    }
}

class Decaf implements Coffee {
    private static final BigDecimal COST = new BigDecimal("3.00");

    @Override
    public BigDecimal getCost() {
        return COST;
    }

    @Override
    public String getDescription() {
        return "Decaf Coffee";
    }
}

public class DecoratorDemo {
    public static void printReceipt(Coffee coffee) {
        if (coffee == null) {
            throw new IllegalArgumentException("Coffee cannot be null");
        }
        System.out.println("Coffee: %s%nPrice: $%.2f".formatted(coffee.getDescription(), coffee.getCost()));
    }

    public static void main(String[] args) {
        Coffee espresso = new Espresso();
        printReceipt(espresso);
        assert espresso.getCost().compareTo(new BigDecimal("5.00")) == 0;

        Coffee decaf = new Decaf();
        printReceipt(decaf);
        assert decaf.getCost().compareTo(new BigDecimal("3.00")) == 0;

        Coffee custom = new CaramelSyrup(new CaramelSyrup(new SteamedMilk(new Espresso())));
        printReceipt(custom);
        assert custom.getDescription().equals("Espresso + Steamed Milk + Caramel Syrup + Caramel Syrup");
        assert custom.getCost().compareTo(new BigDecimal("7.50")) == 0;

        try {
            new SteamedMilk(null);
            assert false : "Expected IllegalArgumentException for null coffee";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected null-wrap error: " + e.getMessage());
        }
    }
}
