package com.fooddelivery.customer;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public final class AddressDtos {
    private AddressDtos() {}
    public record Request(@NotBlank @Size(max=50) String label,
                          @NotBlank @Size(max=255) String line1,
                          @Size(max=255) String line2,
                          @NotBlank @Size(max=100) String city,
                          @NotBlank @Size(max=100) String state,
                          @NotBlank @Size(max=20) String postalCode,
                          BigDecimal latitude, BigDecimal longitude, boolean defaultAddress) {}
    public record Response(long id, String label, String line1, String line2,
                           String city, String state, String postalCode,
                           BigDecimal latitude, BigDecimal longitude, boolean defaultAddress) {}
}
