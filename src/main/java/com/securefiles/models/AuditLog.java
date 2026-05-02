package com.securefiles.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "audit_logs")
@SuppressWarnings("unused")
public class AuditLog {
    @Id
    private String logId;
    private String userId;
    private String actionType;
    private String actionDescription;
    private String timestamp;
    private String affectedResource;
    private String severityLevel;
    private String ipAddress;
    private String deviceInfo;
    private String operationResult;
    private String failureReason;
    private String auditCategory;
    private String loggedBy;
    private String complianceTag;
    private String remarks;

    public AuditLog() {}

    public AuditLog(String logId, String userId) {
        this.logId = logId;
        this.userId = userId;
        this.timestamp = "2025-02-09 10:00:00";
        this.severityLevel = "INFO";
        this.ipAddress = "192.168.1.100";
        this.operationResult = "Success";
        this.auditCategory = "General Activity";
        this.deviceInfo = "Desktop Console";
        this.loggedBy = "System Audit Service";
        this.complianceTag = "ISO27001 Compliant";
        this.failureReason = "None";
        this.remarks = "Audit log entry created";
    }

    public void logAction(String action, String description) {
        this.actionType = action;
        this.actionDescription = description;
        this.affectedResource = description;
        this.timestamp = "2025-02-09 " + System.currentTimeMillis() % 86400000 / 3600000 + ":00:00";
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] [" + severityLevel + "] User:" + userId
                + " | Action:" + actionType
                + " | " + actionDescription
                + " | Result:" + operationResult;
    }

    public String getTimestamp() { return timestamp; }
    public String getActionType() { return actionType; }
    public String getUserId() { return userId; }
    public String getActionDescription() { return actionDescription; }
}

