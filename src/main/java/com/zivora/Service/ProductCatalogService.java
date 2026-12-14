package com.zivora.Service;

import com.zivora.Response.ProductResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductCatalogService {

    private static final List<String> SIZES = List.of("XS", "S", "M", "L", "XL");
    private static final List<ProductResponse> PRODUCTS = List.of(
            product("zv-001", "Everyday Linen Shirt", "Sonder Studio", "Women", 1499, 2499,
                    "photo-1598554747436-c9293d6a588f", "BESTSELLER",
                    "An easy, airy linen blend made for slow mornings and long days."),
            product("zv-002", "The Weekend Tote", "Common Ground", "Accessories", 1299, 1999,
                    "photo-1544816155-12df9643f363", "JUST IN",
                    "Your everyday carry-all, sized for the things you actually need."),
            product("zv-003", "Soft Structure Jacket", "North & Form", "Men", 2899, 4199,
                    "photo-1591047139829-d91aecb6caea", "30% OFF",
                    "A lightweight layer with a relaxed fit and thoughtful details."),
            product("zv-004", "Sunday Cotton Dress", "Sonder Studio", "Women", 2199, 3299,
                    "photo-1490481651871-ab68de25d43d", "TRENDING",
                    "Soft cotton, a flattering shape, and no reason to save it for later."),
            product("zv-005", "City Walk Sneakers", "Offbeat", "Footwear", 2499, 3599,
                    "photo-1542291026-7eec264c27ff", "BESTSELLER",
                    "An everyday sneaker with a cushioned sole and a clean, versatile profile."),
            product("zv-006", "The Mini Crossbody", "Common Ground", "Accessories", 1799, 2699,
                    "photo-1548036328-c9fa89d128fa", "JUST IN",
                    "A compact crossbody that keeps the essentials close and hands free."),
            product("zv-007", "Classic Analog Watch", "Minute Mark", "Accessories", 1999, 2999,
                    "photo-1523275335684-37898b6baf30", "25% OFF",
                    "A quiet, considered accessory for everyday plans and last-minute ones."),
            product("zv-008", "Easy Layered Tee", "North & Form", "Men", 899, 1399,
                    "photo-1521572163474-6864f9cf17ab", "UNDER ₹1,000",
                    "A soft cotton crew neck that works on its own or under your favorite layer.")
    );

    public List<ProductResponse> findAll() {
        return PRODUCTS;
    }

    public ProductResponse getById(String id) {
        return PRODUCTS.stream()
                .filter(product -> product.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
    }

    private static ProductResponse product(
            String id,
            String name,
            String brand,
            String category,
            int price,
            int originalPrice,
            String imageId,
            String badge,
            String description
    ) {
        return new ProductResponse(
                id,
                name,
                brand,
                category,
                description,
                price,
                originalPrice,
                "https://images.unsplash.com/" + imageId + "?auto=format&fit=crop&w=900&q=85",
                badge,
                SIZES
        );
    }
}
