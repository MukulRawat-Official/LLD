import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Objects;

record RestockEvent(String productName,String productId,int stockCount){}

interface stockSubject
{
    public void subscribe(StockObserver stock);
    public void unsubscribe(StockObserver stock);
    public void notifyUsers();
}

class ProductStock implements stockSubject{
  private final String productId, productName;
  private int stockCount;
  private final Set<StockObserver> subscribers = new LinkedHashSet<StockObserver>();

  ProductStock(RestockEvent stock)
  {
    if(stock == null){
        throw new IllegalArgumentException("Stock cannot be null");
    }
    if(stock.productName() == null || stock.productName().isBlank())
    {
        throw new IllegalArgumentException("Product name cannot be empty");
    }
    if(stock.stockCount() < 0){
        throw new IllegalArgumentException("Stock cannot be less then zero");
    }
    if(stock.productId() == null || stock.productId().isBlank()){
        throw new IllegalArgumentException("product id cannot be empty");
    }   

    this.productId = stock.productId();
    this.productName = stock.productName();
    this.stockCount = stock.stockCount();
  }

  public void addStock(int value)
  {
    if(value < 1) { 
        throw new IllegalArgumentException("Value cannot be less than 1");
    }
    int prev = this.stockCount;
    this.stockCount = this.stockCount + value;
    if(prev == 0 && this.stockCount > 0){
        notifyUsers();
    }
  }

  public void reduceStock(int value){
    if(value < 1) { 
        throw new IllegalArgumentException("Value cannot be less than 1");
    }
    if(value > this.stockCount){
        throw new IllegalArgumentException("Not enough stocks");
    }
    this.stockCount = this.stockCount - value;
  }

  @Override
  public void subscribe(StockObserver observer){
    if(observer == null){
        throw new IllegalArgumentException("Object cannot be NULL");
    }
    if(!this.subscribers.contains(observer)){
        this.subscribers.add(observer);
    }
  }

  public void unsubscribe(StockObserver observer){
    if(observer == null){
        throw new IllegalArgumentException("Object cannot be NULL");
    }
    if(this.subscribers.contains(observer)){
        this.subscribers.remove(observer);
    }
  }

  @Override
  public void notifyUsers(){


    /**
     *  This method is not safe if somone unsubscribe at the time when 
     * you iterate
     *  
     * Iterator<StockObserver> user = this.Subscribers.iterator();
        while(user.hasNext()){
        RestockEvent event = new RestockEvent(this.productName , this.productId, this.stockCount);
        user.next().update(event);
        }
     */
    

    RestockEvent event = new RestockEvent(this.productName, this.productId, this.stockCount);
    for(StockObserver observer: new ArrayList<>(this.subscribers))
    {
        try 
        {
            observer.update(event);
        }
        catch(Exception e){
            String message = e.getMessage();
            System.out.println("Unknown Error : %s".formatted(message));
        }
    }
  }
    
}



interface StockObserver
{
    
    public void update(RestockEvent event);
    public String channelTag();

    default String giveMessage(RestockEvent event)
    {
        String text = channelTag();
        if(event.stockCount() > 0){
    
            text = text + " Product %s back in stock".formatted(event.productName());
        }
        else{
            text = text + " Product %s out of stock".formatted(event.productName());
        }
        return text;
    }
}


class EmailAlert implements StockObserver{
    private final String emailId;
    private final String channelTag;

    EmailAlert(String emailId){
        if(emailId == null || !emailId.contains("@") || emailId.isBlank()){
            throw new IllegalArgumentException("Invalid Email Id");
        }
        this.emailId = emailId;
        this.channelTag = "[EMAIL ALERT]";
    }

    @Override
    public void update(RestockEvent event){
        System.out.println(giveMessage(event));
    }


    @Override
    public String channelTag(){
        return this.channelTag;
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.emailId);
    }

    @Override 
    public boolean equals(Object o)
    {
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        return  Objects.equals(this.emailId , ((EmailAlert)o).emailId);
    }


}

class SmsAlert implements StockObserver{
    private final String phoneNumber;
    private final String channelTag;

    
    SmsAlert(String phoneNumber){
        if(phoneNumber == null ||  phoneNumber.isBlank()){
            throw new IllegalArgumentException("Invalid Phone Number");
        }
        this.phoneNumber = phoneNumber;
        this.channelTag = "[SMS ALERT]";
    }
    
    @Override
    public void update(RestockEvent event){
        System.out.println(giveMessage(event));
    }

    @Override
    public String channelTag(){
        return this.channelTag;
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.phoneNumber);
    }

    @Override 
    public boolean equals(Object o)
    {
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        return  Objects.equals(this.phoneNumber , ((SmsAlert)o).phoneNumber);
    }

    
}

class PushAlert implements StockObserver{
    private final String deviceId;
    private final String channelTag;

    PushAlert(String deviceId){
        if(deviceId == null || deviceId.isBlank()){
            throw new IllegalArgumentException("Invalid Device ID");
        }
        this.deviceId = deviceId;
        this.channelTag = "[NOTIFICATION]";
    }

    @Override    
    public void update(RestockEvent event){
        System.out.println(giveMessage(event));
    }

    @Override
    public String channelTag(){
        return this.channelTag;
    }


    @Override
    public int hashCode(){
        return Objects.hash(this.deviceId);
    }

    @Override 
    public boolean equals(Object o)
    {
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        return  Objects.equals(this.deviceId , ((PushAlert)o).deviceId);
    }
}

public class ObserverDemo {
    public static void main(String[] args) {
        ProductStock iphone = new ProductStock(new RestockEvent("iPhone 16", "SKU-1", 0));
        ProductStock ps5    = new ProductStock(new RestockEvent("PS5 Pro", "SKU-2", 0));

        StockObserver aliceEmail = new EmailAlert("alice@mail.com");
        StockObserver alicePush  = new PushAlert("device-alice-01");
        StockObserver bobSms     = new SmsAlert("+91-9876543210");

        // 1. Subscribe + duplicate subscription check
        iphone.subscribe(aliceEmail);
        iphone.subscribe(alicePush);
        iphone.subscribe(new EmailAlert("alice@mail.com")); // should be ignored once equals/hashCode added
        ps5.subscribe(bobSms);

        System.out.println("=== Test 1: Restock PS5 (0 -> 5) — only Bob SMS ===");
        ps5.addStock(5);

        System.out.println("=== Test 2: Restock iPhone (0 -> 10) — Alice Email + Push (no duplicate) ===");
        iphone.addStock(10);

        System.out.println("=== Test 3: Add more iPhone stock (10 -> 20) — expect NO alerts ===");
        iphone.addStock(10);

        System.out.println("=== Test 4: Sell out iPhone (20 -> 0), unsubscribe Email by value, restock (0 -> 3) ===");
        iphone.reduceStock(20);
        iphone.unsubscribe(new EmailAlert("alice@mail.com"));
        iphone.addStock(3);

        System.out.println("=== Test 5: Fault isolation + self-unsubscribe during notify ===");
        ProductStock watch = new ProductStock(new RestockEvent("Watch Ultra", "SKU-3", 0));
        watch.subscribe(new StockObserver() {
            @Override public void update(RestockEvent e) { throw new RuntimeException("SMTP down!"); }
            @Override public String channelTag() { return "[BROKEN]"; }
        });
        watch.subscribe(new StockObserver() {
            @Override public void update(RestockEvent e) {
                System.out.println("[ONE-TIME] " + e.productName() + " restocked -> auto-unsubscribing");
                watch.unsubscribe(this);
            }
            @Override public String channelTag() { return "[ONE-TIME]"; }
        });
        watch.subscribe(bobSms);
        watch.addStock(2);

        System.out.println("=== Test 6: Invalid inputs ===");
        try { iphone.subscribe(null); } catch (IllegalArgumentException e) { System.out.println("Caught: " + e.getMessage()); }
        try { iphone.addStock(0); } catch (IllegalArgumentException e) { System.out.println("Caught: " + e.getMessage()); }
        try { iphone.reduceStock(999); } catch (IllegalArgumentException e) { System.out.println("Caught: " + e.getMessage()); }
    }
}
