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

@Override
public void sendMessage(String toUser, String Message)
{
    Notification.checkIsNull(toUser, "End User Address");
    if(!toUser.contains("@")){
        throw new IllegalArgumentException("Invalid Email Id");
    }
    System.out.printf("Email Message sent to = %s\nMessage = %s\n", toUser,Message);
}
}

class SMSNotification implements Notification
{

@Override
public void sendMessage(String toUser, String Message)
{
    Notification.checkIsNull(toUser, "End User Address");
    System.out.printf("SMS sent to = %s\nMessage = %s\n", toUser,Message);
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



class NotificationFactory
{
    static  Notification createFactoryObject(messageType type){
    if (type == null) throw new IllegalArgumentException("Channel type cannot be null");

    return switch (type) {
    case EMAIL -> new EmailNotification();
    case PUSH  -> new PushNotification();
    case SMS   -> new SMSNotification();
    };
    }
}

public class SimpleFactory
{
    public static void main(String[] args){
        // 1. Happy paths (client only knows Notification interface, never concrete classes)
        Notification email = NotificationFactory.createFactoryObject(messageType.EMAIL);
        email.sendMessage("mukulrawat@gmail.com", "Order shipped!");

        Notification sms = NotificationFactory.createFactoryObject(messageType.SMS);
        sms.sendMessage("+91-9876543210", "OTP: 482910");

        Notification push = NotificationFactory.createFactoryObject(messageType.PUSH);
        push.sendMessage("fcm-device-token-9f8a7b", "Your rider is nearby");

        // 2. Negative tests (fail-fast validation)
        try {
            NotificationFactory.createFactoryObject(null);
            assert false : "Expected IllegalArgumentException for null channel type";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected null type error: " + e.getMessage());
        }

        try {
            NotificationFactory.createFactoryObject(messageType.EMAIL)
                    .sendMessage("invalid-email", "Hello");
            assert false : "Expected IllegalArgumentException for invalid email";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected invalid email error: " + e.getMessage());
        }

        try {
            NotificationFactory.createFactoryObject(messageType.SMS)
                    .sendMessage("   ", "Hello");
            assert false : "Expected IllegalArgumentException for blank recipient";
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Caught expected blank recipient error: " + e.getMessage());
        }
    }
}


