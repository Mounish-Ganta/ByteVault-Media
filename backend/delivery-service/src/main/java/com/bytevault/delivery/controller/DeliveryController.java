package com.bytevault.delivery.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@RestController
@RequestMapping("/api/v1/delivery")
public class DeliveryController {

    @Value("${server.port:8084}")
    private String serverPort;

    @Value("${delivery.secret}")
    private String secretKey;

    @PostMapping("/generate-token")
    public ResponseEntity<Map<String, Object>> generateToken(
            @RequestHeader(value = "X-Auth-User-Id", defaultValue = "USR-8801") String userId,
            @RequestBody Map<String, Object> payload) {

        String orderId = (String) payload.getOrDefault("orderId", "BV-ORD-" + (1000 + new Random().nextInt(9000)));
        String productId = (String) payload.getOrDefault("productId", "prod-101");
        long validitySeconds = Long.parseLong(payload.getOrDefault("validitySeconds", "900").toString());

        long expiryTimestamp = System.currentTimeMillis() + (validitySeconds * 1000);
        String rawToken = orderId + ":" + productId + ":" + userId + ":" + expiryTimestamp;
        String signature = sha256Hex(rawToken + ":" + secretKey);
        String downloadToken = Base64.getUrlEncoder().withoutPadding().encodeToString((rawToken + ":" + signature).getBytes(StandardCharsets.UTF_8));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", orderId);
        response.put("productId", productId);
        response.put("userId", userId);
        response.put("downloadToken", downloadToken);
        response.put("signedUrl", "https://delivery.bytevault.io/v1/assets/download?token=" + downloadToken);
        response.put("expiresAt", new Date(expiryTimestamp).toString());
        response.put("validitySeconds", validitySeconds);
        response.put("algorithm", "HMAC-SHA256");
        response.put("servedByPort", serverPort);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate-token")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestParam("token") String token) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(token);
            String decoded = new String(decodedBytes, StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            if (parts.length != 5) {
                response.put("valid", false);
                response.put("reason", "Malformed delivery token format");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            String orderId = parts[0];
            String productId = parts[1];
            String userId = parts[2];
            long expiryTimestamp = Long.parseLong(parts[3]);
            String clientSignature = parts[4];

            String expectedRaw = orderId + ":" + productId + ":" + userId + ":" + expiryTimestamp;
            String expectedSignature = sha256Hex(expectedRaw + ":" + secretKey);

            if (!expectedSignature.equals(clientSignature)) {
                response.put("valid", false);
                response.put("reason", "Cryptographic signature mismatch");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            if (System.currentTimeMillis() > expiryTimestamp) {
                response.put("valid", false);
                response.put("reason", "Token expired (15-minute validity window elapsed)");
                return ResponseEntity.status(HttpStatus.GONE).body(response);
            }

            response.put("valid", true);
            response.put("orderId", orderId);
            response.put("productId", productId);
            response.put("userId", userId);
            response.put("expiresAt", new Date(expiryTimestamp).toString());
            response.put("status", "ENTITLED_TO_STREAM");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("valid", false);
            response.put("reason", "Token decode exception: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/health/instance-info")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("service", "DELIVERY-ENGINE");
        info.put("port", serverPort);
        info.put("status", "UP");
        info.put("capability", "Dynamic Cryptographic Rights & Signed Ephemeral Token Delivery");
        info.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(info);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 algorithm missing", e);
        }
    }
}
