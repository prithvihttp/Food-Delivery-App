package com.fooddelivery.customer;

import com.fooddelivery.auth.User;
import com.fooddelivery.auth.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/addresses")
public class AddressController {
    private final AddressService addresses;
    private final UserRepository users;

    public AddressController(AddressService addresses, UserRepository users) {
        this.addresses=addresses; this.users=users;
    }

    @GetMapping
    public List<AddressDtos.Response> list(Authentication authentication) {
        return addresses.list(currentUser(authentication));
    }

    @PostMapping
    public AddressDtos.Response add(Authentication authentication,
                                    @Valid @RequestBody AddressDtos.Request request) {
        return addresses.add(currentUser(authentication), request);
    }

    private User currentUser(Authentication authentication) {
        return users.findByEmailIgnoreCase(authentication.getName()).orElseThrow();
    }
}
