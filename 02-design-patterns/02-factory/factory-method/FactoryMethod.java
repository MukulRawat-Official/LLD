
enum messageType {EMAIL, PUSH, SMS};

interface Notification
{
    public void sendMessage(String toUser,String Message);
    static void checkIsNull(String sentence, String message){
        if(sentence == null || sentence.isBlank()){
            throw new IllegalArgumentException("Invalid %s given".formatted(message));
        }
    }
};


class EmailNotification implements Notification
{

private final String fromUser;

EmailNotification(String user){
    Notification.checkIsNull(user, "User Email Id"); 
    this.fromUser = user;
}

@Override
public void sendMessage(String toUser, String Message)
{
    Notification.checkIsNull(toUser, "End User Address");
    if(!toUser.contains("@")){
        throw new IllegalArgumentException("Invalid Email Id");
    }
    System.out.printf("Email Message sent to = %s\n from user= %s Message = %s\n",fromUser, toUser,Message);
}
}

class SMSNotification implements Notification
{

private final String fromUser;
SMSNotification(String user){
    Notification.checkIsNull(user, "User Email Id"); 
    this.fromUser = user;
}

@Override
public void sendMessage(String toUser, String Message)
{
    Notification.checkIsNull(toUser, "End User Address");
    System.out.printf("SMS sent to = %s\nMessage from %s = %s\n", fromUser, toUser,Message);
}
}

class PushNotification implements Notification
{

@Override
public void sendMessage(String toUser, String Message)
{
    Notification.checkIsNull(toUser, "End User Address");
    System.out.printf("Push Notification sent to = %s\nMessage = %s\n", toUser,Message);
}
}



abstract class NotificationFactory {
    // Factory Method — each subclass overrides this to return its own Notification
    protected abstract Notification createNotification();

    // Shared workflow — inherited by every channel (including WhatsApp!)
    public void sendNotification(String toUser, String message) {
        Notification.checkIsNull(toUser, "Recipient");
        Notification.checkIsNull(message, "Message");
        System.out.println("[LOG] Sending notification to: " + toUser);

        Notification notification = createNotification(); // USES-A (local var, not a field)
        notification.sendMessage(toUser, message);
    }
}


class SMSNotificationfactory extends NotificationFactory{
    private final String fromUser;
    
    SMSNotificationfactory(String fromUser){
        Notification.checkIsNull(fromUser, "Sender");
        this.fromUser = fromUser;
    }
    
    @Override
    public Notification createNotification(){
        return new SMSNotification(fromUser);
    }
}

class EmailNotificationfactory extends NotificationFactory{
    private final String fromUser;
    
    EmailNotificationfactory(String fromUser){
        Notification.checkIsNull(fromUser, "Sender");
        this.fromUser = fromUser;
    }
    
    @Override
    public Notification createNotification(){
        return new EmailNotification(fromUser);
    }
}

class PushNotificationfactory extends NotificationFactory{    
    @Override
    public Notification createNotification(){
        return new PushNotification();
    }
}


public class FactoryMethod {
    public static void main(String[] args) {
        // 1. Happy paths via base NotificationFactory (shared validate + log + send)
        NotificationFactory emailFactory = new EmailNotificationfactory("noreply@shop.com");
        emailFactory.sendNotification("mukul@gmail.com", "Order shipped!");

        NotificationFactory smsFactory = new SMSNotificationfactory("+91-1800-000");
        smsFactory.sendNotification("+91-9876543210", "OTP: 482910");

        NotificationFactory pushFactory = new PushNotificationfactory();
        pushFactory.sendNotification("fcm-token-9f8a7b", "Rider arrived");

        // 2. Negative tests (fail-fast validation)
        try {
            emailFactory.sendNotification("invalid-email", "Hello");
            assert false : "Expected IllegalArgumentException for invalid email";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected invalid email error: " + e.getMessage());
        }

        try {
            pushFactory.sendNotification("fcm-token-9f8a7b", "   ");
            assert false : "Expected IllegalArgumentException for blank message";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected blank message error: " + e.getMessage());
        }

        try {
            new EmailNotificationfactory("   ");
            assert false : "Expected IllegalArgumentException for blank sender";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected blank sender error: " + e.getMessage());
        }
    }
}
