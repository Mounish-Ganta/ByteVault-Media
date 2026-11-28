package com.bytevault.product.controller;

import com.bytevault.product.model.DigitalProduct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Product Catalog Microservice Controller
 * Implements 100% REAL CRUD Operations with Spring Cloud Load Balancing support.
 * Tags all responses with instance metadata (port, instanceId) for client-side load balancer verification.
 */
@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(origins = "*", exposedHeaders = {"X-Served-By-Port", "X-Instance-Id", "X-Service-Name", "X-Load-Balancer-Strategy"})
public class ProductController {

    @Value("${server.port:8081}")
    private int serverPort;

    @Value("${spring.application.instance-id:product-service-node1}")
    private String instanceId;

    private static final Map<String, DigitalProduct> CATALOG = new ConcurrentHashMap<>();

    static {
        CATALOG.put("prod-101", new DigitalProduct("prod-101", "DevPulse Microservices Observability Suite", "software", 49.99, "142 MB", "ZIP", "v3.2.0", "sha256:7f83b1657ff1fc53b92dc18148a1d65dfc2d4b1fa3d677284addd200126d9069", "Commercial Dev", "ByteVault Labs"));
        CATALOG.put("prod-102", new DigitalProduct("prod-102", "Architecting Enterprise SOA & Microservices", "ebooks", 29.50, "22 MB", "PDF/EPUB", "2026 Edition", "sha256:1a8565a9da91b269b2d86f7b1b3699742637207c4b05a96ca7d2871221b6d135", "Single Reader DRM", "Dr. Jonathan Vance"));
        CATALOG.put("prod-103", new DigitalProduct("prod-103", "KubeShield Zero-Trust API Guard", "software", 89.00, "95 MB", "Tar.gz", "v2.8.4", "sha256:c28591ef52467d7162f27715f5c66b8801d0800b4662d515a81e9f1a0e7a5c88", "Enterprise Site", "Sentinel Cloud Systems"));
        CATALOG.put("prod-104", new DigitalProduct("prod-104", "Spring Boot 3.3 Microservices Production Kit", "devtools", 39.00, "36 MB", "Maven Zip", "v1.4.0", "sha256:d41d8cd98f00b204e9800998ecf8427e04576395b29b6e8f4955403e1e127394", "Royalty-Free", "ByteVault Cloud Engineering Team"));
        CATALOG.put("prod-105", new DigitalProduct("prod-105", "Mastering Eureka & Spring Cloud API Gateway", "ebooks", 24.99, "18 MB", "PDF", "v2.1", "sha256:5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8", "Single Reader DRM", "David Sterling"));
        CATALOG.put("prod-106", new DigitalProduct("prod-106", "CyberPulse Dark Theme UI & Icon Design System", "media", 34.00, "78 MB", "Figma / SVG", "v4.0", "sha256:4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a", "Perpetual License", "CyberPulse Design Studio"));
    }

    private HttpHeaders createLoadBalancerHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Served-By-Port", String.valueOf(serverPort));
        headers.add("X-Instance-Id", instanceId);
        headers.add("X-Service-Name", "PRODUCT-SERVICE");
        headers.add("X-Load-Balancer-Strategy", "Round-Robin");
        headers.add("Access-Control-Expose-Headers", "X-Served-By-Port, X-Instance-Id, X-Service-Name, X-Load-Balancer-Strategy");
        return headers;
    }

    // ================= 1. READ: GET ALL PRODUCTS =================
    @GetMapping
    public ResponseEntity<List<DigitalProduct>> getAllProducts() {
        return ResponseEntity.ok()
                .headers(createLoadBalancerHeaders())
                .body(new ArrayList<>(CATALOG.values()));
    }

    // ================= 2. READ: GET SINGLE PRODUCT BY ID =================
    @GetMapping("/{id}")
    public ResponseEntity<DigitalProduct> getProductById(@PathVariable String id) {
        DigitalProduct prod = CATALOG.get(id);
        if (prod == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(createLoadBalancerHeaders())
                    .build();
        }
        return ResponseEntity.ok()
                .headers(createLoadBalancerHeaders())
                .body(prod);
    }

    // ================= 3. CREATE: POST NEW PRODUCT =================
    @PostMapping
    public ResponseEntity<?> createProduct(
            @RequestHeader(value = "X-Auth-User-Roles", required = false) String userRoles,
            @RequestBody DigitalProduct product) {

        // RBAC check: only CREATOR or ADMIN can create catalog items
        if (userRoles != null && !userRoles.contains("CREATOR") && !userRoles.contains("ADMIN")) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Access Denied: Role '" + userRoles + "' cannot CREATE catalog items.");
            err.put("status", HttpStatus.FORBIDDEN.value());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(createLoadBalancerHeaders())
                    .body(err);
        }

        String id = (product.getId() != null && !product.getId().isEmpty()) 
                ? product.getId() 
                : "prod-" + UUID.randomUUID().toString().substring(0, 8);
        product.setId(id);
        
        if (product.getChecksum() == null || product.getChecksum().isEmpty()) {
            product.setChecksum("sha256:" + Integer.toHexString(Objects.hash(product.getTitle(), System.currentTimeMillis())));
        }

        CATALOG.put(id, product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .headers(createLoadBalancerHeaders())
                .body(product);
    }

    // ================= 4. UPDATE: PUT FULL UPDATE =================
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable String id,
            @RequestHeader(value = "X-Auth-User-Roles", required = false) String userRoles,
            @RequestBody DigitalProduct updatedProduct) {

        // RBAC check
        if (userRoles != null && !userRoles.contains("CREATOR") && !userRoles.contains("ADMIN")) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Access Denied: Role '" + userRoles + "' cannot UPDATE catalog items.");
            err.put("status", HttpStatus.FORBIDDEN.value());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(createLoadBalancerHeaders())
                    .body(err);
        }

        DigitalProduct existing = CATALOG.get(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(createLoadBalancerHeaders())
                    .build();
        }

        updatedProduct.setId(id);
        if (updatedProduct.getChecksum() == null || updatedProduct.getChecksum().isEmpty()) {
            updatedProduct.setChecksum(existing.getChecksum());
        }
        CATALOG.put(id, updatedProduct);

        return ResponseEntity.ok()
                .headers(createLoadBalancerHeaders())
                .body(updatedProduct);
    }

    // ================= 5. UPDATE: PATCH PARTIAL UPDATE =================
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchProduct(
            @PathVariable String id,
            @RequestHeader(value = "X-Auth-User-Roles", required = false) String userRoles,
            @RequestBody Map<String, Object> updates) {

        if (userRoles != null && !userRoles.contains("CREATOR") && !userRoles.contains("ADMIN")) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Access Denied: Role '" + userRoles + "' cannot PATCH catalog items.");
            err.put("status", HttpStatus.FORBIDDEN.value());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(createLoadBalancerHeaders())
                    .body(err);
        }

        DigitalProduct existing = CATALOG.get(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(createLoadBalancerHeaders())
                    .build();
        }

        if (updates.containsKey("price")) {
            existing.setPrice(Double.parseDouble(updates.get("price").toString()));
        }
        if (updates.containsKey("title")) {
            existing.setTitle(updates.get("title").toString());
        }
        if (updates.containsKey("version")) {
            existing.setVersion(updates.get("version").toString());
        }
        if (updates.containsKey("category")) {
            existing.setCategory(updates.get("category").toString());
        }

        CATALOG.put(id, existing);

        return ResponseEntity.ok()
                .headers(createLoadBalancerHeaders())
                .body(existing);
    }

    // ================= 6. DELETE: REMOVE PRODUCT =================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable String id,
            @RequestHeader(value = "X-Auth-User-Roles", required = false) String userRoles) {

        // RBAC check: ADMIN or CREATOR required for deletion
        if (userRoles != null && !userRoles.contains("ADMIN") && !userRoles.contains("CREATOR")) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Access Denied: Role '" + userRoles + "' cannot DELETE catalog items.");
            err.put("status", HttpStatus.FORBIDDEN.value());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(createLoadBalancerHeaders())
                    .body(err);
        }

        DigitalProduct removed = CATALOG.remove(id);
        if (removed == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(createLoadBalancerHeaders())
                    .build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("deleted", true);
        response.put("id", id);
        response.put("message", "Product successfully removed from catalog");
        response.put("servedByInstance", instanceId);
        response.put("port", serverPort);

        return ResponseEntity.ok()
                .headers(createLoadBalancerHeaders())
                .body(response);
    }

    // ================= 7. LOAD BALANCING HEALTH & INSTANCE METADATA =================
    @GetMapping("/health/instance-info")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "PRODUCT-SERVICE");
        info.put("instanceId", instanceId);
        info.put("port", serverPort);
        info.put("status", "UP");
        info.put("catalogItemCount", CATALOG.size());
        info.put("loadBalancerStrategy", "Spring Cloud LoadBalancer Round-Robin");
        info.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok()
                .headers(createLoadBalancerHeaders())
                .body(info);
    }
}
