package com.zivora.Response;

public record ShippingAddressResponse(
        String name,
        String email,
        String address,
        String city,
        String pincode,
        String phone
) {
}
