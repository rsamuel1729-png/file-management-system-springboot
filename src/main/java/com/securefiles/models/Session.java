package com.securefiles.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "sessions")
@SuppressWarnings("unused")
public class Session {

    @Id
    private String sessionId;
    private String userId;
    
    private boolean isActive = true;
    private int failedActivityCount = 0;
    
    private String sessionStatus = "Active Session";
    private String logoutTime = "Not logged out";
    private String lastActivityTime = "2025-02-09 10:00:00";
    private String remarks = "User session created successfully";

    private String loginTime = "2025-02-09 10:00:00";
    private String ipAddress = "192.168.1.100";
    private String deviceType = "Desktop Computer";
    private String browserInfo = "Console Application";
    private String authenticationMode = "Password Based Authentication";
    private int sessionTimeout = 3600;
    private String sessionToken;

    public Session() {}

    public Session(String sessionId, String userId) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.sessionToken = "TOKEN-" + sessionId + "-" + System.currentTimeMillis();
    }

    public void displaySessionInfo() {
        System.out.println("\n===== SESSION INFORMATION =====");
        System.out.println("Session ID: " + sessionId);
        System.out.println("User ID: " + userId);
        System.out.println("Login Time: " + loginTime);
        System.out.println("Logout Time: " + logoutTime);
        System.out.println("Session Status: " + sessionStatus);
        System.out.println("IP Address: " + ipAddress);
        System.out.println("Device Type: " + deviceType);
        System.out.println("Browser Info: " + browserInfo);
        System.out.println("Authentication Mode: " + authenticationMode);
        System.out.println("Session Timeout: " + sessionTimeout + " seconds");
        System.out.println("Failed Activity Count: " + failedActivityCount);
        System.out.println("Last Activity Time: " + lastActivityTime);
        System.out.println("Session Token: " + sessionToken);
        System.out.println("Is Active: " + (isActive ? "Yes" : "No"));
        System.out.println("Remarks: " + remarks);
        System.out.println("===============================\n");
    }

    public void endSession() {
        if (isActive) {
            isActive = false;
            sessionStatus = "Session Terminated";
            logoutTime = "2025-02-09 " + System.currentTimeMillis() % 86400000 / 3600000 + ":00:00";
            remarks = "User logged out successfully";
        }
    }

    public boolean isSessionActive() {
        return isActive;
    }

    public void recordActivity() {
        lastActivityTime = "2025-02-09 " + System.currentTimeMillis() % 86400000 / 3600000 + ":00:00";
    }

    public void incrementFailedActivity() {
        failedActivityCount++;
    }

    public String getSessionId() { return sessionId; }
    public String getUserId() { return userId; }
    public int getFailedActivityCount() { return failedActivityCount; }
    public String getSessionStatus() { return sessionStatus; }
    public String getLogoutTime() { return logoutTime; }
    public String getLastActivityTime() { return lastActivityTime; }
    public String getRemarks() { return remarks; }
    public String getLoginTime() { return loginTime; }
    public String getIpAddress() { return ipAddress; }
    public String getDeviceType() { return deviceType; }
    public String getBrowserInfo() { return browserInfo; }
    public String getAuthenticationMode() { return authenticationMode; }
    public int getSessionTimeout() { return sessionTimeout; }
    public String getSessionToken() { return sessionToken; }
}

