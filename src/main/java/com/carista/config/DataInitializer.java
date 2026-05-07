package com.carista.config;

import com.carista.model.Role;
import com.carista.model.User;
import com.carista.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@carista.com")) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setEmail("admin@carista.com");
            admin.setPassword("admin123");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("=== Admin account created: admin@carista.com / admin123 ===");
        }
    }
}
