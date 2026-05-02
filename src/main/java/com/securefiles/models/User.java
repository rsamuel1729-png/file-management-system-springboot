package com.securefiles.models;

import com.securefiles.interfaces.Authenticatable;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "users")
@SuppressWarnings("unused")
public class User extends Person implements Authenticatable {

    private int failedLoginAttempts = 0;
    private String accountStatus = "Active";
    private boolean isAccountLocked = false;
    private String lastLoginTime = "Never";
    private String lastLogoutTime = "Never";

    private String username;
    private String password;
    private String role;
    private String email;
    private String phoneNumber = "9876543210";
    private String createdDate = "2025-01-31";
    private String updatedDate = "2025-01-31";
    private String securityQuestion = "What is your favorite color?";
    private String securityAnswer = "Blue";

    public User() {}

    public User(String userId, String username, String password, String role, String email, String fullName, String phone) {
        this.personId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.name = (fullName != null && !fullName.trim().isEmpty()) ? fullName : username;
        this.status = "Active";
        this.contact = (phone != null && !phone.trim().isEmpty()) ? phone : "9876543210";
        this.phoneNumber = this.contact;
        this.address = "123 Main Street";
        this.nationality = "Indian";
        this.gender = "Male";
        this.age = 25;
        this.qualification = "BTech CSE";
        this.department = "IT Department";
        this.designation = "User";
        this.joinDate = "2025-01-01";
        this.remarks = "Regular user account";
        this.emergencyContact = "9988776655";
        this.bloodGroup = "O+";
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (this.username.equals(username) && this.password.equals(password)) {
            lastLoginTime = getCurrentTimestamp();
            failedLoginAttempts = 0;
            return true;
        }
        failedLoginAttempts++;
        if (failedLoginAttempts >= 3) {
            isAccountLocked = true;
            accountStatus = "Locked";
        }
        return false;
    }

    @Override
    public void logout() {
        lastLogoutTime = getCurrentTimestamp();
    }

    public void displayInfo() {
        System.out.println("\n===== USER PROFILE =====");
        System.out.println("User ID: " + personId);
        System.out.println("Username: " + username);
        System.out.println("Role: " + role);
        System.out.println("Email: " + email);
        System.out.println("Account Status: " + accountStatus);
        System.out.println("========================\n");
    }

    private String getCurrentTimestamp() {
        return "2025-02-09 " + System.currentTimeMillis() % 86400000 / 3600000 + ":00:00";
    }

    public String getUserId() { return personId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public boolean isLocked() { return isAccountLocked; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getAccountStatus() { return accountStatus; }
    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public String getLastLoginTime() { return lastLoginTime; }
    public String getLastLogoutTime() { return lastLogoutTime; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getCreatedDate() { return createdDate; }
}

