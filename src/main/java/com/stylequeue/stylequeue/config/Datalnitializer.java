package com.stylequeue.stylequeue.config;

import com.stylequeue.stylequeue.entity.Role;
import com.stylequeue.stylequeue.entity.SalonService;
import com.stylequeue.stylequeue.entity.User;
import com.stylequeue.stylequeue.repository.SalonServiceRepository;
import com.stylequeue.stylequeue.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class Datalnitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SalonServiceRepository serviceRepository;
    private final PasswordEncoder passwordEncoder;

    public Datalnitializer(UserRepository userRepository,
                           SalonServiceRepository serviceRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            createUser("Studio Admin", "admin@stylequeue.com", "admin123", "9800000001", Role.ADMIN);
            createUser("Rahul Sharma", "rahul@stylequeue.com", "stylist123", "9800000002", Role.STYLIST);
            createUser("Priya Sen", "priya@stylequeue.com", "stylist123", "9800000003", Role.STYLIST);
            createUser("Demo Customer", "customer@stylequeue.com", "cust123", "9800000004", Role.CUSTOMER);
        }

        if (serviceRepository.count() == 0) {
            createService("Classic Haircut", "Precision haircut with wash & styling", 30, 299);
            createService("Beard Trim & Styling", "Hot towel shave & beard shaping", 20, 199);
            createService("Relaxing Hair Spa", "Deep conditioning & scalp massage", 45, 799);
            createService("Hair Coloring", "Ammonia-free global color", 60, 1499);
        }
    }

    private void createUser(String name, String email, String rawPassword, String phone, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setPhone(phone);
        u.setRole(role);
        userRepository.save(u);
    }

    private void createService(String name, String desc, int duration, double price) {
        SalonService s = new SalonService();
        s.setName(name);
        s.setDescription(desc);
        s.setDurationMinutes(duration);
        s.setPrice(price);
        serviceRepository.save(s);
    }
}
