package com.bytevault.gateway.filter;

import com.bytevault.gateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Custom Spring Cloud Gateway Filter for JWT Bearer Verification & Real RBAC Enforcement.
 * Validates HMAC-SHA256 signature, expiration, and role permissions (CUSTOMER vs CREATOR vs ADMIN).
 * Enriches downstream requests with X-Auth-User-Id, X-Auth-User-Role, and X-Auth-User-Roles.
 */
@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public JwtAuthenticationFilter() {
        super(Config.class);
    }

    public static class Config {
        // Configuration properties
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            HttpMethod method = request.getMethod();

            // 1. Always pass preflight CORS OPTIONS requests
            if (HttpMethod.OPTIONS.equals(method)) {
                return chain.filter(exchange);
            }

            // 2. Public endpoints (e.g., login or public catalog browsing)
            boolean isLogin = path.startsWith("/api/v1/auth/login");
            boolean isPublicCatalogGet = path.startsWith("/api/v1/products") && HttpMethod.GET.equals(method);

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            // If public endpoint and no token provided, allow through without downstream identity
            if ((isLogin || isPublicCatalogGet) && (authHeader == null || !authHeader.startsWith("Bearer "))) {
                return chain.filter(exchange);
            }

            // 3. For secured endpoints, check Authorization header presence
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Missing or invalid Authorization header. Bearer token required.", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            // 4. Validate JWT signature and expiration
            if (!jwtUtil.validateToken(token)) {
                return onError(exchange, "JWT token is invalid, expired, or cryptographically tampered.", HttpStatus.UNAUTHORIZED);
            }

            Claims claims;
            try {
                claims = jwtUtil.getAllClaimsFromToken(token);
            } catch (Exception e) {
                return onError(exchange, "Failed to parse JWT claims: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
            }

            String role = String.valueOf(claims.getOrDefault("role", "CUSTOMER"));
            String userId = claims.getSubject();

            // 5. Strict RBAC Enforcement for Catalog CRUD Mutations (POST, PUT, PATCH, DELETE)
            if (path.startsWith("/api/v1/products") && (
                    HttpMethod.POST.equals(method) ||
                    HttpMethod.PUT.equals(method) ||
                    HttpMethod.PATCH.equals(method) ||
                    HttpMethod.DELETE.equals(method))) {

                if (!"CREATOR".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
                    return onError(exchange,
                            "Access Denied: Role '" + role + "' has insufficient privileges. Catalog mutations (CREATE/UPDATE/DELETE) require CREATOR or ADMIN role.",
                            HttpStatus.FORBIDDEN);
                }
            }

            // 6. Header mutation - enrich request for downstream microservices
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-Auth-User-Id", userId)
                    .header("X-Auth-User-Role", role)
                    .header("X-Auth-User-Roles", role)
                    .header("X-Auth-User-Org", String.valueOf(claims.getOrDefault("organization", "ByteVault Cloud Systems")))
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
        response.getHeaders().add("Access-Control-Allow-Origin", "*");
        response.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        response.getHeaders().add("Access-Control-Allow-Headers", "*");
        
        String jsonBody = String.format("{\"error\": \"%s\", \"status\": %d, \"timestamp\": %d}",
                err.replace("\"", "\\\""), httpStatus.value(), System.currentTimeMillis());
        byte[] bytes = jsonBody.getBytes();
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }
}
