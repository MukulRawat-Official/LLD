// 2. interface vs abstract class, @Override, Polymorphism & Composition (has-a > is-a)
// Compile: javac -d out 01-java-for-lld/2-interface-vs-abstract/InterfaceVsAbstract.java
// Run:     java -cp out InterfaceVsAbstract

// interface = pure capability contract ("can do") — no instance state
// Note: interface methods are `public abstract` by default (protected is NOT allowed).
// Java 9+ also allows `default` methods (public fallback) and `private` methods (interface-internal helpers).
interface NotificationChannel {
    void send(String recipient, String message); // contract method: implementers MUST override as public
}

// abstract class = shared partial implementation + state ("is a")
abstract class BaseChannel implements NotificationChannel {
    protected final String senderName;

    protected BaseChannel(String senderName) {
        this.senderName = senderName;
    }

    // protected = internal/subclass helper, NOT part of NotificationChannel contract
    protected void logDelivery(String recipient) {
        System.out.println("  [LOG] Delivered to " + recipient + " via " + senderName);
    }
}

// inheritance
class EmailChannel extends BaseChannel {
    public EmailChannel() { super("OrderMailer"); }

    // @Override + public = method required by NotificationChannel interface
    @Override
    public void send(String recipient, String message) {
        System.out.println("EMAIL -> " + recipient + ": " + message);
        logDelivery(recipient);
    }
}

class SmsChannel implements NotificationChannel {
    // @Override + public = comes from NotificationChannel interface
    @Override
    public void send(String recipient, String message) {
        System.out.println(formatSms(recipient, message));
    }

    // private (no @Override) = internal helper belonging ONLY to SmsChannel
    private String formatSms(String recipient, String message) {
        return "SMS -> " + recipient + ": " + message;
    }
}

// Composition: AlertService HAS-A NotificationChannel (swappable, no inheritance lock-in)
class AlertService {
    private NotificationChannel channel;

    public AlertService(NotificationChannel channel) {
        this.channel = channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public void notifyUser(String user, String msg) {
        channel.send(user, msg); // runtime polymorphism
    }
}

public class InterfaceVsAbstract {
    public static void main(String[] args) {
        AlertService alerts = new AlertService(new EmailChannel());
        alerts.notifyUser("mukul@dev.io", "Your order shipped!");

        alerts.setChannel(new SmsChannel());
        alerts.notifyUser("+91-99999-00000", "OTP is 4829");
    }
}
