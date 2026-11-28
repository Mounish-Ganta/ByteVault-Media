package com.bytevault.order.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.UUID;

@Service
public class DeliveryTokenService {

    public String generateLicenseKey(String userId) {
        String randomSuffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String userSuffix = (userId != null && userId.length() >= 4) ? userId.substring(userId.length() - 4) : "8801";
        return "BV-" + randomSuffix + "-PROD-" + userSuffix;
    }

    public String generateSignedDownloadUrl(String orderId, String productId, long validityDurationMs) {
        long expiry = System.currentTimeMillis() + validityDurationMs;
        String rawToken = orderId + ":" + productId + ":" + expiry;
        String signature = sha256Hex(rawToken);
        return "https://delivery.bytevault.io/api/v1/assets/download?orderId=" + orderId +
                "&token=" + UUID.randomUUID().toString().substring(0, 12) +
                "&exp=" + expiry +
                "&signature=" + signature;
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
            return hexString.toString().substring(0, 32);
        } catch (Exception e) {
            return "sha256_mock_signature_hash";
        }
    }
}
