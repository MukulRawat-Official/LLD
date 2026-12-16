import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Standardized outcome returned by the 1-click checkout orchestrator.
 */
record CheckoutResult(boolean success, String orderId, String trackingId, String message) {
    CheckoutResult {
        orderId = orderId == null ? "" : orderId;
        trackingId = trackingId == null ? "" : trackingId;
        message = message == null ? "" : message;
    }
}

class InventoryService {
    private final Map<String, Integer> stock = new HashMap<>();

    public void addStock(String itemId, int qty) {
        if (itemId == null || itemId.isBlank() || qty <= 0) {
            throw new IllegalArgumentException("Valid itemId and positive qty required");
        }
        stock.merge(itemId, qty, Integer::sum);
    }

    public int getStock(String itemId) {
        return stock.getOrDefault(itemId, 0);
    }

    public boolean reserve(String itemId, int qty) {
        int available = getStock(itemId);
        if (qty <= 0 || available < qty) {
            return false;
        }
        stock.put(itemId, available - qty);
        return true;
    }

    public void release(String itemId, int qty) {
        if (qty > 0 && itemId != null && !itemId.isBlank()) {
            stock.merge(itemId, qty, Integer::sum);
        }
    }
}

class PaymentService {
    private final double maxLimit;
    private final AtomicLong seq = new AtomicLong(100);
    private final List<String> refundedTransactions = new ArrayList<>();

    PaymentService(double maxLimit) {
        this.maxLimit = maxLimit;
    }

    public String charge(String customerId, double amount) {
        if (amount <= 0 || amount > maxLimit) {
            return null;
        }
        return "TXN-" + customerId + "-" + seq.incrementAndGet();
    }

    public void refund(String txnId, double amount) {
        if (txnId != null && !txnId.isBlank() && amount > 0) {
            refundedTransactions.add(txnId);
        }
    }

    public List<String> getRefundedTransactions() {
        return List.copyOf(refundedTransactions);
    }
}

class ShippingService {
    private final Set<String> blockedAddresses = new HashSet<>();

    public void blockAddress(String address) {
        if (address != null && !address.isBlank()) {
            blockedAddresses.add(address);
        }
    }

    public String scheduleShipment(String orderId, String address) {
        if (address == null || address.isBlank() || blockedAddresses.contains(address)) {
            return null;
        }
        return "TRK-" + orderId;
    }
}

class NotificationService {
    private final List<String> sentMessages = new ArrayList<>();

    public void sendOrderConfirmation(String customerId, String orderId, String trackingId) {
        sentMessages.add("To " + customerId + ": order " + orderId + " shipped (" + trackingId + ")");
    }

    public List<String> getSentMessages() {
        return List.copyOf(sentMessages);
    }
}

/**
 * Facade: thin orchestrator coordinating 4 subsystems + compensating rollbacks.
 */
class OrderCheckoutFacade {
    private final InventoryService inventory;
    private final PaymentService payment;
    private final ShippingService shipping;
    private final NotificationService notifications;
    private final AtomicLong orderSeq = new AtomicLong(1000);

    OrderCheckoutFacade(
            InventoryService inventory,
            PaymentService payment,
            ShippingService shipping,
            NotificationService notifications) {
        if (inventory == null || payment == null || shipping == null || notifications == null) {
            throw new IllegalArgumentException("All checkout subsystems must be non-null");
        }
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
        this.notifications = notifications;
    }

    public CheckoutResult placeOrder(
            String customerId, String itemId, int qty, double amount, String address) {
        requireNonBlank(customerId, "customerId");
        requireNonBlank(itemId, "itemId");
        requireNonBlank(address, "address");
        if (qty <= 0) {
            throw new IllegalArgumentException("qty must be > 0, got: " + qty);
        }
        if (!Double.isFinite(amount) || amount <= 0.0) {
            throw new IllegalArgumentException("amount must be > 0, got: " + amount);
        }

        String orderId = "ORD-" + orderSeq.incrementAndGet();

        // Step 1: Reserve stock
        if (!inventory.reserve(itemId, qty)) {
            return new CheckoutResult(false, orderId, "", "Out of stock for item: " + itemId);
        }

        // Step 2: Charge payment (rollback stock on failure)
        String txnId = payment.charge(customerId, amount);
        if (txnId == null) {
            inventory.release(itemId, qty);
            return new CheckoutResult(false, orderId, "", "Payment declined; stock released");
        }

        // Step 3: Schedule shipping (rollback payment + stock on failure)
        String trackingId = shipping.scheduleShipment(orderId, address);
        if (trackingId == null) {
            payment.refund(txnId, amount);
            inventory.release(itemId, qty);
            return new CheckoutResult(false, orderId, "", "Shipping unavailable; payment refunded and stock released");
        }

        // Step 4: Send confirmation
        notifications.sendOrderConfirmation(customerId, orderId, trackingId);
        return new CheckoutResult(true, orderId, trackingId, "Order placed successfully");
    }

    private static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be null or blank");
        }
    }
}

public class FacadeDemo {
    public static void main(String[] args) {
        InventoryService inventory = new InventoryService();
        inventory.addStock("SKU-LAPTOP", 5);
        PaymentService payment = new PaymentService(2000.0);
        ShippingService shipping = new ShippingService();
        shipping.blockAddress("RESTRICTED-ZONE");
        NotificationService notifications = new NotificationService();

        OrderCheckoutFacade checkout = new OrderCheckoutFacade(inventory, payment, shipping, notifications);

        // 1. Happy path 1-click checkout
        CheckoutResult ok = checkout.placeOrder("CUST-1", "SKU-LAPTOP", 2, 1500.0, "Bengaluru-560001");
        assert ok.success();
        assert ok.trackingId().equals("TRK-" + ok.orderId());
        assert inventory.getStock("SKU-LAPTOP") == 3;
        assert notifications.getSentMessages().size() == 1;

        // 2. Payment failure -> stock must be released, no shipping or notification
        CheckoutResult payFail = checkout.placeOrder("CUST-2", "SKU-LAPTOP", 1, 5000.0, "Bengaluru-560001");
        assert !payFail.success();
        assert inventory.getStock("SKU-LAPTOP") == 3;
        assert notifications.getSentMessages().size() == 1;

        // 3. Shipping failure -> payment refunded AND stock released, no notification
        CheckoutResult shipFail = checkout.placeOrder("CUST-3", "SKU-LAPTOP", 2, 1200.0, "RESTRICTED-ZONE");
        assert !shipFail.success();
        assert inventory.getStock("SKU-LAPTOP") == 3;
        assert payment.getRefundedTransactions().size() == 1;
        assert notifications.getSentMessages().size() == 1;

        // 4. Insufficient stock
        CheckoutResult noStock = checkout.placeOrder("CUST-4", "SKU-LAPTOP", 10, 500.0, "Bengaluru-560001");
        assert !noStock.success();
        assert inventory.getStock("SKU-LAPTOP") == 3;

        // 5. Subsystems remain independently usable outside the facade
        assert inventory.reserve("SKU-LAPTOP", 1);
        assert inventory.getStock("SKU-LAPTOP") == 2;

        // 6. Invalid-input guards
        assertThrowsIAE(() -> new OrderCheckoutFacade(null, payment, shipping, notifications));
        assertThrowsIAE(() -> checkout.placeOrder(" ", "SKU-LAPTOP", 1, 100.0, "Addr"));
        assertThrowsIAE(() -> checkout.placeOrder("CUST-5", "", 1, 100.0, "Addr"));
        assertThrowsIAE(() -> checkout.placeOrder("CUST-5", "SKU-LAPTOP", 0, 100.0, "Addr"));
        assertThrowsIAE(() -> checkout.placeOrder("CUST-5", "SKU-LAPTOP", 1, -10.0, "Addr"));
        assertThrowsIAE(() -> checkout.placeOrder("CUST-5", "SKU-LAPTOP", 1, 100.0, " "));

        System.out.println("FacadeDemo: all assertions passed!");
    }

    private static void assertThrowsIAE(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
