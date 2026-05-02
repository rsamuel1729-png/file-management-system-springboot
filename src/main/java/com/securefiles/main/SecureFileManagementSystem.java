package com.securefiles.main;

import com.securefiles.models.Admin;
import com.securefiles.models.User;
import com.securefiles.repositories.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.securefiles")
@EntityScan(basePackages = "com.securefiles.models")
@EnableJpaRepositories(basePackages = "com.securefiles.repositories")
public class SecureFileManagementSystem implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    public static void main(String[] args) {
        SpringApplication.run(SecureFileManagementSystem.class, args);
    }

    @Override
    public void run(String... args) {
        // Initialize default users if they don't exist
        if (userRepository.findById("U001").isEmpty()) {
            userRepository.save(new User("U001", "john", "pass123", "User", "john@example.com", "John Doe", "1234567890"));
            System.out.println("Created default user: john / pass123");
        }
        if (userRepository.findById("A001").isEmpty()) {
            userRepository.save(new Admin("A001", "admin", "admin123", "admin@example.com"));
            System.out.println("Created default admin: admin / admin123");
        }

        System.out.println("\n========================================");
        System.out.println("   SECURE FILE MANAGEMENT SYSTEM UI");
        System.out.println("   Started on http://localhost:8080");
        System.out.println("========================================\n");
    }
}
