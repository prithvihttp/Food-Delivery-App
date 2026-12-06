package com.fooddelivery.customer;

import com.fooddelivery.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserOrderByDefaultAddressDescIdAsc(User user);
}
