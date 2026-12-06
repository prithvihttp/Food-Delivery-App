package com.fooddelivery.customer;

import com.fooddelivery.auth.User;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Transactional
public class AddressServiceImpl implements AddressService {
    private final AddressRepository addresses;
    private final AddressMapper mapper;

    public AddressServiceImpl(AddressRepository addresses, AddressMapper mapper) {
        this.addresses=addresses; this.mapper=mapper;
    }

    @Override
    public List<AddressDtos.Response> list(User user) {
        return addresses.findByUserOrderByDefaultAddressDescIdAsc(user).stream().map(mapper::toResponse).toList();
    }

    @Override
    public AddressDtos.Response add(User user, AddressDtos.Request request) {
        Address address = new Address(user, request.label(), request.line1(), request.line2(),
                request.city(), request.state(), request.postalCode(), request.latitude(),
                request.longitude(), request.defaultAddress());
        return mapper.toResponse(addresses.save(address));
    }
}
