package com.zivora.Response;

public record OrderLineResponse(
        String productId,
        String name,
        String brand,
        String size,
        int quantity,
        int unitPrice,
        String imageUrl
) {
}
