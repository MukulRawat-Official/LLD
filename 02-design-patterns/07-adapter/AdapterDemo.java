import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Standardized outcome returned by the internal payment contract.
 */
record PaymentResult(boolean success, String transactionId, String message) {
    PaymentResult {
        transactionId = transactionId == null ? "" : transactionId;
        message = message == null ? "" : message;
    }
}

/**
 * Target interface expected by CheckoutService.
 */
interface PaymentGateway {
    PaymentResult charge(String orderId, double amount, String currency);

    PaymentResult refund(String transactionId, double amount);
}

final class StripeDeclinedException extends RuntimeException {
    StripeDeclinedException(String message) {
        super(message);
    }
}

/**
 * Adaptee A (unmodifiable 3rd-party SDK): expects minor units (cents/paise) and throws on decline.
 */
final class StripeSdk {
    public String createCharge(long amountInMinorUnits, String currencyCode, String reference) {
        if (amountInMinorUnits > 1_000_000L || "BLOCKED".equalsIgnoreCase(currencyCode)) {
            throw new StripeDeclinedException("Card declined for ref=" + reference);
        }
        return "STRP-TXN-" + reference + "-" + amountInMinorUnits;
    }

    public String createRefund(String stripeToken, long amountInMinorUnits) {
        if (stripeToken == null || !stripeToken.startsWith("STRP-TXN-")) {
            throw new StripeDeclinedException("Unknown Stripe token: " + stripeToken);
        }
        return "STRP-REF-" + stripeToken + "-" + amountInMinorUnits;
    }
}

record RazorpayResponse(int statusCode, String refId, String reason) {
}

/**
 * Adaptee B (unmodifiable legacy/regional SDK): different param order and numeric status codes.
 */
final class RazorpaySdk {
    public RazorpayResponse capturePayment(String currency, String orderRef, double amount) {
        if (amount > 10_000.0) {
            return new RazorpayResponse(402, "", "Limit exceeded");
        }
        return new RazorpayResponse(200, "RZP-" + orderRef, "Captured " + currency + " " + amount);
    }

    public RazorpayResponse reversePayment(double amount, String refId) {
        if (refId == null || !refId.startsWith("RZP-")) {
            return new RazorpayResponse(404, "", "Reference not found");
        }
        return new RazorpayResponse(200, "RZP-REF-" + refId, "Reversed " + amount);
    }
}

final class PaymentValidation {
    private PaymentValidation() {
    }

    static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be null or blank");
        }
    }

    static void requirePositiveAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0.0) {
            throw new IllegalArgumentException("amount must be > 0, got: " + amount);
        }
    }

    static long toMinorUnits(double amount) {
        return BigDecimal.valueOf(amount)
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}

/**
 * Object Adapter for StripeSdk: implements PaymentGateway and holds StripeSdk.
 */
class StripePaymentAdapter implements PaymentGateway {
    private final StripeSdk sdk;

    StripePaymentAdapter(StripeSdk sdk) {
        if (sdk == null) {
            throw new IllegalArgumentException("StripeSdk must not be null");
        }
        this.sdk = sdk;
    }

    @Override
    public PaymentResult charge(String orderId, double amount, String currency) {
        PaymentValidation.requireNonBlank(orderId, "orderId");
        PaymentValidation.requireNonBlank(currency, "currency");
        PaymentValidation.requirePositiveAmount(amount);

        long minorUnits = PaymentValidation.toMinorUnits(amount);
        try {
            String token = sdk.createCharge(minorUnits, currency, orderId);
            return new PaymentResult(true, token, "Stripe charge succeeded");
        } catch (StripeDeclinedException ex) {
            return new PaymentResult(false, "", "Stripe declined: " + ex.getMessage());
        }
    }

    @Override
    public PaymentResult refund(String transactionId, double amount) {
        PaymentValidation.requireNonBlank(transactionId, "transactionId");
        PaymentValidation.requirePositiveAmount(amount);

        long minorUnits = PaymentValidation.toMinorUnits(amount);
        try {
            String refundId = sdk.createRefund(transactionId, minorUnits);
            return new PaymentResult(true, refundId, "Stripe refund succeeded");
        } catch (StripeDeclinedException ex) {
            return new PaymentResult(false, "", "Stripe refund failed: " + ex.getMessage());
        }
    }
}

/**
 * Object Adapter for RazorpaySdk: reorders params and translates status codes.
 */
class RazorpayPaymentAdapter implements PaymentGateway {
    private final RazorpaySdk sdk;

    RazorpayPaymentAdapter(RazorpaySdk sdk) {
        if (sdk == null) {
            throw new IllegalArgumentException("RazorpaySdk must not be null");
        }
        this.sdk = sdk;
    }

    @Override
    public PaymentResult charge(String orderId, double amount, String currency) {
        PaymentValidation.requireNonBlank(orderId, "orderId");
        PaymentValidation.requireNonBlank(currency, "currency");
        PaymentValidation.requirePositiveAmount(amount);

        RazorpayResponse resp = sdk.capturePayment(currency, orderId, amount);
        if (resp.statusCode() == 200) {
            return new PaymentResult(true, resp.refId(), resp.reason());
        }
        return new PaymentResult(false, "", "Razorpay error " + resp.statusCode() + ": " + resp.reason());
    }

    @Override
    public PaymentResult refund(String transactionId, double amount) {
        PaymentValidation.requireNonBlank(transactionId, "transactionId");
        PaymentValidation.requirePositiveAmount(amount);

        RazorpayResponse resp = sdk.reversePayment(amount, transactionId);
        if (resp.statusCode() == 200) {
            return new PaymentResult(true, resp.refId(), resp.reason());
        }
        return new PaymentResult(false, "", "Razorpay refund error " + resp.statusCode() + ": " + resp.reason());
    }
}

/**
 * Client: depends strictly on PaymentGateway with zero vendor SDK imports/references.
 */
class CheckoutService {
    private final PaymentGateway gateway;

    CheckoutService(PaymentGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway, "PaymentGateway must not be null");
    }

    public PaymentResult payOrder(String orderId, double amount, String currency) {
        return gateway.charge(orderId, amount, currency);
    }

    public PaymentResult refundOrder(String transactionId, double amount) {
        return gateway.refund(transactionId, amount);
    }
}

public class AdapterDemo {
    public static void main(String[] args) {
        // 1. Stripe charge (minor-unit precision edge case: 19.99 -> 1999, not 1998) + refund
        CheckoutService stripeCheckout = new CheckoutService(new StripePaymentAdapter(new StripeSdk()));
        PaymentResult sCharge = stripeCheckout.payOrder("ORD-101", 19.99, "USD");
        assert sCharge.success();
        assert sCharge.transactionId().equals("STRP-TXN-ORD-101-1999");

        PaymentResult sRefund = stripeCheckout.refundOrder(sCharge.transactionId(), 19.99);
        assert sRefund.success();
        assert sRefund.transactionId().equals("STRP-REF-STRP-TXN-ORD-101-1999-1999");

        // 2. Razorpay charge + refund
        CheckoutService razorCheckout = new CheckoutService(new RazorpayPaymentAdapter(new RazorpaySdk()));
        PaymentResult rCharge = razorCheckout.payOrder("ORD-202", 149.50, "INR");
        assert rCharge.success();
        assert rCharge.transactionId().equals("RZP-ORD-202");

        PaymentResult rRefund = razorCheckout.refundOrder(rCharge.transactionId(), 149.50);
        assert rRefund.success();
        assert rRefund.transactionId().equals("RZP-REF-RZP-ORD-202");

        // 3. Vendor declines translate cleanly into failed PaymentResult (no leaked exceptions)
        PaymentResult sDeclined = stripeCheckout.payOrder("ORD-102", 20_000.0, "USD");
        assert !sDeclined.success();
        assert sDeclined.message().startsWith("Stripe declined:");

        PaymentResult rDeclined = razorCheckout.payOrder("ORD-203", 20_000.0, "INR");
        assert !rDeclined.success();
        assert rDeclined.message().startsWith("Razorpay error 402:");

        // 4. Invalid-input guards
        assertThrowsIAE(() -> new StripePaymentAdapter(null));
        assertThrowsIAE(() -> new RazorpayPaymentAdapter(null));
        assertThrowsIAE(() -> stripeCheckout.payOrder(" ", 10.0, "USD"));
        assertThrowsIAE(() -> stripeCheckout.payOrder("ORD-103", 0.0, "USD"));
        assertThrowsIAE(() -> razorCheckout.payOrder("ORD-204", -5.0, "INR"));
        assertThrowsIAE(() -> razorCheckout.payOrder("ORD-204", 10.0, " "));

        System.out.println("AdapterDemo: all assertions passed!");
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
