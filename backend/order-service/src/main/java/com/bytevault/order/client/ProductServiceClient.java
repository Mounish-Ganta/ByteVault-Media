package com.bytevault.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Spring Cloud OpenFeign Declarative REST Client
 * Inter-service communication between Order Service and Product Service.
 * Leverages Spring Cloud LoadBalancer to distribute requests across registered PRODUCT-SERVICE instances.
 */
@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductServiceClient {

    // READ: Get all products (Load Balanced across product service instances)
    @GetMapping("/api/v1/products")
    List<Map<String, Object>> getAllProducts();

    // READ: Get product by ID (Load Balanced)
    @GetMapping("/api/v1/products/{id}")
    Map<String, Object> getProductById(@PathVariable("id") String id);

    // CREATE: Post new product through Feign Client
    @PostMapping("/api/v1/products")
    Map<String, Object> createProduct(
            @RequestHeader("X-Auth-User-Roles") String userRoles,
            @RequestBody Map<String, Object> product);

    // UPDATE: Put updated product
    @PutMapping("/api/v1/products/{id}")
    Map<String, Object> updateProduct(
            @PathVariable("id") String id,
            @RequestHeader("X-Auth-User-Roles") String userRoles,
            @RequestBody Map<String, Object> product);

    // DELETE: Delete product
    @DeleteMapping("/api/v1/products/{id}")
    Map<String, Object> deleteProduct(
            @PathVariable("id") String id,
            @RequestHeader("X-Auth-User-Roles") String userRoles);

    // LOAD BALANCER HEALTH CHECK
    @GetMapping("/api/v1/products/health/instance-info")
    Map<String, Object> getInstanceInfo();
}
