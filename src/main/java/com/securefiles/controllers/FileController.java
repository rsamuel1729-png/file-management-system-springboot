package com.securefiles.controllers;

import com.securefiles.models.FileEntity;
import com.securefiles.models.AuditLog;
import com.securefiles.models.AccessControl;
import com.securefiles.services.FileManager;
import com.securefiles.repositories.AuditLogRepository;
import com.securefiles.repositories.AccessControlRepository;
import com.securefiles.utils.CryptoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@SuppressWarnings("unused")
public class FileController {

    @Autowired private FileManager fileManager;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private AccessControlRepository accessControlRepository;

    @GetMapping
    public ResponseEntity<?> getFiles(@RequestHeader("UserId") String userId) {
        List<FileEntity> files = fileManager.getAllFiles().stream()
                .filter(f -> f.getOwnerId().equals(userId))
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(files);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestHeader("UserId") String userId,
                                        @RequestBody Map<String, String> payload) {
        try {
            String fileName = payload.get("fileName");
            String content  = payload.get("content");

            String fileId = "F00" + (fileManager.getAllFiles().size() + 1);
            FileEntity file = new FileEntity(fileId, fileName, userId, content);
            fileManager.uploadFile(file);

            AccessControl ac = new AccessControl("AC-" + fileId, userId, fileId);
            accessControlRepository.save(ac);

            logAuditEvent(userId, "UPLOAD", "File uploaded: " + fileName);
            return ResponseEntity.ok(Map.of("message", "File uploaded successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<?> deleteFile(@RequestHeader("UserId") String userId,
                                        @PathVariable String fileId) {
        try {
            FileEntity file = fileManager.getFile(fileId);
            if (file == null || !file.getOwnerId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied or file not found"));
            }
            fileManager.deleteFile(fileId);
            logAuditEvent(userId, "DELETE", "File deleted: " + file.getFileName());
            return ResponseEntity.ok(Map.of("message", "File deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{fileId}/encrypt")
    public ResponseEntity<?> encryptFile(@RequestHeader("UserId") String userId,
                                         @PathVariable String fileId,
                                         @RequestBody Map<String, String> body) {
        try {
            String password = body.get("password");
            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Encryption password is required"));
            }

            FileEntity file = fileManager.getFile(fileId);
            if (file == null || !file.getOwnerId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied or file not found"));
            }
            if (file.getIsEncrypted()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is already encrypted"));
            }

            // Generate a new salt, derive key, encrypt
            String salt      = CryptoUtil.generateSalt();
            String encrypted = CryptoUtil.encrypt(file.getFileContent(), password, salt);
            String pwdHash   = CryptoUtil.hashPassword(password);

            file.setFileContent(encrypted);
            file.setIsEncrypted(true);
            file.setEncryptionSalt(salt);
            file.setEncryptionPasswordHash(pwdHash);
            fileManager.uploadFile(file);

            logAuditEvent(userId, "ENCRYPT", "File encrypted with password: " + file.getFileName());
            return ResponseEntity.ok(Map.of("message", "File encrypted successfully with your password"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Encryption failed: " + e.getMessage()));
        }
    }

    @PostMapping("/{fileId}/decrypt")
    public ResponseEntity<?> decryptFile(@RequestHeader("UserId") String userId,
                                         @PathVariable String fileId,
                                         @RequestBody Map<String, String> body) {
        try {
            String password = body.get("password");
            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Decryption password is required"));
            }

            FileEntity file = fileManager.getFile(fileId);
            if (file == null || !file.getOwnerId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied or file not found"));
            }
            if (!file.getIsEncrypted()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is not encrypted"));
            }

            // Verify password before attempting decryption
            if (file.getEncryptionPasswordHash() == null ||
                    !CryptoUtil.verifyPassword(password, file.getEncryptionPasswordHash())) {
                return ResponseEntity.status(401).body(Map.of("error", "Incorrect encryption password"));
            }

            String decrypted = CryptoUtil.decrypt(file.getFileContent(), password, file.getEncryptionSalt());
            file.setFileContent(decrypted);
            file.setIsEncrypted(false);
            file.setEncryptionSalt(null);
            file.setEncryptionPasswordHash(null);
            fileManager.uploadFile(file);

            logAuditEvent(userId, "DECRYPT", "File decrypted: " + file.getFileName());
            return ResponseEntity.ok(Map.of("message", "File decrypted successfully"));
        } catch (javax.crypto.AEADBadTagException e) {
            // GCM authentication failed — wrong password despite hash matching (shouldn't normally happen)
            return ResponseEntity.status(401).body(Map.of("error", "Incorrect encryption password"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Decryption failed: " + e.getMessage()));
        }
    }

    private void logAuditEvent(String userId, String action, String description) {
        AuditLog auditLog = new AuditLog("AL-" + UUID.randomUUID(), userId);
        auditLog.logAction(action, description);
        auditLogRepository.save(auditLog);
    }
}
