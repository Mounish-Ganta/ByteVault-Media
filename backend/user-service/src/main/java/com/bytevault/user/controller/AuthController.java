package com.bytevault.user.controller;

import com.bytevault.user.model.User;
import com.bytevault.user.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private static final Map<String, User> USERS = new HashMap<>();

    static {
        USERS.put("USR-8801", new User("USR-8801", "Alex Morgan", "alex.morgan@bytevault.io", "USR-8801", "CUSTOMER", List.of("DOWNLOAD", "ORDER", "VIEW")));
        USERS.put("USR-8802", new User("USR-8802", "Sarah Chen", "sarah.chen@bytevault.io", "USR-8802", "CREATOR", List.of("DOWNLOAD", "ORDER", "PUBLISH", "UPDATE", "DELETE")));
        USERS.put("USR-8803", new User("USR-8803", "Marcus Vance", "marcus.vance@bytevault.io", "USR-8803", "ADMIN", List.of("ALL")));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody(required = false) Map<String, String> credentials) {
        String userId = "USR-8801";
        if (credentials != null) {
            if (credentials.containsKey("userId")) {
                userId = credentials.get("userId");
            } else if (credentials.containsKey("email")) {
                String email = credentials.get("email");
                for (User u : USERS.values()) {
                    if (u.getEmail().equalsIgnoreCase(email)) {
                        userId = u.getId();
                        break;
                    }
                }
            }
        }

        User user = USERS.get(userId);
        if (user == null) {
            user = new User(userId, "User " + userId, "user@bytevault.io", userId, "CUSTOMER", List.of("DOWNLOAD", "ORDER"));
            USERS.put(userId, user);
        }

        String token = jwtTokenProvider.generateToken(user);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("type", "Bearer");
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "X-Auth-User-Id", defaultValue = "USR-8801") String userId) {
        User user = USERS.get(userId);
        return ResponseEntity.ok(user != null ? user : USERS.get("USR-8801"));
    }
}
