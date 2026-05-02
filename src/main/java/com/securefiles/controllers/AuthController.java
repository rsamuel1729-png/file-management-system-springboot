package com.securefiles.controllers;

import com.securefiles.models.Session;
import com.securefiles.models.User;
import com.securefiles.models.AuditLog;
import com.securefiles.repositories.SessionRepository;
import com.securefiles.repositories.UserRepository;
import com.securefiles.repositories.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@SuppressWarnings("unused")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String email = payload.get("email");
        String fullName = payload.get("fullName");
        String phone = payload.get("phone");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required"));
        }

        boolean exists = userRepository.findAll().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username));

        if (exists) {
            return ResponseEntity.status(409).body(Map.of("error", "Username already exists"));
        }

        String userId = "U-" + UUID.randomUUID().toString().substring(0, 8);
        User newUser = new User(userId, username, password, "User", email != null ? email : "user@example.com", fullName, phone);
        userRepository.save(newUser);

        logAuditEvent(userId, "REGISTER", "New user registered: " + username);

        return ResponseEntity.ok(Map.of("message", "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        User foundUser = userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (foundUser == null || foundUser.isLocked()) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid or locked account"));
        }

        if (foundUser.authenticate(username, password)) {
            userRepository.save(foundUser);

            Session session = new Session("S-" + UUID.randomUUID(), foundUser.getUserId());
            sessionRepository.save(session);

            logAuditEvent(foundUser.getUserId(), "LOGIN", "User logged in successfully");

            return ResponseEntity.ok(Map.of(
                "sessionId", session.getSessionId(),
                "user", Map.of(
                    "userId", foundUser.getUserId(),
                    "username", foundUser.getUsername(),
                    "role", foundUser.getRole()
                )
            ));
        } else {
            userRepository.save(foundUser);
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session != null && session.isSessionActive()) {
            session.endSession();
            sessionRepository.save(session);

            User user = userRepository.findById(session.getUserId()).orElse(null);
            if (user != null) {
                user.logout();
                userRepository.save(user);
                logAuditEvent(user.getUserId(), "LOGOUT", "User logged out successfully");
            }
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    private void logAuditEvent(String userId, String action, String description) {
        AuditLog auditLog = new AuditLog("AL-" + UUID.randomUUID(), userId);
        auditLog.logAction(action, description);
        auditLogRepository.save(auditLog);
    }
}
