package com.fooddelivery.user;

import com.fooddelivery.auth.User;
import com.fooddelivery.auth.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserRepository users;

    public UserController(UserRepository users) { this.users = users; }

    @GetMapping("/me")
    public Profile me(Authentication authentication) {
        User user = users.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
        return new Profile(user.getId(), user.getEmail(), user.getRole().name());
    }

    public record Profile(Long id, String email, String role) {}
}
