package com.securefiles.controllers;

import com.securefiles.models.AuditLog;
import com.securefiles.models.Session;
import com.securefiles.models.AccessControl;
import com.securefiles.repositories.AuditLogRepository;
import com.securefiles.repositories.SessionRepository;
import com.securefiles.repositories.AccessControlRepository;
import com.securefiles.repositories.UserRepository;
import com.securefiles.services.FileManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/system")
@SuppressWarnings("unused")
public class SystemController {

    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private SessionRepository sessionRepository;
    @Autowired private AccessControlRepository accessControlRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private FileManager fileManager;

    @GetMapping("/sessions")
    public ResponseEntity<?> getSessionLogs() {
        List<Session> sessions = sessionRepository.findAll();
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/logs")
    public ResponseEntity<?> getLogs() {
        List<AuditLog> logs = auditLogRepository.findAll();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getSystemStatus() {
        long used  = fileManager.getAllFiles().stream()
                .mapToLong(f -> f.getFileContent() != null ? f.getFileContent().length() : 0).sum();
        long count = fileManager.getAllFiles().size();
        long maxStorageLimit = 10485760L;

        return ResponseEntity.ok(Map.of(
            "activeFilesCount",    count,
            "maxStorageLimit",     maxStorageLimit,
            "usedStorage",         used,
            "availableStorage",    maxStorageLimit - used,
            "storageUsagePercent", (maxStorageLimit > 0 ? used * 100 / maxStorageLimit : 0),
            "operationMode",       "Spring Boot Web DB Mode"
        ));
    }

    @GetMapping("/encryption-profile")
    public ResponseEntity<?> getEncryptionProfile() {
        return ResponseEntity.ok(Map.ofEntries(
            Map.entry("profileId",          "EP-001"),
            Map.entry("encryptionName",     "AES-256-GCM"),
            Map.entry("encryptionStrength", "Military Grade Strong"),
            Map.entry("algorithm",          "AES/GCM/NoPadding"),
            Map.entry("keyDerivation",      "PBKDF2WithHmacSHA256"),
            Map.entry("keyLength",          256),
            Map.entry("iterations",         65536),
            Map.entry("saltLength",         "16 bytes (128 bits)"),
            Map.entry("ivLength",           "12 bytes (96 bits)"),
            Map.entry("tagLength",          "128 bits"),
            Map.entry("blockMode",          "GCM - Galois/Counter Mode (Authenticated)"),
            Map.entry("encryptionStatus",   "Active and Operational"),
            Map.entry("createdBy",          "System Administrator"),
            Map.entry("createdDate",        "2025-01-01"),
            Map.entry("complianceLevel",    "High Security - NIST Approved"),
            Map.entry("remarks",            "Password-based authenticated encryption with integrity verification")
        ));
    }

    @GetMapping("/key-manager")
    public ResponseEntity<?> getKeyManager() {
        return ResponseEntity.ok(Map.ofEntries(
            Map.entry("keyId",             "KM-001"),
            Map.entry("keyName",           "MasterKey"),
            Map.entry("keyOwner",          "ADMIN"),
            Map.entry("keyAlgorithm",      "PBKDF2WithHmacSHA256 → AES-256"),
            Map.entry("keyCreationDate",   "2025-01-01"),
            Map.entry("keyExpiryDate",     "2026-01-01"),
            Map.entry("keyStatus",         "Active and Valid"),
            Map.entry("keyRotationPolicy", "Per-file Unique Keys"),
            Map.entry("keyAccessLevel",    "High Security Level"),
            Map.entry("keyBackupStatus",   "Salt stored per file in DB"),
            Map.entry("keyStorageLocation","Database (per-file salt + PBKDF2)"),
            Map.entry("keyLength",         256),
            Map.entry("remarks",           "Each file uses a unique derived key via PBKDF2 + random salt")
        ));
    }

    @GetMapping("/file-manager")
    public ResponseEntity<?> getFileManagerStatus() {
        List<com.securefiles.models.FileEntity> all = fileManager.getAllFiles();
        long encrypted = all.stream().filter(com.securefiles.models.FileEntity::getIsEncrypted).count();
        long total     = all.size();
        return ResponseEntity.ok(Map.ofEntries(
            Map.entry("managerId",        "FM-001"),
            Map.entry("managerName",      "SecureBox File Manager"),
            Map.entry("totalFiles",       total),
            Map.entry("encryptedFiles",   encrypted),
            Map.entry("unencryptedFiles", total - encrypted),
            Map.entry("storageBackend",   "SQLite Database"),
            Map.entry("concurrencyModel", "Spring Data JPA Transactions"),
            Map.entry("status",           "Active"),
            Map.entry("version",          "2.0.0 Spring Boot Edition"),
            Map.entry("remarks",          "All file I/O is persisted via Spring Data JPA / Hibernate")
        ));
    }

    @GetMapping("/access-controls")
    public ResponseEntity<?> getAccessControls(@RequestHeader("UserId") String userId) {
        // Admin sees all, regular users see only their own
        List<AccessControl> controls = accessControlRepository.findAll().stream()
                .filter(ac -> ac.getUserId().equals(userId))
                .collect(Collectors.toList());
        return ResponseEntity.ok(controls);
    }

    @GetMapping("/access-controls/all")
    public ResponseEntity<?> getAllAccessControls() {
        return ResponseEntity.ok(accessControlRepository.findAll());
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(@RequestHeader("UserId") String userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok((Object) Map.ofEntries(
                    Map.entry("userId",         user.getUserId()),
                    Map.entry("username",       user.getUsername()),
                    Map.entry("role",           user.getRole()),
                    Map.entry("email",          user.getEmail()),
                    Map.entry("accountStatus",  user.getAccountStatus()),
                    Map.entry("lastLoginTime",  user.getLastLoginTime()),
                    Map.entry("lastLogoutTime", user.getLastLogoutTime()),
                    Map.entry("phoneNumber",    user.getPhoneNumber()),
                    Map.entry("createdDate",    user.getCreatedDate()),
                    Map.entry("isLocked",       user.isLocked()),
                    Map.entry("failedAttempts", user.getFailedLoginAttempts())
                )))
                .orElse(ResponseEntity.status(404).body((Object) Map.of("error", "User not found")));
    }
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader("UserId") String userId) {
        // Only return users if the requesting user is an Admin
        return userRepository.findById(userId)
            .filter(u -> "Admin".equals(u.getRole()))
            .map(admin -> {
                List<Map<String, Object>> users = userRepository.findAll().stream()
                    .map(u -> Map.<String, Object>of(
                        "userId", u.getUserId(),
                        "username", u.getUsername(),
                        "fullName", u.getName() != null ? u.getName() : u.getUsername(),
                        "role", u.getRole(),
                        "email", u.getEmail() != null ? u.getEmail() : "",
                        "accountStatus", u.getAccountStatus(),
                        "createdDate", u.getCreatedDate(),
                        "isLocked", u.isLocked(),
                        "failedAttempts", u.getFailedLoginAttempts()
                    ))
                    .collect(Collectors.toList());
                return ResponseEntity.ok((Object) users);
            })
            .orElse(ResponseEntity.status(403).body((Object) Map.of("error", "Access denied: Admins only")));
    }
}
