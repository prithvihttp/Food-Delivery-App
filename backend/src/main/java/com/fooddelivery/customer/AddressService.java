package com.fooddelivery.customer;

import com.fooddelivery.auth.User;
import java.util.List;

public interface AddressService {
    List<AddressDtos.Response> list(User user);
    AddressDtos.Response add(User user, AddressDtos.Request request);
}
