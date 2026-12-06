// 5. Generics (<T>), Custom Exceptions, Optional<T> & Lambdas
// Compile: javac -d out 01-java-for-lld/5-generics-exceptions-lambdas/GenericsExceptionsLambdas.java
// Run:     java -cp out GenericsExceptionsLambdas

import java.util.*;

// Custom unchecked exception (clean fail-fast domain errors without `throws` clutter)
class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

// Generic Repository (reusable for Cache<K,V>, UserRepo, BookingRepo)
class InMemoryRepo<ID, T> {
    private final Map<ID, T> store = new HashMap<>();

    public void save(ID id, T entity) { store.put(id, entity); }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    public T getOrThrow(ID id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Missing ID: " + id));
    }
}

public class GenericsExceptionsLambdas {
    record User(String id, String name, int score) {}

    public static void main(String[] args) {
        InMemoryRepo<String, User> repo = new InMemoryRepo<>();
        repo.save("u1", new User("u1", "Mukul", 95));

        System.out.println("Found: " + repo.getOrThrow("u1"));

        // Lambda filter + sort on a List
        List<User> users = new ArrayList<>(List.of(
                new User("u1", "Mukul", 95),
                new User("u2", "Asha", 80),
                new User("u3", "Dev", 99)
        ));
        users.removeIf(u -> u.score() < 90);
        users.sort(Comparator.comparingInt(User::score).reversed());
        users.forEach(u -> System.out.println("Top user: " + u.name()));

        try {
            repo.getOrThrow("u99");
        } catch (ResourceNotFoundException ex) {
            System.out.println("Handled domain error: " + ex.getMessage());
        }
    }
}
