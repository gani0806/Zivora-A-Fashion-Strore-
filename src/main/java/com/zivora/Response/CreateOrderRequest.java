package com.zivora.Response;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotEmpty
    @Size(max = 20)
    private List<@Valid OrderLineRequest> items;

    @NotNull
    @Valid
    private ShippingAddressRequest shippingAddress;
}
