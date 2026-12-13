class Order {

    private OrderState state;
    private final String orderId;

    Order(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order Id cannot be null or blank");
        }
        this.orderId = orderId;
        this.state = new PlacedState();
    }

    public String getOrderId() {
        return this.orderId;
    }

    public String getStateName() {
        return this.state.getName();
    }

    void setState(OrderState next) {
        if (next == null) {
            throw new IllegalArgumentException("State cannot be null");
        }
        this.state = next;
    }

    public void pay() {
        this.state.pay(this);
    }

    public void ship() {
        this.state.ship(this);
    }

    public void deliver() {
        this.state.deliver(this);
    }

    public void cancel() {
        this.state.cancel(this);
    }
}

enum OrderStages {
    PLACED, PAID, SHIPPED, DELIVERED, CANCELLED
}

interface OrderState {
    String getName();

    default void pay(Order s) {
        throw new IllegalStateException("Cannot pay in current state " + getName());
    }

    default void ship(Order s) {
        throw new IllegalStateException("Cannot ship in current state " + getName());
    }

    default void deliver(Order s) {
        throw new IllegalStateException("Cannot deliver in current state " + getName());
    }

    default void cancel(Order s) {
        throw new IllegalStateException("Cannot cancel in current state " + getName());
    }
}

class PlacedState implements OrderState {

    PlacedState() {
        System.out.println("Order successfully placed. Proceed to payment to confirm shipping.");
    }

    @Override
    public String getName() {
        return OrderStages.PLACED.toString();
    }

    @Override
    public void cancel(Order s) {
        System.out.println("Order is cancelled successfully");
        s.setState(new CancelledState());
    }

    @Override
    public void pay(Order s) {
        System.out.println("Payment Done successfully. Pending Shipping !");
        s.setState(new PaidState());
    }
}

class PaidState implements OrderState {

    @Override
    public String getName() {
        return OrderStages.PAID.toString();
    }

    @Override
    public void ship(Order s) {
        System.out.println("Order Shipped successfully. Item will be delivered at your doorstep soon!");
        s.setState(new ShippedState());
    }
}

class ShippedState implements OrderState {

    @Override
    public String getName() {
        return OrderStages.SHIPPED.toString();
    }

    @Override
    public void deliver(Order s) {
        System.out.println("Order Arrived !");
        s.setState(new DeliveredState());
    }
}

class DeliveredState implements OrderState {

    @Override
    public String getName() {
        return OrderStages.DELIVERED.toString();
    }
}

class CancelledState implements OrderState {

    @Override
    public String getName() {
        return OrderStages.CANCELLED.toString();
    }
}

public class StateDemo {

    private static void assertIllegalState(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalStateException for: " + label);
        } catch (IllegalStateException expected) {
            System.out.println("Blocked [" + label + "]: " + expected.getMessage());
        }
    }

    public static void main(String[] args) {
        // 1. Happy path: PLACED -> PAID -> SHIPPED -> DELIVERED
        Order o1 = new Order("ORD-101");
        assert "ORD-101".equals(o1.getOrderId());
        assert "PLACED".equals(o1.getStateName());
        assertIllegalState(o1::ship, "ship while PLACED");
        assertIllegalState(o1::deliver, "deliver while PLACED");

        o1.pay();
        assert "PAID".equals(o1.getStateName());
        assertIllegalState(o1::pay, "double pay while PAID");
        assertIllegalState(o1::deliver, "deliver before ship while PAID");
        assertIllegalState(o1::cancel, "cancel after PAID (non-cancellable rule)");

        o1.ship();
        assert "SHIPPED".equals(o1.getStateName());
        assertIllegalState(o1::cancel, "cancel while SHIPPED");
        assertIllegalState(o1::ship, "double ship while SHIPPED");

        o1.deliver();
        assert "DELIVERED".equals(o1.getStateName());
        assertIllegalState(o1::pay, "pay after DELIVERED");
        assertIllegalState(o1::cancel, "cancel after DELIVERED");

        // 2. Valid cancel before payment: PLACED -> CANCELLED
        Order o2 = new Order("ORD-102");
        o2.cancel();
        assert "CANCELLED".equals(o2.getStateName());
        assertIllegalState(o2::pay, "pay after CANCELLED");
        assertIllegalState(o2::ship, "ship after CANCELLED");

        // 3. Invalid orderId guard
        try {
            new Order("   ");
            throw new AssertionError("Expected IllegalArgumentException for blank orderId");
        } catch (IllegalArgumentException expected) {
            System.out.println("Blocked [blank orderId]: " + expected.getMessage());
        }

        System.out.println("ALL P15 STATE ASSERTIONS PASSED!");
    }
}
