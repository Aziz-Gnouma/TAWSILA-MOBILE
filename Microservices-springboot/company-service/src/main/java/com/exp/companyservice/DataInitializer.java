package com.exp.companyservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (roleRepository.count() > 0) return;

        Role adminRole = roleRepository.save(new Role("ADMIN"));
        Role driverRole = roleRepository.save(new Role("DRIVER"));
        Role clientRole = roleRepository.save(new Role("CLIENT"));

        userRepository.save(new User("admin", "admin@tawsila.com", "123456789", adminRole));
        userRepository.save(new User("driver1", "driver1@tawsila.com", "123456789", driverRole));
        userRepository.save(new User("client1", "client1@tawsila.com", "123456789", clientRole));
    }
}
