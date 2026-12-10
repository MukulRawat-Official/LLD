// P03 Singleton: Implement Part A (Configurator - DCL + volatile) and Part B (EnumConfigurator)
// Run with: javac -d runs SingletonDemo.java && java -ea -cp runs SingletonDemo

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class Configurator{
    private static volatile Configurator config;
    private final Map<String,String> keys;

    private Configurator(){
        this.keys = new ConcurrentHashMap<>();
    }

    public static Configurator getInstance(){
        if(config == null){
            synchronized(Configurator.class){
                if(config == null){
                    config = new Configurator();
                }
            }
        }
        return config;
    }

    Map<String,String> getAll(){
        return Map.copyOf(keys);
    } 

    String get(String key){
        if(key == null || key.isBlank()){
            throw new IllegalArgumentException("key is invalid");
        }
        String val = keys.get(key);
        if(val == null){
            throw new IllegalArgumentException("Key don't exist");
        }
        return val;
    }

    void put(String key, String val){
        if(key == null || key.isBlank()){
            throw new IllegalArgumentException("key is invalid");
        }
        keys.put(key, val);
    }
}

enum EnumConfigurator{
    INSTANCE; // enum field
    private final Map<String, String> keys = new ConcurrentHashMap<>();

    public void set(String key, String val) {
        if (key == null || key.isBlank() || val == null) {
            throw new IllegalArgumentException("Key/value cannot be null or blank");
        }
        keys.put(key, val);
    }

    public String get(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key is invalid");
        }
        String val = keys.get(key);
        if (val == null) {
            throw new IllegalArgumentException("Key does not exist: " + key);
        }
        return val;
    }

    public Map<String, String> getAll() {
        return Map.copyOf(keys);
    }
}

public class SingletonDemo {
    public static void main(String[] args) throws InterruptedException {
        // --- Part A: 10 Concurrent Threads calling Configurator.getInstance() ---
        int threadCount = 10;
        Configurator[] results = new Configurator[threadCount];
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                results[idx] = Configurator.getInstance();
                results[idx].put("worker-" + idx, "ready");
            });
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join(); // wait for all 10 threads to finish
        }

        // Verify every thread got the exact same reference (==)
        Configurator first = results[0];
        for (int i = 1; i < threadCount; i++) {
            assert results[i] == first : "Expected same Configurator instance!";
        }
        first.put("env", "prod");
        assert results[9].get("env").equals("prod") : "Shared state mismatch!";
        System.out.println("Part A (DCL): All 10 threads share 1 instance -> " + (results[0] == results[9]));
        System.out.println("Part A getAll() size: " + first.getAll().size());

        // Verify getAll() returns an unmodifiable snapshot
        try {
            first.getAll().put("hack", "fail");
            assert false : "getAll() should be unmodifiable!";
        } catch (UnsupportedOperationException expected) {
            System.out.println("Part A getAll() immutability check: PASSED");
        }

        // --- Part B: EnumConfigurator Singleton ---
        EnumConfigurator[] enumResults = new EnumConfigurator[threadCount];
        Thread[] enumThreads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            enumThreads[i] = new Thread(() -> enumResults[idx] = EnumConfigurator.INSTANCE);
            enumThreads[i].start();
        }
        for (Thread t : enumThreads) {
            t.join();
        }
        for (int i = 1; i < threadCount; i++) {
            assert enumResults[i] == enumResults[0] : "Expected same EnumConfigurator instance!";
        }
        EnumConfigurator.INSTANCE.set("db.url", "jdbc:postgres://prod");
        assert enumResults[9].get("db.url").equals("jdbc:postgres://prod");
        System.out.println("Part B (Enum): All 10 threads share 1 instance -> " + (enumResults[0] == enumResults[9]));
        System.out.println("Part B getAll(): " + EnumConfigurator.INSTANCE.getAll());
    }
}
