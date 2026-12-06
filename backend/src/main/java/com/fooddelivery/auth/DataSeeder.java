package com.fooddelivery.auth;

import com.fooddelivery.customer.Address;
import com.fooddelivery.customer.AddressRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AddressRepository addresses;

    public DataSeeder(UserRepository users, PasswordEncoder passwordEncoder, AddressRepository addresses) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.addresses = addresses;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        seed("customer@foodora.local", "Password123!", UserRole.CUSTOMER);
        seed("admin@foodora.local", "Password123!", UserRole.ADMIN);
        seed("delivery@foodora.local", "Password123!", UserRole.DELIVERY_BOY);
    }

    private void seed(String email, String password, UserRole role) {
        if (users.existsByEmailIgnoreCase(email)) return;
        User user = users.save(new User(email, passwordEncoder.encode(password), role));
        if (role == UserRole.CUSTOMER) {
            addresses.save(new Address(user, "Home", "12 Residency Road", "Near Central Park",
                    "Bengaluru", "Karnataka", "560001", null, null, true));
        }
    }
}
