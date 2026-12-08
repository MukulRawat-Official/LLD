interface PaymentStrategy {
    void pay(double amount);
    
    // default = inherited instance method; subclasses can call directly or override
    default void validateAmount(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Amount must be >= 0");
    }

    // static = interface utility (not inherited, cannot override); call via PaymentStrategy.requireNonBlank(...)
    static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is invalid");
        }
    }
}

class UpiPayment implements PaymentStrategy
{ 
    private final String upiId;

    UpiPayment(String upiId){
        PaymentStrategy.requireNonBlank(upiId, "UPI ID");
        if(!upiId.contains("@"))
        {
           throw new IllegalArgumentException("UPI id is invalid");
        }
        this.upiId = upiId;
    }

    @Override 
    public void pay(double amount){   
        // if(amount <= 0){
        //     throw new IllegalArgumentException ("Amount request is not valid"); 
        // }
        validateAmount(amount);
        

        /**
         *  First mistake or nuisance dont make sample idea as they are out of scope we can remove these 
         * just print that work is successfully done
         */
        // we'll make payment api or provider call
        // double sampleBalance = 10000;
        // if(sampleBalance < amount){
        //     throw new IllegalStateException("Insufficent amount");
        // } 

        System.out.printf("Payment Successful. Amount=%.2f UPI ID=%s %n", amount , upiId);  
        // or we can use
        // System.out.println("Payment Successful. Amount=%.2f UPI ID=%s".formatted(amount , upiId);
        // println take single input
    }

}

class CreditCardPayment implements PaymentStrategy {
    private final String cardNumber, cardHolder;
    
    CreditCardPayment(String cardNumber, String cardHolder){
        
        PaymentStrategy.requireNonBlank(cardNumber, "Card Number");
        PaymentStrategy.requireNonBlank(cardHolder, "Card Holder Name");

        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
    }

    private String maskCardNumber(){
        return cardNumber.substring(cardNumber.length()- 4);
    }

    @Override
    public void pay(double amount){
        validateAmount(amount);

        //payment call made 
        System.out.println("Payment of %.2f is successful by Card Ending with %s".formatted(amount,maskCardNumber()));
    }
}

class WalletPayment implements PaymentStrategy {
    private final String walletId;
    private double walletBalance; 

    WalletPayment(String walletId, double  walletBalance){
        PaymentStrategy.requireNonBlank(walletId, "Wallet Id");
        validateAmount(walletBalance);
        
        this.walletId = walletId;
        this.walletBalance = walletBalance;
    }

    public double getBalance(){
        return walletBalance;
    }

    @Override
    public void pay(double amount){
        validateAmount(amount);
        if(amount > walletBalance){
            throw new IllegalStateException("Not Sufficient Balance");
        }

        walletBalance -= amount;
        System.out.println("Payment Successful. Amount %.2f has been deducted from wallet id %s".formatted(amount,walletId));
    }   
}

class CheckoutService{
    private PaymentStrategy strategy;
    
    CheckoutService(PaymentStrategy strategy){
        if(strategy == null){
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        this.strategy = strategy;
    }

    public void setPaymentStrategy(PaymentStrategy strategy){
        if(strategy == null){
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        this.strategy = strategy;
    }

    public void checkout(double amount){
        if(amount <= 0)
        {
           throw new IllegalArgumentException("Amount is invalid");
        }
        strategy.pay(amount);
    }
}

public class Strategy {
    public static void main(String[] args) {

        // Payement System

        // UPI
        PaymentStrategy upi = new UpiPayment("Mukul@upi");
        PaymentStrategy creditCard = new CreditCardPayment("123456789012", "Mukul Rawat");
        PaymentStrategy wallet = new WalletPayment("123456789012", 10000);
        

        CheckoutService checkout = new CheckoutService(upi);
        checkout.checkout(100);

        checkout.setPaymentStrategy(creditCard);
        checkout.checkout(200);

        checkout.setPaymentStrategy(wallet);
        checkout.checkout(300);

        double amountToPay = 1e8;
        try
        {
            System.out.printf("Trying wallet paymen");
            checkout.checkout(amountToPay);
        }
        catch(Exception e){
            System.out.printf("Wallet Transaction failed \n Reason = %s %n Retrying with creditCard Option %n" , e.getMessage());
            try {
                checkout.setPaymentStrategy(creditCard);
                checkout.checkout(amountToPay);
            }
            catch(Exception ex){
                System.out.printf("Credit Card Transaction failed \n Reason = %s %n" , ex.getMessage());
            }
        }
   
}
}
