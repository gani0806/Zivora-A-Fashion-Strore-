package com.zivora.Response;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        String orderNumber,
        LocalDateTime createdAt,
        String status,
        String paymentMethod,
        int totalAmount,
        int itemCount,
        ShippingAddressResponse shippingAddress,
        List<OrderLineResponse> items
) {
}
