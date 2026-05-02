package com.securefiles.services;

import com.securefiles.models.FileEntity;
import com.securefiles.repositories.FileEntityRepository;
import com.securefiles.exceptions.FileOperationException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class FileManager {

    private final FileEntityRepository fileRepository;

    private final String managerId = "FM-001";
    private final long maxStorageLimit = 10485760L;
    private final String allowedFileTypes = "txt, doc, pdf, jpg, png";
    private final String operationMode = "Spring Boot DB Mode";
    private String lastOperation = "System Initialized";

    @Autowired
    public FileManager(FileEntityRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    public void uploadFile(FileEntity file) throws FileOperationException {
        if (file == null) {
            throw new FileOperationException("File entity cannot be null");
        }
        fileRepository.save(file);
        lastOperation = "File Upload: " + file.getFileName();
    }

    public FileEntity getFile(String fileId) throws FileOperationException {
        if (fileId == null || fileId.trim().isEmpty()) {
            throw new FileOperationException("File ID cannot be null or empty");
        }
        return fileRepository.findById(fileId).orElse(null);
    }

    public void deleteFile(String fileId) throws FileOperationException {
        FileEntity file = getFile(fileId);
        if (file != null) {
            fileRepository.delete(file);
            lastOperation = "File Delete: " + file.getFileName();
        }
    }

    public List<FileEntity> getAllFiles() {
        return fileRepository.findAll();
    }

    public void displayManagerInfo() {
        long used = fileRepository.findAll().stream().mapToLong(f -> f.getFileContent() != null ? f.getFileContent().length() : 0).sum();
        long count = fileRepository.count();
        System.out.println("\n===== FILE MANAGER STATUS =====");
        System.out.println("Manager ID: " + managerId);
        System.out.println("Active Files Count: " + count);
        System.out.println("Max Storage Limit: " + maxStorageLimit + " bytes");
        System.out.println("Used Storage: " + used + " bytes");
        System.out.println("Available Storage: " + (maxStorageLimit - used) + " bytes");
        System.out.println("Storage Usage: " + (maxStorageLimit > 0 ? used * 100 / maxStorageLimit : 0) + "%");
        System.out.println("Allowed File Types: " + allowedFileTypes);
        System.out.println("Operation Mode: " + operationMode);
        System.out.println("Last Operation: " + lastOperation);
        System.out.println("===============================\n");
    }

    public void shutdown() {
        // No manual threads to shut down anymore since Spring manages it
        System.out.println("FileManager shutdown requested (Spring Boot will handle graceful shutdown).");
    }
}
