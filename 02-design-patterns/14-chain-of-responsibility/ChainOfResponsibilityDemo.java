import java.util.HashMap;
import java.util.Map;

enum UserRole {
    USER,
    ADMIN
}

final class ApiRequest {
    private final String clientId;
    private final String path;
    private final String tokenId;
    private final UserRole role;

    ApiRequest(String clientId, String path, String tokenId, UserRole role) {
        this.clientId = clientId;
        this.path = path;
        this.tokenId = tokenId;
        this.role = role;
    }

    String getClientId() {
        return clientId;
    }

    String getPath() {
        return path;
    }

    String getTokenId() {
        return tokenId;
    }

    UserRole getRole() {
        return role;
    }
}

interface RequestHandler {
    RequestHandler setNext(RequestHandler handler);
    void resolveRequest(ApiRequest request);
}

abstract class BaseRequestHandler implements RequestHandler {
    private RequestHandler nextHandler;

    @Override
    public RequestHandler setNext(RequestHandler handler) {
        this.nextHandler = handler;
        return handler;
    }

    protected void moveToNextHandler(ApiRequest request) {
        if (this.nextHandler != null) {
            this.nextHandler.resolveRequest(request);
        }
    }
}

class AuthHandler extends BaseRequestHandler {
    @Override
    public void resolveRequest(ApiRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        String token = request.getTokenId();
        if (token == null || token.isBlank() || !token.startsWith("Bearer ")) {
            throw new SecurityException("Invalid or missing auth token");
        }
        moveToNextHandler(request);
    }
}

class RateLimitHandler extends BaseRequestHandler {
    private final Map<String, Integer> userCount = new HashMap<>();
    private final int maxRequests;

    RateLimitHandler(int maxRequests) {
        if (maxRequests <= 0) {
            throw new IllegalArgumentException("maxRequests must be positive");
        }
        this.maxRequests = maxRequests;
    }

    @Override
    public void resolveRequest(ApiRequest request) {
        String client = request.getClientId();
        if (client == null || client.isBlank()) {
            throw new IllegalArgumentException("Client cannot be null or blank");
        }

        int count = userCount.getOrDefault(client, 0);
        if (count >= maxRequests) {
            throw new IllegalStateException("Rate limit exceeded for client: " + client);
        }

        userCount.put(client, count + 1);
        moveToNextHandler(request);
    }
}

class RoleAuthHandler extends BaseRequestHandler {
    @Override
    public void resolveRequest(ApiRequest request) {
        String path = request.getPath();
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or blank");
        }
        if (path.startsWith("/admin") && request.getRole() != UserRole.ADMIN) {
            throw new SecurityException("Admin role required for path: " + path);
        }
        moveToNextHandler(request);
    }
}

public class ChainOfResponsibilityDemo {
    public static void main(String[] args) {
        RequestHandler pipeline = new AuthHandler();
        pipeline.setNext(new RateLimitHandler(2))
                .setNext(new RoleAuthHandler());

        // 1. Valid regular user request (client-1 count = 1)
        try {
            pipeline.resolveRequest(new ApiRequest("client-1", "/orders", "Bearer tok-1", UserRole.USER));
            System.out.println("Case 1 PASS [Auth -> RateLimit -> RoleAuth]: Regular user accessed /orders");
        } catch (RuntimeException e) {
            throw new AssertionError("Case 1 should have passed: " + e.getMessage());
        }

        // 2. Valid admin request
        try {
            pipeline.resolveRequest(new ApiRequest("admin-1", "/admin/metrics", "Bearer adm-1", UserRole.ADMIN));
            System.out.println("Case 2 PASS [Auth -> RateLimit -> RoleAuth]: Admin accessed /admin/metrics");
        } catch (RuntimeException e) {
            throw new AssertionError("Case 2 should have passed: " + e.getMessage());
        }

        // 3. Unauthenticated rejection (must short-circuit before RateLimitHandler, so client-1 stays at 1)
        try {
            pipeline.resolveRequest(new ApiRequest("client-1", "/orders", "bad-token", UserRole.USER));
            throw new AssertionError("Case 3 should have failed at AuthHandler");
        } catch (SecurityException e) {
            System.out.println("Case 3 REJECTED at AuthHandler [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
        }

        // 4a. Second valid request for client-1 (proves Case 3 did not increment count; count = 2)
        try {
            pipeline.resolveRequest(new ApiRequest("client-1", "/orders", "Bearer tok-1", UserRole.USER));
            System.out.println("Case 4a PASS [Auth -> RateLimit -> RoleAuth]: client-1 2nd valid request allowed");
        } catch (RuntimeException e) {
            throw new AssertionError("Case 4a should have passed: " + e.getMessage());
        }

        // 4b. Third request for client-1 exceeds maxRequests=2
        try {
            pipeline.resolveRequest(new ApiRequest("client-1", "/orders", "Bearer tok-1", UserRole.USER));
            throw new AssertionError("Case 4b should have failed at RateLimitHandler");
        } catch (IllegalStateException e) {
            System.out.println("Case 4b REJECTED at RateLimitHandler [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
        }

        // 5. Unauthorized /admin access by regular USER
        try {
            pipeline.resolveRequest(new ApiRequest("client-2", "/admin/metrics", "Bearer tok-2", UserRole.USER));
            throw new AssertionError("Case 5 should have failed at RoleAuthHandler");
        } catch (SecurityException e) {
            System.out.println("Case 5 REJECTED at RoleAuthHandler [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
        }
    }
}
