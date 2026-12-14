package com.zivora.Response;

import java.util.List;

public record ProductResponse(
        String id,
        String name,
        String brand,
        String category,
        String description,
        int price,
        int originalPrice,
        String imageUrl,
        String badge,
        List<String> sizes
) {
}
