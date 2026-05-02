package com.securefiles.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "files")
@SuppressWarnings("unused")
public class FileEntity {

    @Id
    private String fileId;
    private String fileName;
    private String ownerId;
    
    @Column(columnDefinition = "TEXT")
    private String fileContent;

    // Password-based encryption fields
    @Column(columnDefinition = "TEXT")
    private String encryptionSalt;          // base64-encoded random salt
    private String encryptionPasswordHash;   // SHA-256 hash of the encryption password
    
    private String filePath;
    private long fileSize;
    private String fileType;
    private boolean isEncrypted;
    private String encryptionType;
    private String checksum;
    private String lastModifiedDate;
    private String backupStatus;
    private String fileLocation;
    private String fileStatus;

    private String creationDate = "2025-02-09 10:00:00";
    private String accessLevel = "Private - Owner Only";
    private String version = "1.0";
    private String fileCategory = "Document";
    private String filePriority = "Normal";
    private String remarks = "User uploaded file";

    public FileEntity() {}

    public FileEntity(String fileId, String fileName, String ownerId, String content) {
        this.fileId = fileId;
        this.fileName = fileName;
        this.ownerId = ownerId;
        this.fileContent = content;
        this.filePath = "/secure/storage/" + fileName;
        this.fileSize = content != null ? content.length() : 0;
        this.fileType = getFileExtension(fileName);
        this.isEncrypted = false;
        this.encryptionType = "None";
        this.fileStatus = "Active";
        this.checksum = "MD5-" + (content != null ? Math.abs(content.hashCode()) : 0);
        this.fileLocation = "Database Storage";
        this.backupStatus = "Database Backed Up";
        this.lastModifiedDate = "2025-02-09 10:00:00";
    }

    private String getFileExtension(String name) {
        try {
            int dot = name.lastIndexOf('.');
            return (dot > 0) ? name.substring(dot + 1).toUpperCase() : "TXT";
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    public void setFileContent(String content) {
        this.fileContent = content;
        this.fileSize = content != null ? content.length() : 0;
        this.checksum = "MD5-" + (content != null ? Math.abs(content.hashCode()) : 0);
        this.lastModifiedDate = "2025-02-09 " + System.currentTimeMillis() % 86400000 / 3600000 + ":00:00";
    }

    public void setIsEncrypted(boolean encrypted) {
        this.isEncrypted = encrypted;
        this.encryptionType = encrypted ? "AES-256" : "None";
        this.lastModifiedDate = "2025-02-09 " + System.currentTimeMillis() % 86400000 / 3600000 + ":00:00";
    }

    public void setEncryptionSalt(String salt) { this.encryptionSalt = salt; }
    public void setEncryptionPasswordHash(String hash) { this.encryptionPasswordHash = hash; }
    public String getEncryptionSalt() { return encryptionSalt; }
    public String getEncryptionPasswordHash() { return encryptionPasswordHash; }

    public String getFileContent() { return fileContent; }
    public boolean getIsEncrypted() { return isEncrypted; }
    public String getFileId() { return fileId; }
    public String getFileName() { return fileName; }
    public String getOwnerId() { return ownerId; }
    public String getFilePath() { return filePath; }
    public long getFileSize() { return fileSize; }
    public String getFileType() { return fileType; }
    public String getEncryptionType() { return encryptionType; }
    public String getChecksum() { return checksum; }
    public String getLastModifiedDate() { return lastModifiedDate; }
    public String getBackupStatus() { return backupStatus; }
    public String getFileLocation() { return fileLocation; }
    public String getFileStatus() { return fileStatus; }
    public String getCreationDate() { return creationDate; }
    public String getAccessLevel() { return accessLevel; }
    public String getVersion() { return version; }
    public String getFileCategory() { return fileCategory; }
    public String getFilePriority() { return filePriority; }
    public String getRemarks() { return remarks; }

    // Removed direct writeToFile/readFromFile, DB handles persistence now
    public void readFromFile() {
        System.out.println("\n===== FILE CONTENT (FROM DB) =====");
        System.out.println(fileContent);
        System.out.println("========================\n");
    }

    public void displayFileInfo() {
        System.out.println("\n===== FILE METADATA =====");
        System.out.println("File ID: " + fileId);
        System.out.println("File Name: " + fileName);
        System.out.println("File Path: " + filePath);
        System.out.println("File Size: " + fileSize + " bytes");
        System.out.println("File Type: " + fileType);
        System.out.println("Owner ID: " + ownerId);
        System.out.println("Creation Date: " + creationDate);
        System.out.println("Last Modified: " + lastModifiedDate);
        System.out.println("Access Level: " + accessLevel);
        System.out.println("Encrypted: " + (isEncrypted ? "Yes" : "No"));
        System.out.println("Encryption Type: " + encryptionType);
        System.out.println("Checksum: " + checksum);
        System.out.println("Version: " + version);
        System.out.println("File Status: " + fileStatus);
        System.out.println("Category: " + fileCategory);
        System.out.println("Priority: " + filePriority);
        System.out.println("Storage Location: " + fileLocation);
        System.out.println("Backup Status: " + backupStatus);
        System.out.println("Remarks: " + remarks);
        System.out.println("=========================\n");
    }
}

