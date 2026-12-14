package com.zivora.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import com.zivora.Service.ProductCatalogService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductControllerTest {

    private final ProductController controller = new ProductController(new ProductCatalogService());

    @Test
    void exposesSampleCatalogAndProductDetails() {
        var products = controller.getProducts();

        assertEquals(8, products.size());
        assertEquals("zv-001", controller.getProduct("zv-001").id());
        assertEquals("Everyday Linen Shirt", controller.getProduct("zv-001").name());
    }

    @Test
    void returnsNotFoundForUnknownProduct() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getProduct("missing")
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
