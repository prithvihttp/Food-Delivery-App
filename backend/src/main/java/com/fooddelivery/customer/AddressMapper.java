package com.fooddelivery.customer;

import org.springframework.stereotype.Component;

@Component
public class AddressMapper {
    public AddressDtos.Response toResponse(Address address) {
        return new AddressDtos.Response(address.getId(), address.getLabel(),
                address.getLine1(), address.getLine2(), address.getCity(),
                address.getState(), address.getPostalCode(), address.getLatitude(),
                address.getLongitude(), address.isDefaultAddress());
    }
}
